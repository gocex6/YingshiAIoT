"""
智慧工地 AI 推理服务 — 安全帽 & 反光衣 YOLO 检测
FastAPI 服务，启动时加载 helmet.pt 模型，提供 REST API 供后端/前端调用
"""

import base64
import io
import time
import logging
from contextlib import asynccontextmanager

import numpy as np
from PIL import Image
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from ultralytics import YOLO

import config

# ---------------------------------------------------------------------------
# 日志
# ---------------------------------------------------------------------------
logging.basicConfig(level=logging.INFO, format="%(asctime)s [%(levelname)s] %(message)s")
logger = logging.getLogger("ai-service")

# ---------------------------------------------------------------------------
# 全局模型实例
# ---------------------------------------------------------------------------
model: YOLO | None = None
model_info: dict = {}


def load_model() -> None:
    """加载 YOLO 模型"""
    global model, model_info
    logger.info("正在加载模型: %s", config.MODEL_PATH)
    model = YOLO(config.MODEL_PATH)
    # 获取模型类别名
    names = model.names if hasattr(model, "names") else config.CLASS_NAMES
    model_info = {
        "model_path": config.MODEL_PATH,
        "classes": {int(k): v for k, v in names.items()},
        "default_confidence": config.DEFAULT_CONFIDENCE,
    }
    logger.info("模型加载完成，共 %d 个类别", len(model_info["classes"]))


@asynccontextmanager
async def lifespan(app: FastAPI):
    """FastAPI lifespan — 启动时加载模型，关闭时释放"""
    load_model()
    yield
    global model
    model = None
    logger.info("模型已释放")


# ---------------------------------------------------------------------------
# FastAPI 应用
# ---------------------------------------------------------------------------
app = FastAPI(
    title="智慧工地 AI 推理服务",
    description="YOLO 安全帽 & 反光衣检测推理服务",
    version="0.1.0",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# ---------------------------------------------------------------------------
# 请求/响应模型
# ---------------------------------------------------------------------------
class DetectRequest(BaseModel):
    image: str | None = Field(default=None, description="Base64 编码的图片")
    image_url: str | None = Field(default=None, description="图片 URL（与 image 二选一）")
    conf: float = Field(default=config.DEFAULT_CONFIDENCE, ge=0.01, le=1.0, description="置信度阈值")


class DetectionItem(BaseModel):
    model_config = {"populate_by_name": True}

    class_name: str = Field(..., alias="class")  # "class" 是 Python 保留字，用 alias
    conf: float
    bbox: list[float]  # [x1, y1, x2, y2] 归一化到 0-1


class DetectResponse(BaseModel):
    model_config = {"populate_by_name": True}

    detections: list[DetectionItem]
    count: int
    inference_ms: float
    image_width: int
    image_height: int


class HealthResponse(BaseModel):
    status: str
    model_loaded: bool
    model_path: str
    classes: dict


class BatchDetectRequest(BaseModel):
    images: list[str] = Field(..., description="Base64 编码的图片列表")
    conf: float = Field(default=config.DEFAULT_CONFIDENCE, ge=0.01, le=1.0)


class BatchDetectResponse(BaseModel):
    results: list[DetectResponse]


# ---------------------------------------------------------------------------
# 工具函数
# ---------------------------------------------------------------------------
def decode_base64_image(b64: str) -> np.ndarray:
    """将 Base64 字符串解码为 numpy 数组 (BGR)"""
    # 去除可能的 data:image/...;base64, 前缀
    if "," in b64 and b64.startswith("data:"):
        b64 = b64.split(",", 1)[1]
    try:
        img_bytes = base64.b64decode(b64)
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Base64 解码失败: {e}")

    try:
        pil_img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"图片解析失败: {e}")

    # 限制尺寸
    w, h = pil_img.size
    max_size = config.MAX_IMAGE_SIZE
    if max(w, h) > max_size:
        scale = max_size / max(w, h)
        pil_img = pil_img.resize((int(w * scale), int(h * scale)), Image.LANCZOS)

    # PIL RGB → numpy BGR (OpenCV 格式)
    arr = np.array(pil_img)
    arr = arr[:, :, ::-1]  # RGB → BGR
    return arr


def run_inference(img_bgr: np.ndarray, conf: float) -> DetectResponse:
    """对单张图片运行 YOLO 推理"""
    global model
    if model is None:
        raise HTTPException(status_code=503, detail="模型未加载")

    h, w = img_bgr.shape[:2]
    t0 = time.perf_counter()
    results = model(img_bgr, conf=conf, iou=config.IOU_THRESHOLD, verbose=False)
    elapsed = (time.perf_counter() - t0) * 1000

    detections: list[DetectionItem] = []
    if results and results[0].boxes is not None:
        boxes = results[0].boxes
        for i in range(len(boxes)):
            cls_id = int(boxes.cls[i].item())
            cls_name = config.CLASS_NAMES.get(cls_id, model.names.get(cls_id, f"class_{cls_id}"))
            confidence = float(boxes.conf[i].item())
            xyxy = boxes.xyxy[i].tolist()  # 绝对坐标 [x1, y1, x2, y2]
            # 归一化到 0-1
            bbox_norm = [
                round(xyxy[0] / w, 4),
                round(xyxy[1] / h, 4),
                round(xyxy[2] / w, 4),
                round(xyxy[3] / h, 4),
            ]
            detections.append(DetectionItem(class_name=cls_name, conf=round(confidence, 4), bbox=bbox_norm))

    return DetectResponse(
        detections=detections,
        count=len(detections),
        inference_ms=round(elapsed, 2),
        image_width=w,
        image_height=h,
    )


# ---------------------------------------------------------------------------
# API 端点
# ---------------------------------------------------------------------------
@app.get("/health", response_model=HealthResponse)
async def health():
    """健康检查 — 返回模型加载状态"""
    return HealthResponse(
        status="ok" if model is not None else "model_not_loaded",
        model_loaded=model is not None,
        model_path=config.MODEL_PATH,
        classes={int(k): v for k, v in config.CLASS_NAMES.items()},
    )


def load_image_from_url(url: str) -> np.ndarray:
    """从 URL 下载图片并转为 numpy 数组"""
    import urllib.request

    try:
        req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
        with urllib.request.urlopen(req, timeout=15) as resp:
            img_bytes = resp.read()
        pil_img = Image.open(io.BytesIO(img_bytes)).convert("RGB")
        w, h = pil_img.size
        max_size = config.MAX_IMAGE_SIZE
        if max(w, h) > max_size:
            scale = max_size / max(w, h)
            pil_img = pil_img.resize((int(w * scale), int(h * scale)), Image.LANCZOS)
        arr = np.array(pil_img)
        return arr[:, :, ::-1]
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"图片 URL 下载失败: {e}")


@app.post("/detect", response_model=DetectResponse)
async def detect(req: DetectRequest):
    """单张图片检测（支持 base64 或 URL）"""
    if model is None:
        raise HTTPException(status_code=503, detail="模型尚未加载完成")
    if req.image_url:
        img = load_image_from_url(req.image_url)
    elif req.image:
        img = decode_base64_image(req.image)
    else:
        raise HTTPException(status_code=400, detail="请提供 image (base64) 或 image_url 参数")
    return run_inference(img, req.conf)


@app.post("/detect-batch", response_model=BatchDetectResponse)
async def detect_batch(req: BatchDetectRequest):
    """批量图片检测"""
    if model is None:
        raise HTTPException(status_code=503, detail="模型尚未加载完成")
    results = []
    for b64 in req.images:
        img = decode_base64_image(b64)
        results.append(run_inference(img, req.conf))
    return BatchDetectResponse(results=results)


# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------
if __name__ == "__main__":
    import uvicorn
    logger.info("启动 AI 推理服务 http://%s:%d", config.HOST, config.PORT)
    uvicorn.run("main:app", host=config.HOST, port=config.PORT, reload=False)

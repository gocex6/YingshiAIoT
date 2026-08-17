"""AI 推理服务配置"""

import os
from pathlib import Path

# 服务配置
HOST = os.getenv("AI_SERVICE_HOST", "0.0.0.0")
PORT = int(os.getenv("AI_SERVICE_PORT", "8000"))

# 模型路径 — 默认指向项目根目录的 helmet.pt
_MODEL_DIR = Path(__file__).resolve().parent.parent.parent
DEFAULT_MODEL_PATH = str(_MODEL_DIR / "helmet.pt")
MODEL_PATH = os.getenv("AI_MODEL_PATH", DEFAULT_MODEL_PATH)

# 推理参数
DEFAULT_CONFIDENCE = float(os.getenv("AI_DEFAULT_CONFIDENCE", "0.5"))
IOU_THRESHOLD = float(os.getenv("AI_IOU_THRESHOLD", "0.45"))
MAX_IMAGE_SIZE = int(os.getenv("AI_MAX_IMAGE_SIZE", "1920"))  # 最大图片尺寸（宽或高）

# 类别映射 — 根据训练时的配置调整
CLASS_NAMES = {
    0: "helmet",      # 佩戴安全帽
    1: "no-helmet",   # 未戴安全帽
    2: "vest",        # 穿着反光衣
    3: "no-vest",     # 未穿反光衣
}

# 颜色配置 (BGR for OpenCV, RGB for 前端绘制)
CLASS_COLORS = {
    "helmet":     [0, 255, 0],    # 绿色
    "no-helmet":  [0, 0, 255],    # 红色
    "vest":       [255, 0, 0],    # 蓝色
    "no-vest":    [0, 165, 255],  # 橙色
}

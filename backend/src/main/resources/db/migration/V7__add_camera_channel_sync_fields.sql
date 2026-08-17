ALTER TABLE camera_point
    ADD COLUMN channel_name VARCHAR(120) NULL AFTER channel_no,
    ADD COLUMN channel_status VARCHAR(24) NOT NULL DEFAULT 'UNKNOWN' AFTER channel_name,
    ADD COLUMN external_channel_id VARCHAR(120) NULL AFTER channel_status,
    ADD COLUMN last_sync_at DATETIME NULL AFTER external_channel_id;

CREATE INDEX idx_camera_point_device_channel ON camera_point(device_id, channel_no);
CREATE INDEX idx_camera_point_channel_status ON camera_point(channel_status);

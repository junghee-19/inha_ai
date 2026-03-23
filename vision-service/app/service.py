import base64

import cv2
import numpy as np

from app.opencv_refiner import OpenCvCenterRefiner
from app.schemas import VisionAnalyzeRequest, VisionAnalyzeResponse
from app.yolo_detector import YoloDetector


class VisionAnalysisService:
    def __init__(self) -> None:
        self.detector = YoloDetector()
        self.refiner = OpenCvCenterRefiner()

    def analyze(self, request: VisionAnalyzeRequest) -> VisionAnalyzeResponse:
        image = self._decode_image(request.imageBase64)
        predictions = self.detector.detect(image)
        marker_names = [marker.name for marker in request.designMarkers]
        detections = self.refiner.refine(marker_names, image, predictions)
        return VisionAnalyzeResponse(detections=detections)

    def _decode_image(self, image_base64: str) -> np.ndarray:
        image_bytes = base64.b64decode(image_base64)
        image_array = np.frombuffer(image_bytes, dtype=np.uint8)
        image = cv2.imdecode(image_array, cv2.IMREAD_COLOR)
        if image is None:
            raise ValueError("Failed to decode image")
        return image

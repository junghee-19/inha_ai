import os
from dataclasses import dataclass

import numpy as np


@dataclass
class YoloPrediction:
    label: str
    confidence: float
    bbox: tuple[float, float, float, float]


class YoloDetector:
    def __init__(self) -> None:
        self.model_path = os.getenv("VISION_MODEL_PATH", "")
        self.class_name = os.getenv("VISION_CLASS_NAME", "fiducial")
        self.confidence = float(os.getenv("VISION_CONFIDENCE", "0.25"))
        self.use_mock = os.getenv("VISION_USE_MOCK", "true").lower() == "true"
        self._model = None

    def detect(self, image: np.ndarray) -> list[YoloPrediction]:
        if self.use_mock:
            return self._mock_predictions(image)

        model = self._get_model()
        results = model.predict(image, conf=self.confidence, verbose=False)
        predictions: list[YoloPrediction] = []
        for result in results:
            names = result.names
            for box in result.boxes:
                class_id = int(box.cls[0].item())
                label = names[class_id]
                if label != self.class_name:
                    continue
                x1, y1, x2, y2 = [float(value) for value in box.xyxy[0].tolist()]
                predictions.append(
                    YoloPrediction(
                        label=label,
                        confidence=float(box.conf[0].item()),
                        bbox=(x1, y1, x2, y2),
                    )
                )
        return predictions

    def _get_model(self):
        if self._model is None:
            if not self.model_path:
                raise RuntimeError("VISION_MODEL_PATH is required when VISION_USE_MOCK=false")
            from ultralytics import YOLO

            self._model = YOLO(self.model_path)
        return self._model

    def _mock_predictions(self, image: np.ndarray) -> list[YoloPrediction]:
        height, width = image.shape[:2]
        size = max(min(width, height) * 0.08, 24.0)
        return [
            YoloPrediction("fiducial", 0.98, (width * 0.06, height * 0.07, width * 0.06 + size, height * 0.07 + size)),
            YoloPrediction("fiducial", 0.97, (width * 0.83, height * 0.08, width * 0.83 + size, height * 0.08 + size)),
            YoloPrediction("fiducial", 0.99, (width * 0.07, height * 0.76, width * 0.07 + size, height * 0.76 + size)),
        ]

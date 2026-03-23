import math

import cv2
import numpy as np

from app.schemas import BoundingBox, MarkerDetection, Point2D
from app.yolo_detector import YoloPrediction


class OpenCvCenterRefiner:
    def refine(self, names: list[str], image: np.ndarray, predictions: list[YoloPrediction]) -> list[MarkerDetection]:
        ordered_predictions = sorted(predictions, key=lambda item: (item.bbox[1], item.bbox[0]))
        detections: list[MarkerDetection] = []

        for index, prediction in enumerate(ordered_predictions):
            name = names[index] if index < len(names) else f"F{index + 1}"
            detections.append(self._refine_single(name, image, prediction))

        return detections

    def _refine_single(self, name: str, image: np.ndarray, prediction: YoloPrediction) -> MarkerDetection:
        x1, y1, x2, y2 = [int(round(value)) for value in prediction.bbox]
        x1 = max(x1, 0)
        y1 = max(y1, 0)
        x2 = min(x2, image.shape[1] - 1)
        y2 = min(y2, image.shape[0] - 1)

        roi = image[y1:y2, x1:x2]
        if roi.size == 0:
            cx = (prediction.bbox[0] + prediction.bbox[2]) / 2.0
            cy = (prediction.bbox[1] + prediction.bbox[3]) / 2.0
            radius = min(prediction.bbox[2] - prediction.bbox[0], prediction.bbox[3] - prediction.bbox[1]) / 2.0
            return self._build_detection(name, prediction, cx, cy, radius, 0.5)

        gray = cv2.cvtColor(roi, cv2.COLOR_BGR2GRAY)
        gray = cv2.GaussianBlur(gray, (5, 5), 0)
        _, binary = cv2.threshold(gray, 0, 255, cv2.THRESH_BINARY + cv2.THRESH_OTSU)
        contours, _ = cv2.findContours(binary, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)

        if not contours:
            circles = cv2.HoughCircles(
                gray,
                cv2.HOUGH_GRADIENT,
                dp=1.2,
                minDist=max(min(roi.shape[:2]) / 4.0, 8.0),
                param1=80,
                param2=12,
                minRadius=max(int(min(roi.shape[:2]) * 0.12), 4),
                maxRadius=max(int(min(roi.shape[:2]) * 0.45), 8),
            )
            if circles is not None:
                circle = circles[0][0]
                cx = x1 + float(circle[0])
                cy = y1 + float(circle[1])
                radius = float(circle[2])
                return self._build_detection(name, prediction, cx, cy, radius, 0.9)

            return self._fallback_detection(name, prediction)

        contour = max(contours, key=cv2.contourArea)
        (cx, cy), radius = cv2.minEnclosingCircle(contour)
        moments = cv2.moments(contour)
        if moments["m00"] > 0:
            cx = moments["m10"] / moments["m00"]
            cy = moments["m01"] / moments["m00"]

        absolute_x = x1 + float(cx)
        absolute_y = y1 + float(cy)
        contour_area = cv2.contourArea(contour)
        circle_area = math.pi * max(radius, 1.0) ** 2
        quality = min(contour_area / circle_area, 1.0) if circle_area > 0 else 0.5
        return self._build_detection(name, prediction, absolute_x, absolute_y, float(radius), quality)

    def _fallback_detection(self, name: str, prediction: YoloPrediction) -> MarkerDetection:
        x1, y1, x2, y2 = prediction.bbox
        cx = (x1 + x2) / 2.0
        cy = (y1 + y2) / 2.0
        radius = min(x2 - x1, y2 - y1) / 2.0
        return self._build_detection(name, prediction, cx, cy, radius, 0.55)

    def _build_detection(
        self,
        name: str,
        prediction: YoloPrediction,
        center_x: float,
        center_y: float,
        radius: float,
        quality: float,
    ) -> MarkerDetection:
        x1, y1, x2, y2 = prediction.bbox
        return MarkerDetection(
            name=name,
            yoloBox=BoundingBox(minX=round(x1, 3), minY=round(y1, 3), maxX=round(x2, 3), maxY=round(y2, 3)),
            confidence=round(prediction.confidence, 4),
            refinedCenter=Point2D(x=round(center_x, 3), y=round(center_y, 3)),
            radius=round(radius, 3),
            qualityScore=round(float(quality), 4),
        )

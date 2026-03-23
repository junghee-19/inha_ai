from pydantic import BaseModel, Field


class Point2D(BaseModel):
    x: float
    y: float


class BoundingBox(BaseModel):
    minX: float
    minY: float
    maxX: float
    maxY: float


class DesignMarker(BaseModel):
    name: str
    designCenter: Point2D


class InspectionPoint(BaseModel):
    name: str
    designPoint: Point2D


class VisionAnalyzeRequest(BaseModel):
    boardCode: str
    imageName: str
    imageBase64: str = Field(repr=False)
    designMarkers: list[DesignMarker]
    inspectionPoints: list[InspectionPoint]


class MarkerDetection(BaseModel):
    name: str
    yoloBox: BoundingBox
    confidence: float
    refinedCenter: Point2D
    radius: float
    qualityScore: float


class VisionAnalyzeResponse(BaseModel):
    detections: list[MarkerDetection]

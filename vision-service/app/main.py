from fastapi import FastAPI, HTTPException

from app.schemas import VisionAnalyzeRequest, VisionAnalyzeResponse
from app.service import VisionAnalysisService


app = FastAPI(title="PCB Vision Service", version="0.1.0")
service = VisionAnalysisService()


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "ok"}


@app.post("/api/v1/vision/analyze", response_model=VisionAnalyzeResponse)
def analyze(request: VisionAnalyzeRequest) -> VisionAnalyzeResponse:
    try:
        return service.analyze(request)
    except Exception as exception:
        raise HTTPException(status_code=400, detail=str(exception)) from exception

# Vision Service

FastAPI service for PCB fiducial detection.

Pipeline:

1. Decode uploaded image from Base64
2. Run YOLO model to get coarse fiducial bounding boxes
3. Crop ROI per box
4. Refine fiducial center with OpenCV
5. Return detections to Spring backend

## Run

```bash
cd vision-service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

## Train YOLO Model

1. Put training images and labels under `datasets/fiducial/`
2. Train from the bundled script

```bash
cd vision-service
source .venv/bin/activate
python scripts/train_yolo.py
```

3. Copy the trained best model into `models/fiducial.pt`

```bash
cd vision-service
chmod +x scripts/export_best_model.sh
./scripts/export_best_model.sh
```

Expected trained model location:

```text
vision-service/models/fiducial.pt
```

See dataset details in `datasets/fiducial/README.md`.

## Environment

- `VISION_MODEL_PATH`: path to YOLO weights, for example `./models/fiducial.pt`
- `VISION_CLASS_NAME`: class name to filter from YOLO results. Default: `fiducial`
- `VISION_CONFIDENCE`: detection threshold. Default: `0.25`
- `VISION_USE_MOCK`: `true` to return deterministic mock detections without running YOLO

Example real inference run:

```bash
cd vision-service
source .venv/bin/activate
export VISION_USE_MOCK=false
export VISION_MODEL_PATH=/Users/choejeonghui/Documents/GitHub/inha_ai/vision-service/models/fiducial.pt
uvicorn app.main:app --reload --port 8000
```

## Spring connection

Set in `backend/src/main/resources/application.properties`:

```properties
vision.client.mode=http
vision.client.base-url=http://localhost:8000
```

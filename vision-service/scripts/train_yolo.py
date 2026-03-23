from pathlib import Path

from ultralytics import YOLO


ROOT = Path(__file__).resolve().parents[1]
DATASET_CONFIG = ROOT / "configs" / "fiducial-dataset.yaml"
RUNS_DIR = ROOT / "runs"


def main() -> None:
    model = YOLO("yolov8n.pt")
    model.train(
        data=str(DATASET_CONFIG),
        imgsz=640,
        epochs=100,
        batch=16,
        project=str(RUNS_DIR),
        name="fiducial-yolov8n",
        patience=20,
        exist_ok=True,
    )


if __name__ == "__main__":
    main()

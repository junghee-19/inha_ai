# Fiducial Dataset Layout

Use standard YOLO detection format.

## Folder structure

```text
datasets/fiducial/
  images/
    train/
      board_001.jpg
      board_002.jpg
    val/
      board_101.jpg
  labels/
    train/
      board_001.txt
      board_002.txt
    val/
      board_101.txt
```

Each image must have a label file with the same stem.

## Label format

One line per fiducial:

```text
<class_id> <x_center> <y_center> <width> <height>
```

All coordinates are normalized to image width and height.

Example:

```text
0 0.114583 0.163889 0.036458 0.050000
0 0.842708 0.165278 0.037500 0.050000
0 0.118750 0.812500 0.037500 0.052778
```

## Annotation rules

- Use class `0` for every global fiducial.
- Draw the box tightly around the visible circular marker.
- Include rotation, blur, low light, shadow, reflection, and partial occlusion cases.
- Keep train and val boards separated to avoid leakage.
- Start with at least 100 to 300 images for MVP training, then expand.

## Recommended capture variations

- Different PCB rotations
- Different distances and zoom levels
- Bright and dim lighting
- Motion blur and slight defocus
- Real production background clutter

package com.inha.ai.inspection.dto;

public record MarkerDetection(
	String name,
	BoundingBox yoloBox,
	double confidence,
	Point2D refinedCenter,
	double radius,
	double qualityScore
) {
}

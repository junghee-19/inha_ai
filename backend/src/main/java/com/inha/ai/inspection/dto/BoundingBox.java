package com.inha.ai.inspection.dto;

public record BoundingBox(
	double minX,
	double minY,
	double maxX,
	double maxY
) {
}

package com.inha.ai.inspection.dto;

public record InspectionPointResult(
	String name,
	Point2D designPoint,
	Point2D transformedPoint
) {
}

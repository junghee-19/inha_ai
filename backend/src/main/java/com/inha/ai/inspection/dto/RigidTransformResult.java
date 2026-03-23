package com.inha.ai.inspection.dto;

public record RigidTransformResult(
	double translationX,
	double translationY,
	double rotationDegrees,
	double[][] rotationMatrix
) {
}

package com.inha.ai.inspection.dto;

import java.util.List;

public record AnalyzeInspectionResponse(
	String boardCode,
	String imageName,
	String analysisMode,
	String visionClientMode,
	List<DesignMarker> designMarkers,
	List<MarkerDetection> detectedMarkers,
	RigidTransformResult transform,
	List<InspectionPointResult> transformedInspectionPoints
) {
}

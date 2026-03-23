package com.inha.ai.inspection.model;

import com.inha.ai.inspection.dto.DesignMarker;
import com.inha.ai.inspection.dto.InspectionPoint;
import java.util.List;

public record BoardTemplate(
	String boardCode,
	List<DesignMarker> fiducials,
	List<InspectionPoint> inspectionPoints
) {
}

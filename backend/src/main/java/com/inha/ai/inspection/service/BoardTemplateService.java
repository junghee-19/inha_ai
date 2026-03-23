package com.inha.ai.inspection.service;

import com.inha.ai.inspection.dto.DesignMarker;
import com.inha.ai.inspection.dto.InspectionPoint;
import com.inha.ai.inspection.dto.Point2D;
import com.inha.ai.inspection.model.BoardTemplate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BoardTemplateService {

	public BoardTemplate getBoardTemplate(String boardCode) {
		return new BoardTemplate(
			boardCode,
			List.of(
				new DesignMarker("F1", new Point2D(12.0, 14.0)),
				new DesignMarker("F2", new Point2D(148.0, 14.0)),
				new DesignMarker("F3", new Point2D(12.0, 88.0))
			),
			List.of(
				new InspectionPoint("P1", new Point2D(36.0, 30.0)),
				new InspectionPoint("P2", new Point2D(72.0, 45.0)),
				new InspectionPoint("P3", new Point2D(105.0, 60.0)),
				new InspectionPoint("P4", new Point2D(126.0, 72.0)),
				new InspectionPoint("P5", new Point2D(58.0, 76.0))
			)
		);
	}
}

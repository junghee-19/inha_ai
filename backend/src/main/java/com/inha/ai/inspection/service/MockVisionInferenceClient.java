package com.inha.ai.inspection.service;

import com.inha.ai.inspection.dto.BoundingBox;
import com.inha.ai.inspection.dto.MarkerDetection;
import com.inha.ai.inspection.dto.Point2D;
import com.inha.ai.inspection.model.BoardTemplate;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "vision.client.mode", havingValue = "mock", matchIfMissing = true)
public class MockVisionInferenceClient implements VisionInferenceClient {

	@Override
	public List<MarkerDetection> infer(BoardTemplate boardTemplate, String imageName, byte[] imageBytes) {
		return List.of(
			new MarkerDetection(
				"F1",
				new BoundingBox(10.9, 12.2, 16.1, 17.0),
				0.98,
				new Point2D(12.58, 13.84),
				2.41,
				0.96
			),
			new MarkerDetection(
				"F2",
				new BoundingBox(146.3, 12.8, 151.8, 17.6),
				0.97,
				new Point2D(148.41, 15.17),
				2.37,
				0.94
			),
			new MarkerDetection(
				"F3",
				new BoundingBox(9.8, 86.2, 14.9, 90.8),
				0.99,
				new Point2D(11.72, 88.47),
				2.45,
				0.97
			)
		);
	}
}

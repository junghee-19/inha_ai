package com.inha.ai.inspection.service;

import com.inha.ai.inspection.dto.AnalyzeInspectionResponse;
import com.inha.ai.inspection.dto.InspectionPointResult;
import com.inha.ai.inspection.dto.MarkerDetection;
import com.inha.ai.inspection.dto.Point2D;
import com.inha.ai.inspection.dto.RigidTransformResult;
import com.inha.ai.inspection.model.BoardTemplate;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class InspectionAnalysisService {

	private final BoardTemplateService boardTemplateService;
	private final VisionInferenceClient visionInferenceClient;
	private final RigidTransformCalculator rigidTransformCalculator;
	private final String visionClientMode;

	public InspectionAnalysisService(
		BoardTemplateService boardTemplateService,
		VisionInferenceClient visionInferenceClient,
		RigidTransformCalculator rigidTransformCalculator,
		@Value("${vision.client.mode:mock}") String visionClientMode
	) {
		this.boardTemplateService = boardTemplateService;
		this.visionInferenceClient = visionInferenceClient;
		this.rigidTransformCalculator = rigidTransformCalculator;
		this.visionClientMode = visionClientMode;
	}

	public AnalyzeInspectionResponse previewDefaultTemplate() {
		BoardTemplate boardTemplate = boardTemplateService.getBoardTemplate("PCB-DEMO-001");
		List<MarkerDetection> detectedMarkers =
			visionInferenceClient.infer(boardTemplate, "preview-template", new byte[0]);
		return buildResponse(boardTemplate, "preview-template", detectedMarkers);
	}

	public AnalyzeInspectionResponse analyze(String boardCode, MultipartFile image) {
		BoardTemplate boardTemplate = boardTemplateService.getBoardTemplate(boardCode);
		byte[] imageBytes = extractImageBytes(image);
		List<MarkerDetection> detectedMarkers =
			visionInferenceClient.infer(boardTemplate, image.getOriginalFilename(), imageBytes);
		return buildResponse(boardTemplate, image.getOriginalFilename(), detectedMarkers);
	}

	private AnalyzeInspectionResponse buildResponse(
		BoardTemplate boardTemplate,
		String imageName,
		List<MarkerDetection> detectedMarkers
	) {
		RigidTransformResult transform =
			rigidTransformCalculator.calculate(boardTemplate.fiducials(), detectedMarkers);
		List<InspectionPointResult> transformedPoints = boardTemplate.inspectionPoints().stream()
			.map(point -> new InspectionPointResult(
				point.name(),
				point.designPoint(),
				applyTransform(point.designPoint(), transform)
			))
			.toList();

		return new AnalyzeInspectionResponse(
			boardTemplate.boardCode(),
			imageName,
			"YOLO_COARSE_OPENCV_REFINEMENT",
			visionClientMode,
			boardTemplate.fiducials(),
			detectedMarkers,
			transform,
			transformedPoints
		);
	}

	private byte[] extractImageBytes(MultipartFile image) {
		try {
			return image.getBytes();
		}
		catch (Exception exception) {
			throw new IllegalStateException("Failed to read uploaded image", exception);
		}
	}

	private Point2D applyTransform(Point2D point, RigidTransformResult transform) {
		double[][] rotation = transform.rotationMatrix();
		double x = (rotation[0][0] * point.x()) + (rotation[0][1] * point.y()) + transform.translationX();
		double y = (rotation[1][0] * point.x()) + (rotation[1][1] * point.y()) + transform.translationY();
		return new Point2D(round(x), round(y));
	}

	private double round(double value) {
		return Math.round(value * 1000.0) / 1000.0;
	}
}

package com.inha.ai.inspection.controller;

import com.inha.ai.inspection.dto.AnalyzeInspectionResponse;
import com.inha.ai.inspection.service.InspectionAnalysisService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/inspections")
public class InspectionController {

	private final InspectionAnalysisService inspectionAnalysisService;

	public InspectionController(InspectionAnalysisService inspectionAnalysisService) {
		this.inspectionAnalysisService = inspectionAnalysisService;
	}

	@GetMapping("/templates/default")
	public AnalyzeInspectionResponse getDefaultTemplatePreview() {
		return inspectionAnalysisService.previewDefaultTemplate();
	}

	@PostMapping(
		value = "/analyze",
		consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
		produces = MediaType.APPLICATION_JSON_VALUE
	)
	public AnalyzeInspectionResponse analyze(
		@RequestPart("image") MultipartFile image,
		@RequestParam(defaultValue = "PCB-DEMO-001") String boardCode
	) {
		return inspectionAnalysisService.analyze(boardCode, image);
	}
}

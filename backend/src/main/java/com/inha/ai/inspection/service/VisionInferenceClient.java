package com.inha.ai.inspection.service;

import com.inha.ai.inspection.dto.MarkerDetection;
import com.inha.ai.inspection.model.BoardTemplate;
import java.util.List;

public interface VisionInferenceClient {

	List<MarkerDetection> infer(BoardTemplate boardTemplate, String imageName, byte[] imageBytes);
}

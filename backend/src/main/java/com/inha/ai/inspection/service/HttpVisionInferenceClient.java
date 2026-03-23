package com.inha.ai.inspection.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inha.ai.inspection.dto.DesignMarker;
import com.inha.ai.inspection.dto.InspectionPoint;
import com.inha.ai.inspection.dto.MarkerDetection;
import com.inha.ai.inspection.model.BoardTemplate;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "vision.client.mode", havingValue = "http")
public class HttpVisionInferenceClient implements VisionInferenceClient {

	private final HttpClient httpClient;
	private final ObjectMapper objectMapper;
	private final String baseUrl;

	public HttpVisionInferenceClient(
		ObjectMapper objectMapper,
		@Value("${vision.client.base-url:http://localhost:8000}") String baseUrl
	) {
		this.httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(5))
			.version(HttpClient.Version.HTTP_1_1)
			.build();
		this.objectMapper = objectMapper;
		this.baseUrl = baseUrl;
	}

	@Override
	public List<MarkerDetection> infer(BoardTemplate boardTemplate, String imageName, byte[] imageBytes) {
		VisionAnalyzeRequest requestBody = new VisionAnalyzeRequest(
			boardTemplate.boardCode(),
			imageName,
			Base64.getEncoder().encodeToString(imageBytes),
			boardTemplate.fiducials(),
			boardTemplate.inspectionPoints()
		);

		try {
			String requestJson = objectMapper.writeValueAsString(requestBody);
			HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(baseUrl + "/api/v1/vision/analyze"))
				.timeout(Duration.ofSeconds(20))
				.version(HttpClient.Version.HTTP_1_1)
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
				.build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new IllegalStateException(
					"Vision service request failed: " + response.statusCode() + " body=" + response.body()
				);
			}

			VisionAnalyzeResponse visionResponse =
				objectMapper.readValue(response.body(), VisionAnalyzeResponse.class);
			return visionResponse.detections();
		}
		catch (IOException exception) {
			throw new UncheckedIOException("Failed to call vision service", exception);
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Vision service call interrupted", exception);
		}
	}

	private record VisionAnalyzeRequest(
		String boardCode,
		String imageName,
		String imageBase64,
		List<DesignMarker> designMarkers,
		List<InspectionPoint> inspectionPoints
	) {
	}

	private record VisionAnalyzeResponse(
		List<MarkerDetection> detections
	) {
	}
}

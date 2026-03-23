package com.inha.ai.inspection.service;

import com.inha.ai.inspection.dto.DesignMarker;
import com.inha.ai.inspection.dto.MarkerDetection;
import com.inha.ai.inspection.dto.Point2D;
import com.inha.ai.inspection.dto.RigidTransformResult;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.stereotype.Component;

@Component
public class RigidTransformCalculator {

	public RigidTransformResult calculate(
		List<DesignMarker> designMarkers,
		List<MarkerDetection> detectedMarkers
	) {
		if (designMarkers.size() < 2 || detectedMarkers.size() < 2) {
			throw new IllegalArgumentException("At least two fiducials are required");
		}

		Map<String, MarkerDetection> detectionMap = detectedMarkers.stream()
			.collect(java.util.stream.Collectors.toMap(MarkerDetection::name, Function.identity()));

		double designCentroidX = 0.0;
		double designCentroidY = 0.0;
		double detectedCentroidX = 0.0;
		double detectedCentroidY = 0.0;

		for (DesignMarker marker : designMarkers) {
			MarkerDetection detection = requireDetection(marker.name(), detectionMap);
			designCentroidX += marker.designCenter().x();
			designCentroidY += marker.designCenter().y();
			detectedCentroidX += detection.refinedCenter().x();
			detectedCentroidY += detection.refinedCenter().y();
		}

		int count = designMarkers.size();
		designCentroidX /= count;
		designCentroidY /= count;
		detectedCentroidX /= count;
		detectedCentroidY /= count;

		double sumDot = 0.0;
		double sumCross = 0.0;
		for (DesignMarker marker : designMarkers) {
			MarkerDetection detection = requireDetection(marker.name(), detectionMap);
			double px = marker.designCenter().x() - designCentroidX;
			double py = marker.designCenter().y() - designCentroidY;
			double qx = detection.refinedCenter().x() - detectedCentroidX;
			double qy = detection.refinedCenter().y() - detectedCentroidY;
			sumDot += (px * qx) + (py * qy);
			sumCross += (px * qy) - (py * qx);
		}

		double theta = Math.atan2(sumCross, sumDot);
		double cos = Math.cos(theta);
		double sin = Math.sin(theta);

		double tx = detectedCentroidX - ((cos * designCentroidX) - (sin * designCentroidY));
		double ty = detectedCentroidY - ((sin * designCentroidX) + (cos * designCentroidY));

		return new RigidTransformResult(
			round(tx),
			round(ty),
			round(Math.toDegrees(theta)),
			new double[][] {
				{round(cos), round(-sin)},
				{round(sin), round(cos)}
			}
		);
	}

	private MarkerDetection requireDetection(String name, Map<String, MarkerDetection> detectionMap) {
		MarkerDetection detection = detectionMap.get(name);
		if (detection == null) {
			throw new IllegalArgumentException("Missing detection for fiducial: " + name);
		}
		return detection;
	}

	private double round(double value) {
		return Math.round(value * 1000.0) / 1000.0;
	}
}

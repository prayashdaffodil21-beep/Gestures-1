
package com.helix.app.gesture;

import android.content.Context;
import android.graphics.Bitmap;

import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.core.RunningMode;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker;
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult;

import java.util.List;

public class HandTrackingHelper {

    public interface Listener {
        void onGesture(
            boolean openHand,
            boolean closedFist,
            boolean snapDetected
        );
    }

    private HandLandmarker landmarker;
    private final Listener listener;

    private long lastSnapTime = 0;
    private long lastFrameTime = 0;
    private float previousDistance = -1;
    private long previousDistanceTime = 0;
    private boolean previousPinch = false;

    public HandTrackingHelper(Context context, Listener listener) {
        this.listener = listener;

        try {
            BaseOptions baseOptions = BaseOptions.builder()
                .setModelAssetPath("hand_landmarker.task")
                .build();

            HandLandmarker.HandLandmarkerOptions options =
                HandLandmarker.HandLandmarkerOptions.builder()
                    .setBaseOptions(baseOptions)
                    .setRunningMode(RunningMode.VIDEO)
                    .setNumHands(1)
                    .setMinHandDetectionConfidence(0.6f)
                    .setMinTrackingConfidence(0.6f)
                    .build();

            landmarker = HandLandmarker.createFromOptions(
                context,
                options
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                "Could not load hand recognition model", e
            );
        }
    }

    public void processFrame(Bitmap bitmap, long timestamp) {

        if (landmarker == null || bitmap == null) return;

        if (timestamp <= lastFrameTime) {
            timestamp = lastFrameTime + 1;
        }

        lastFrameTime = timestamp;

        MPImage image = new BitmapImageBuilder(bitmap).build();

        try {
            HandLandmarkerResult result =
                landmarker.detectForVideo(image, timestamp);

            if (result.landmarks().isEmpty()) {
                resetGestureState();
                return;
            }

            List<com.google.mediapipe.tasks.components.containers
                .NormalizedLandmark> points =
                result.landmarks().get(0);

            if (points.size() < 21) return;

            boolean index = extended(points, 8, 6);
            boolean middle = extended(points, 12, 10);
            boolean ring = extended(points, 16, 14);
            boolean pinky = extended(points, 20, 18);

            boolean openHand = index && middle && ring && pinky;
            boolean closedFist = !index && !middle && !ring && !pinky;

            float distance = distance(
                points.get(4).x(),
                points.get(4).y(),
                points.get(12).x(),
                points.get(12).y()
            );

            boolean snap = detectSnap(distance, timestamp);

            if (listener != null) {
                listener.onGesture(
                    openHand,
                    closedFist,
                    snap
                );
            }

        } finally {
            image.close();
        }
    }

    private boolean extended(
        List<com.google.mediapipe.tasks.components.containers
            .NormalizedLandmark> p,
        int tip,
        int joint
    ) {
        return p.get(tip).y() < p.get(joint).y();
    }

    private float distance(
        float x1, float y1,
        float x2, float y2
    ) {
        float dx = x1 - x2;
        float dy = y1 - y2;

        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private boolean detectSnap(float distance, long time) {

        boolean pinch = distance < 0.055f;
        boolean snap = false;

        if (previousDistance >= 0 && previousPinch
                && !pinch) {

            long elapsed = time - previousDistanceTime;

            if (elapsed < 180 && time - lastSnapTime > 1200) {
                snap = true;
                lastSnapTime = time;
            }
        }

        previousPinch = pinch;
        previousDistance = distance;
        previousDistanceTime = time;

        return snap;
    }

    private void resetGestureState() {
        previousDistance = -1;
        previousPinch = false;
    }

    public void close() {
        if (landmarker != null) {
            landmarker.close();
            landmarker = null;
        }
    }
}

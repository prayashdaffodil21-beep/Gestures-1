
package com.helix.app.gesture;

import android.os.SystemClock;

public class GestureEngine {

    public interface GestureListener {
        void onLockGesture();
        void onSnapGesture();
    }

    private GestureListener listener;

    private boolean previousFist = false;
    private long lastFistTime = 0;
    private long lastSnapTime = 0;

    private static final long GESTURE_COOLDOWN = 1200;

    public GestureEngine(GestureListener listener) {
        this.listener = listener;
    }

    public void processGesture(
            boolean openHand,
            boolean closedFist,
            boolean snapDetected) {

        long now = SystemClock.elapsedRealtime();

        // Open hand to closed fist locks screen.
        if (previousFist == false && closedFist) {
            if (now - lastFistTime > GESTURE_COOLDOWN) {
                lastFistTime = now;
                if (listener != null) {
                    listener.onLockGesture();
                }
            }
        }

        // Snap toggles flashlight.
        if (snapDetected &&
                now - lastSnapTime > GESTURE_COOLDOWN) {

            lastSnapTime = now;

            if (listener != null) {
                listener.onSnapGesture();
            }
        }

        previousFist = closedFist;
    }

    public void reset() {
        previousFist = false;
        lastFistTime = 0;
        lastSnapTime = 0;
    }
}

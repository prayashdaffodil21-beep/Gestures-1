
package com.helix.app.gesture;

public class GestureEngine {

    public interface Listener {
        void onLockGesture();
        void onSnapGesture();
    }

    private final Listener listener;

    private boolean armedByOpenHand = false;
    private long lastLockTime = 0;
    private long lastSnapTime = 0;

    private static final long LOCK_COOLDOWN = 2500;
    private static final long SNAP_COOLDOWN = 1000;

    public GestureEngine(Listener listener) {
        this.listener = listener;
    }

    public void processGesture(
            boolean openHand,
            boolean closedFist,
            boolean snapDetected
    ) {
        long now = System.currentTimeMillis();

        // Open hand arms the lock gesture.
        if (openHand) {
            armedByOpenHand = true;
        }

        // A fist locks only after an open hand was detected.
        if (armedByOpenHand && closedFist
                && now - lastLockTime > LOCK_COOLDOWN) {

            lastLockTime = now;
            armedByOpenHand = false;

            if (listener != null) {
                listener.onLockGesture();
            }
        }

        // Snap gesture cooldown.
        if (snapDetected && now - lastSnapTime > SNAP_COOLDOWN) {
            lastSnapTime = now;

            if (listener != null) {
                listener.onSnapGesture();
            }
        }
    }

    public void reset() {
        armedByOpenHand = false;
        lastLockTime = 0;
        lastSnapTime = 0;
    }
}

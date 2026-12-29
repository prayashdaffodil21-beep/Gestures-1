
package com.helix.app.gesture;

import com.helix.app.ControlService;

public class HelixGestureActions {

    private final GestureEngine gestureEngine;

    public HelixGestureActions() {

        gestureEngine = new GestureEngine(
            new GestureEngine.GestureListener() {

                @Override
                public void onLockGesture() {
                    ControlService.lockPhone();
                }

                @Override
                public void onSnapGesture() {
                    ControlService.toggleFlashlight();
                }
            }
        );
    }

    public void process(
            boolean openHand,
            boolean closedFist,
            boolean snapDetected) {

        gestureEngine.processGesture(
            openHand,
            closedFist,
            snapDetected
        );
    }

    public void reset() {
        gestureEngine.reset();
    }
}

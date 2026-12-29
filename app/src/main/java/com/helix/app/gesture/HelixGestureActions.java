
package com.helix.app.gesture;

import com.helix.app.ControlService;

public class HelixGestureActions {

    // Called when the open-hand-to-fist gesture is detected.
    public void process(
            boolean lockGesture,
            boolean unused,
            boolean snapDetected
    ) {
        if (lockGesture) {
            ControlService.lockPhone();
        }

        if (snapDetected) {
            ControlService.toggleFlashlight();
        }
    }

}

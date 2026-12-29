
package com.helix.app;

import android.accessibilityservice.AccessibilityService;
import android.hardware.camera2.CameraManager;
import android.content.Context;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class ControlService extends AccessibilityService {

    private static ControlService instance;
    private CameraManager cameraManager;
    private String cameraId;
    private boolean flashlightOn = false;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();

        instance = this;

        cameraManager = (CameraManager)
            getSystemService(Context.CAMERA_SERVICE);

        findFlashCamera();
    }

    private void findFlashCamera() {
        try {
            for (String id : cameraManager.getCameraIdList()) {
                Boolean flash = cameraManager
                    .getCameraCharacteristics(id)
                    .get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);

                if (Boolean.TRUE.equals(flash)) {
                    cameraId = id;
                    break;
                }
            }
        } catch (Exception e) {
            cameraId = null;
        }
    }

    public static void lockPhone() {
        if (instance != null) {
            instance.performGlobalAction(
                GLOBAL_ACTION_LOCK_SCREEN
            );
        }
    }

    public static void toggleFlashlight() {
        if (instance != null) {
            instance.changeFlashlight();
        }
    }

    private void changeFlashlight() {
        if (cameraManager == null || cameraId == null) {
            findFlashCamera();
        }

        if (cameraManager == null || cameraId == null) {
            Toast.makeText(this,
                "Flashlight unavailable",
                Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            flashlightOn = !flashlightOn;
            cameraManager.setTorchMode(cameraId, flashlightOn);
        } catch (Exception e) {
            flashlightOn = false;
            Toast.makeText(this,
                "Could not control flashlight",
                Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Gesture actions are handled by HELIX.
    }

    @Override
    public void onInterrupt() {
        // Accessibility service interrupted.
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }
}

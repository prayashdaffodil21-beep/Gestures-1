
package com.helix.app;

import android.accessibilityservice.AccessibilityService;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

public class ControlService extends AccessibilityService {

    private static ControlService instance;

    private boolean flashlightOn = false;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // No screen content needs to be read.
    }

    @Override
    public void onInterrupt() {
        // Nothing to interrupt.
    }

    public static void lockPhone() {
        if (instance != null && Build.VERSION.SDK_INT >= 28) {
            instance.performGlobalAction(
                    GLOBAL_ACTION_LOCK_SCREEN
            );
        }
    }

    public static void toggleFlashlight() {
        if (instance == null) return;

        try {
            CameraManager cameraManager =
                    (CameraManager) instance.getSystemService(CAMERA_SERVICE);

            if (cameraManager == null) return;

            String[] cameras = cameraManager.getCameraIdList();

            for (String cameraId : cameras) {
                android.hardware.camera2.CameraCharacteristics characteristics =
                        cameraManager.getCameraCharacteristics(cameraId);

                Boolean hasFlash = characteristics.get(
                        android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE
                );

                Integer facing = characteristics.get(
                        android.hardware.camera2.CameraCharacteristics.LENS_FACING
                );

                if (Boolean.TRUE.equals(hasFlash)
                        && facing != null
                        && facing == android.hardware.camera2.CameraCharacteristics.LENS_FACING_BACK) {

                    flashlightOn = !flashlightOn;

                    cameraManager.setTorchMode(cameraId, flashlightOn);
                    return;
                }
            }

        } catch (Exception e) {
            flashlightOn = false;
        }
    }

    @Override
    public void onDestroy() {
        if (instance == this) {
            instance = null;
        }
        super.onDestroy();
    }
}

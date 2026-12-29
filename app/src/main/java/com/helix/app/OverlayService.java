
package com.helix.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;

import androidx.lifecycle.LifecycleService;

import com.helix.app.gesture.CameraGestureController;
import com.helix.app.gesture.HelixGestureActions;

public class OverlayService extends LifecycleService {

    private static final String CHANNEL_ID = "helix_v2_channel";
    private CameraGestureController cameraController;
    private HelixGestureActions actions;

    @Override
    public void onCreate() {
        super.onCreate();

        createNotificationChannel();

        Notification notification = new Notification.Builder(
                this, CHANNEL_ID)
                .setContentTitle("HELIX V2")
                .setContentText("Gesture recognition active")
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setOngoing(true)
                .build();

        startForeground(2001, notification);

        actions = new HelixGestureActions();

        cameraController = new CameraGestureController(
                this,
                this,
                (openHand, closedFist, snapDetected) -> {
                    actions.process(
                        openHand,
                        closedFist,
                        snapDetected
                    );
                }
        );

        cameraController.start();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "HELIX Gesture Service",
                NotificationManager.IMPORTANCE_LOW
            );

            getSystemService(NotificationManager.class)
                    .createNotificationChannel(channel);
        }
    }

    @Override
    public void onDestroy() {
        if (cameraController != null) {
            cameraController.stop();
        }

        if (actions != null) {
            actions.reset();
        }

        super.onDestroy();
    }
}

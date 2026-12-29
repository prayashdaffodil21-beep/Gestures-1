
package com.helix.app.gesture;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.YuvImage;

import androidx.camera.core.ImageProxy;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static Bitmap toBitmap(ImageProxy image) {

        if (image == null || image.getFormat()
                != android.graphics.ImageFormat.YUV_420_888) {
            return null;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        ImageProxy.PlaneProxy[] planes = image.getPlanes();

        if (planes.length < 3) return null;

        byte[] nv21 = new byte[width * height * 3 / 2];

        // Copy Y plane.
        copyPlane(
                planes[0].getBuffer(),
                planes[0].getRowStride(),
                planes[0].getPixelStride(),
                width,
                height,
                nv21,
                0
        );

        // Copy interleaved VU planes for NV21.
        int offset = width * height;

        copyChroma(
                planes[2].getBuffer(),
                planes[1].getBuffer(),
                planes[2].getRowStride(),
                planes[1].getRowStride(),
                planes[2].getPixelStride(),
                planes[1].getPixelStride(),
                width / 2,
                height / 2,
                nv21,
                offset
        );

        try {
            YuvImage yuv = new YuvImage(
                    nv21,
                    android.graphics.ImageFormat.NV21,
                    width,
                    height,
                    null
            );

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            boolean compressed = yuv.compressToJpeg(
                    new Rect(0, 0, width, height),
                    85,
                    output
            );

            if (!compressed) return null;

            byte[] jpeg = output.toByteArray();

            Bitmap bitmap = BitmapFactory.decodeByteArray(
                    jpeg, 0, jpeg.length
            );

            if (bitmap == null) return null;

            int rotation = image.getImageInfo().getRotationDegrees();

            if (rotation == 0) return bitmap;

            Matrix matrix = new Matrix();
            matrix.postRotate(rotation);

            Bitmap rotated = Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.getWidth(),
                    bitmap.getHeight(),
                    matrix,
                    true
            );

            if (rotated != bitmap) {
                bitmap.recycle();
            }

            return rotated;

        } catch (Exception e) {
            return null;
        }
    }

    private static void copyPlane(
            ByteBuffer buffer,
            int rowStride,
            int pixelStride,
            int width,
            int height,
            byte[] output,
            int offset) {

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                output[offset + row * width + col] =
                        buffer.get(row * rowStride + col * pixelStride);
            }
        }
    }

    private static void copyChroma(
            ByteBuffer vBuffer,
            ByteBuffer uBuffer,
            int vRowStride,
            int uRowStride,
            int vPixelStride,
            int uPixelStride,
            int width,
            int height,
            byte[] output,
            int offset) {

        int index = offset;

        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {

                output[index++] = vBuffer.get(
                        row * vRowStride + col * vPixelStride
                );

                output[index++] = uBuffer.get(
                        row * uRowStride + col * uPixelStride
                );
            }
        }
    }
}

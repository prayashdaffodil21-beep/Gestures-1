
package com.helix.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;

public class HelixView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean active = false;

    public HelixView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setActive(boolean enabled) {
        active = enabled;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * 0.28f;

        canvas.drawColor(Color.rgb(5, 10, 20));

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(5);
        paint.setColor(Color.rgb(0, 220, 255));
        paint.setShadowLayer(18, 0, 0, Color.CYAN);

        canvas.drawCircle(cx, cy, radius, paint);

        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(
            Typeface.DEFAULT, Typeface.BOLD));

        paint.setTextSize(28);
        canvas.drawText("HELIX V2", cx, cy - 10, paint);

        paint.setTextSize(16);
        paint.setColor(active ? Color.GREEN : Color.LTGRAY);

        canvas.drawText(
            active ? "SYSTEM ACTIVE" : "SYSTEM STANDBY",
            cx, cy + 25, paint
        );
    }
}

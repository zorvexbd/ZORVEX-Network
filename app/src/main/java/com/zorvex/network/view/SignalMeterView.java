package com.zorvex.network.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.zorvex.network.R;

public class SignalMeterView extends View {

    private static final int BAR_COUNT = 5;
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private int strengthPercent = 0;

    public SignalMeterView(Context context) {
        super(context);
        init(context);
    }

    public SignalMeterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SignalMeterView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        barPaint.setStyle(Paint.Style.FILL);
        setContentDescription(context.getString(R.string.cd_signal_meter));
    }

    public void setStrengthPercent(int percent) {
        this.strengthPercent = Math.max(0, Math.min(100, percent));
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float gap = w * 0.08f;
        float barWidth = (w - gap * (BAR_COUNT - 1)) / BAR_COUNT;
        int activeBars = Math.round((strengthPercent / 100f) * BAR_COUNT);
        int activeColor;
        if (strengthPercent >= 65) {
            activeColor = ContextCompat.getColor(getContext(), R.color.zv_status_online);
        } else if (strengthPercent >= 35) {
            activeColor = ContextCompat.getColor(getContext(), R.color.zv_status_warning);
        } else {
            activeColor = ContextCompat.getColor(getContext(), R.color.zv_status_offline);
        }
        int inactiveColor = ContextCompat.getColor(getContext(), R.color.zv_gauge_track);

        for (int i = 0; i < BAR_COUNT; i++) {
            float barHeight = h * (0.28f + 0.72f * ((i + 1f) / BAR_COUNT));
            float left = i * (barWidth + gap);
            float top = h - barHeight;
            barRect.set(left, top, left + barWidth, h);
            barPaint.setColor(i < activeBars ? activeColor : inactiveColor);
            canvas.drawRoundRect(barRect, barWidth * 0.35f, barWidth * 0.35f, barPaint);
        }
    }
}

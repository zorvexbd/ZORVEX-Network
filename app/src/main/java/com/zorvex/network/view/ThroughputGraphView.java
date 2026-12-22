package com.zorvex.network.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.zorvex.network.R;
import java.util.ArrayList;
import java.util.List;

public class ThroughputGraphView extends View {

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    private final List<Float> samples = new ArrayList<>();
    private int accentColor;

    public ThroughputGraphView(Context context) {
        super(context);
        init(context);
    }

    public ThroughputGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ThroughputGraphView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        accentColor = ContextCompat.getColor(context, R.color.zv_electric_blue);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(1.5f);
        gridPaint.setColor(Color.parseColor("#1A2942"));

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setColor(accentColor);

        fillPaint.setStyle(Paint.Style.FILL);

        dotPaint.setStyle(Paint.Style.FILL);
        dotPaint.setColor(Color.WHITE);

        dotHaloPaint.setStyle(Paint.Style.FILL);
        dotHaloPaint.setColor(Color.argb(90,
                Color.red(accentColor),
                Color.green(accentColor),
                Color.blue(accentColor)));

        setContentDescription(context.getString(R.string.cd_throughput_graph));
    }

    public void setAccentColorRes(int colorRes) {
        this.accentColor = ContextCompat.getColor(getContext(), colorRes);
        linePaint.setColor(accentColor);
        dotHaloPaint.setColor(Color.argb(90,
                Color.red(accentColor),
                Color.green(accentColor),
                Color.blue(accentColor)));
        updateFillShader();
        invalidate();
    }

    public void setSamples(List<Float> newSamples) {
        samples.clear();
        if (newSamples != null) {
            samples.addAll(newSamples);
        }
        invalidate();
    }

    public void clear() {
        samples.clear();
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateFillShader();
    }

    private void updateFillShader() {
        if (getHeight() <= 0) return;
        int top = Color.argb(95, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        int bottom = Color.argb(0, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor));
        fillPaint.setShader(new LinearGradient(0, 0, 0, getHeight(), top, bottom, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;

        float padTop = h * 0.14f;
        float padBottom = h * 0.08f;
        float usableH = h - padTop - padBottom;

        // Horizontal subtle grid lines
        for (int i = 0; i < 3; i++) {
            float gy = padTop + (usableH * i / 2f);
            canvas.drawLine(0, gy, w, gy, gridPaint);
        }

        if (samples.size() < 2) {
            return;
        }

        float max = 1f;
        for (float s : samples) {
            if (s > max) max = s;
        }
        max *= 1.15f;

        linePath.reset();
        fillPath.reset();

        int n = samples.size();
        float stepX = w / (float) Math.max(1, n - 1);

        float prevX = 0f;
        float prevY = padTop + usableH - (samples.get(0) / max) * usableH;
        linePath.moveTo(prevX, prevY);
        fillPath.moveTo(0f, h);
        fillPath.lineTo(prevX, prevY);

        for (int i = 1; i < n; i++) {
            float x = i * stepX;
            float y = padTop + usableH - (samples.get(i) / max) * usableH;
            float cx = (prevX + x) / 2f;
            linePath.cubicTo(cx, prevY, cx, y, x, y);
            fillPath.cubicTo(cx, prevY, cx, y, x, y);
            prevX = x;
            prevY = y;
        }

        fillPath.lineTo(prevX, h);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);
        canvas.drawCircle(prevX, prevY, 12f, dotHaloPaint);
        canvas.drawCircle(prevX, prevY, 5.5f, dotPaint);
    }
}

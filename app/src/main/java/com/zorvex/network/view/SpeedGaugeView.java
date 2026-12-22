package com.zorvex.network.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import com.zorvex.network.R;
import com.zorvex.network.utils.FormatUtils;

public class SpeedGaugeView extends View {

    private static final float START_ANGLE = 135f;
    private static final float SWEEP_ANGLE = 270f;
    private static final double[] SCALE_MARKS = {0, 5, 10, 25, 50, 100, 250, 500, 1000};
    private static final String[] SCALE_LABELS = {"0", "5", "10", "25", "50", "100", "250", "500", "1G"};

    private final Paint outerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickActivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipHaloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint phasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF arcRect = new RectF();

    private double targetMbps = 0.0;
    private float animatedSweepFraction = 0f;
    private double displayedMbps = 0.0;
    private boolean useMbPerSec = false;
    private String phaseLabel = "READY";
    private int accentStartColor;
    private int accentEndColor;
    private ValueAnimator animator;
    private float pulsePhase = 0f;
    private boolean pulsing = false;
    private ValueAnimator pulseAnimator;

    public SpeedGaugeView(Context context) {
        super(context);
        init(context);
    }

    public SpeedGaugeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SpeedGaugeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        accentStartColor = ContextCompat.getColor(context, R.color.zv_electric_blue);
        accentEndColor = ContextCompat.getColor(context, R.color.zv_neon_purple);

        outerRingPaint.setStyle(Paint.Style.STROKE);
        outerRingPaint.setColor(Color.parseColor("#18253F"));

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.zv_gauge_track));

        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setColor(ContextCompat.getColor(context, R.color.zv_electric_blue_glow));

        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setStrokeCap(Paint.Cap.ROUND);
        tickPaint.setColor(ContextCompat.getColor(context, R.color.zv_gauge_tick));

        tickActivePaint.setStyle(Paint.Style.STROKE);
        tickActivePaint.setStrokeCap(Paint.Cap.ROUND);
        tickActivePaint.setColor(ContextCompat.getColor(context, R.color.zv_electric_blue));

        Typeface mono = safeFont(context, R.font.jetbrains_mono);
        Typeface display = safeFont(context, R.font.space_grotesk);
        Typeface body = safeFont(context, R.font.plus_jakarta_sans);

        tickLabelPaint.setColor(ContextCompat.getColor(context, R.color.zv_text_muted));
        tickLabelPaint.setTextAlign(Paint.Align.CENTER);
        tickLabelPaint.setTypeface(mono);

        tipPaint.setStyle(Paint.Style.FILL);
        tipPaint.setColor(Color.WHITE);

        tipHaloPaint.setStyle(Paint.Style.FILL);
        tipHaloPaint.setColor(Color.parseColor("#55258BFF"));

        valuePaint.setColor(ContextCompat.getColor(context, R.color.zv_text_primary));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTypeface(Typeface.create(display, Typeface.BOLD));

        unitPaint.setColor(ContextCompat.getColor(context, R.color.zv_text_secondary));
        unitPaint.setTextAlign(Paint.Align.CENTER);
        unitPaint.setTypeface(mono);

        phasePaint.setColor(ContextCompat.getColor(context, R.color.zv_electric_blue));
        phasePaint.setTextAlign(Paint.Align.CENTER);
        phasePaint.setTypeface(Typeface.create(body, Typeface.BOLD));
        phasePaint.setLetterSpacing(0.12f);

        setContentDescription(context.getString(R.string.cd_speed_gauge));
    }

    private Typeface safeFont(Context context, int resId) {
        try {
            Typeface tf = ResourcesCompat.getFont(context, resId);
            return tf != null ? tf : Typeface.DEFAULT;
        } catch (Exception e) {
            return Typeface.DEFAULT;
        }
    }

    public void setSpeed(double mbps, boolean animate) {
        double safeMbps = Math.max(0.0, mbps);
        this.targetMbps = safeMbps;
        float targetFraction = speedToFraction(safeMbps);

        if (!animate) {
            if (animator != null) animator.cancel();
            animatedSweepFraction = targetFraction;
            displayedMbps = safeMbps;
            invalidate();
            return;
        }

        if (animator != null) animator.cancel();
        final float startFraction = animatedSweepFraction;
        final double startMbps = displayedMbps;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(260L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            animatedSweepFraction = startFraction + (targetFraction - startFraction) * t;
            displayedMbps = startMbps + (safeMbps - startMbps) * t;
            invalidate();
        });
        animator.start();
    }

    public void setPhaseLabel(String label, int colorRes) {
        this.phaseLabel = label != null ? label.toUpperCase() : "";
        int color = ContextCompat.getColor(getContext(), colorRes);
        this.phasePaint.setColor(color);
        invalidate();
    }

    public void setAccentColors(int startColorRes, int endColorRes) {
        this.accentStartColor = ContextCompat.getColor(getContext(), startColorRes);
        this.accentEndColor = ContextCompat.getColor(getContext(), endColorRes);
        this.tipHaloPaint.setColor(Color.argb(95,
                Color.red(accentStartColor),
                Color.green(accentStartColor),
                Color.blue(accentStartColor)));
        updateShader();
        invalidate();
    }

    public void setUseMbPerSec(boolean useMbPerSec) {
        this.useMbPerSec = useMbPerSec;
        invalidate();
    }

    public void setPulsing(boolean pulsing) {
        if (this.pulsing == pulsing) return;
        this.pulsing = pulsing;
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
        if (pulsing) {
            pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
            pulseAnimator.setDuration(1100L);
            pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
            pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
            pulseAnimator.addUpdateListener(anim -> {
                pulsePhase = (float) anim.getAnimatedValue();
                invalidate();
            });
            pulseAnimator.start();
        } else {
            pulsePhase = 0f;
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        updateShader();
    }

    private void updateShader() {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float cx = w / 2f;
        float cy = h / 2f;
        int[] colors = new int[]{
                accentStartColor,
                accentEndColor,
                accentEndColor,
                accentStartColor
        };
        float[] positions = new float[]{0f, 0.55f, 0.75f, 1f};
        SweepGradient sg = new SweepGradient(cx, cy, colors, positions);
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.postRotate(START_ANGLE - 12f, cx, cy);
        sg.setLocalMatrix(matrix);
        progressPaint.setShader(sg);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        if (pulseAnimator != null) pulseAnimator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float minDim = Math.min(w, h);
        if (minDim <= 0) return;

        float cx = w / 2f;
        float cy = h / 2f;
        float strokeWidth = minDim * 0.068f;
        float outerPadding = strokeWidth * 1.15f;
        float radius = (minDim / 2f) - outerPadding;

        // Subtle outer ambient ring
        outerRingPaint.setStrokeWidth(minDim * 0.006f);
        canvas.drawCircle(cx, cy, radius + strokeWidth * 0.85f, outerRingPaint);

        if (pulsing) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(minDim * 0.012f);
            int alpha = (int) (35 + 75 * (1f - pulsePhase));
            p.setColor(Color.argb(alpha,
                    Color.red(accentStartColor),
                    Color.green(accentStartColor),
                    Color.blue(accentStartColor)));
            canvas.drawCircle(cx, cy, radius + strokeWidth * (0.25f + pulsePhase * 0.7f), p);
        }

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        trackPaint.setStrokeWidth(strokeWidth);
        canvas.drawArc(arcRect, START_ANGLE, SWEEP_ANGLE, false, trackPaint);

        float sweep = Math.max(0f, Math.min(1f, animatedSweepFraction)) * SWEEP_ANGLE;
        if (sweep > 0.5f) {
            glowPaint.setStrokeWidth(strokeWidth * 1.55f);
            glowPaint.setColor(Color.argb(55,
                    Color.red(accentStartColor),
                    Color.green(accentStartColor),
                    Color.blue(accentStartColor)));
            canvas.drawArc(arcRect, START_ANGLE, sweep, false, glowPaint);

            progressPaint.setStrokeWidth(strokeWidth);
            canvas.drawArc(arcRect, START_ANGLE, sweep, false, progressPaint);
        }

        // Draw scale ticks and labels inside the arc
        float tickOuterR = radius - strokeWidth * 0.82f;
        float tickInnerR = tickOuterR - minDim * 0.032f;
        float labelR = tickInnerR - minDim * 0.068f;
        tickPaint.setStrokeWidth(minDim * 0.008f);
        tickActivePaint.setStrokeWidth(minDim * 0.009f);
        tickLabelPaint.setTextSize(minDim * 0.042f);

        for (int i = 0; i < SCALE_MARKS.length; i++) {
            float frac = i / (float) (SCALE_MARKS.length - 1);
            double angleRad = Math.toRadians(START_ANGLE + frac * SWEEP_ANGLE);
            float cos = (float) Math.cos(angleRad);
            float sin = (float) Math.sin(angleRad);
            boolean active = frac <= animatedSweepFraction + 0.001f && animatedSweepFraction > 0.01f;

            canvas.drawLine(
                    cx + cos * tickInnerR,
                    cy + sin * tickInnerR,
                    cx + cos * tickOuterR,
                    cy + sin * tickOuterR,
                    active ? tickActivePaint : tickPaint
            );

            float lx = cx + cos * labelR;
            float ly = cy + sin * labelR + (tickLabelPaint.getTextSize() * 0.35f);
            canvas.drawText(SCALE_LABELS[i], lx, ly, tickLabelPaint);
        }

        // Draw glowing indicator tip
        if (sweep > 0.5f) {
            double tipRad = Math.toRadians(START_ANGLE + sweep);
            float tx = cx + (float) Math.cos(tipRad) * radius;
            float ty = cy + (float) Math.sin(tipRad) * radius;
            canvas.drawCircle(tx, ty, strokeWidth * 0.72f, tipHaloPaint);
            canvas.drawCircle(tx, ty, strokeWidth * 0.30f, tipPaint);
        }

        // Center Typography
        String valueText = FormatUtils.formatSpeed(displayedMbps, useMbPerSec);
        String unitText = getContext().getString(useMbPerSec ? R.string.unit_mbs : R.string.unit_mbps);

        valuePaint.setTextSize(minDim * 0.19f);
        unitPaint.setTextSize(minDim * 0.056f);
        phasePaint.setTextSize(minDim * 0.044f);

        canvas.drawText(phaseLabel, cx, cy - minDim * 0.105f, phasePaint);
        canvas.drawText(valueText, cx, cy + minDim * 0.075f, valuePaint);
        canvas.drawText(unitText, cx, cy + minDim * 0.165f, unitPaint);
    }

    /**
     * Maps real Mbps onto the 8 piecewise segments (0, 5, 10, 25, 50, 100, 250, 500, 1000).
     */
    private float speedToFraction(double mbps) {
        if (mbps <= 0.0) return 0f;
        if (mbps >= SCALE_MARKS[SCALE_MARKS.length - 1]) return 1f;
        for (int i = 0; i < SCALE_MARKS.length - 1; i++) {
            double low = SCALE_MARKS[i];
            double high = SCALE_MARKS[i + 1];
            if (mbps >= low && mbps <= high) {
                double segFrac = (mbps - low) / (high - low);
                return (float) ((i + segFrac) / (SCALE_MARKS.length - 1));
            }
        }
        return 1f;
    }
}

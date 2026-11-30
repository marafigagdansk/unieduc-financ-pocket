package com.unieduc.financaspocket.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.unieduc.financaspocket.model.CategorySummary;
import com.unieduc.financaspocket.util.FinanceUtils;

import java.util.ArrayList;
import java.util.List;

public class DonutChartView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint slicePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint percentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();

    private List<CategorySummary> items = new ArrayList<>();
    private double totalExpense = 0.0;

    public DonutChartView(Context context) {
        super(context);
        init();
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setColor(Color.parseColor("#E5EEFF"));
        trackPaint.setStrokeWidth(16f * density);

        slicePaint.setStyle(Paint.Style.STROKE);
        slicePaint.setStrokeCap(Paint.Cap.BUTT);
        slicePaint.setStrokeWidth(16f * density);

        labelPaint.setColor(Color.parseColor("#3D4A42"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(11f * density);

        valuePaint.setColor(Color.parseColor("#0B1C30"));
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(16f * density);
        valuePaint.setFakeBoldText(true);

        percentPaint.setColor(Color.parseColor("#B90538"));
        percentPaint.setTextAlign(Paint.Align.CENTER);
        percentPaint.setTextSize(11f * density);
        percentPaint.setFakeBoldText(true);
    }

    public void setData(List<CategorySummary> summaries, double totalExpense) {
        this.items = summaries != null ? summaries : new ArrayList<>();
        this.totalExpense = totalExpense;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height);
        float stroke = trackPaint.getStrokeWidth();
        float pad = stroke / 2f + 6f;

        float left = (width - size) / 2f + pad;
        float top = (height - size) / 2f + pad;
        float right = left + size - 2f * pad;
        float bottom = top + size - 2f * pad;
        arcBounds.set(left, top, right, bottom);

        // Anel de fundo
        canvas.drawArc(arcBounds, 0f, 360f, false, trackPaint);

        if (totalExpense > 0 && !items.isEmpty()) {
            float startAngle = -90f;
            for (CategorySummary summary : items) {
                float sweep = (float) ((summary.getTotal() / totalExpense) * 360.0);
                if (sweep <= 0f) continue;
                slicePaint.setColor(summary.getColor());
                canvas.drawArc(arcBounds, startAngle, Math.max(sweep - 2f, 1f), false, slicePaint);
                startAngle += sweep;
            }
        }

        float cx = width / 2f;
        float cy = height / 2f;
        float density = getResources().getDisplayMetrics().density;

        canvas.drawText("Total Despesas", cx, cy - 12f * density, labelPaint);
        canvas.drawText(FinanceUtils.formatCurrency(totalExpense), cx, cy + 8f * density, valuePaint);
        canvas.drawText(totalExpense > 0 ? "100%" : "0%", cx, cy + 25f * density, percentPaint);
    }
}

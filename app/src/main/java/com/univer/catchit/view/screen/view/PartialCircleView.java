package com.univer.catchit.view.screen.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;

public class PartialCircleView extends View {
    private Paint circlePaint;
    private Paint partialPaint;

    public PartialCircleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 원 전체를 그릴 페인트
        circlePaint = new Paint();
        circlePaint.setColor(Color.LTGRAY); // 전체 원의 색상
        circlePaint.setStyle(Paint.Style.FILL);

        // 하단 부분을 그릴 페인트
        partialPaint = new Paint();
        partialPaint.setColor(Color.RED); // 하단 부분 색상
        partialPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(width, height) / 2;

        Debug.showDebug("------------------height>>"+ height);
        Debug.showDebug("------------------width>>"+ width);
        Debug.showDebug("------------------radius>>"+ radius);
        Debug.showDebug("------------------DESTINY>>"+ DefineUtil.DESTINY);

        // 원 그리기
        canvas.drawCircle(width / 2, height / 2, radius, circlePaint);

        // 하단의 18 높이만큼을 그릴 각도 계산 (18/70의 비율에 해당하는 각도 계산)
        float partialHeight = 18;
        float totalHeight = 70;
        float sweepAngle = (partialHeight / totalHeight) * 180f; // 18 높이에 해당하는 각도 계산

        // 원의 좌표를 유지하면서, 아크 그리기
        RectF rectF = new RectF(
                width / 2 - radius, // 좌측
                height / 2 - radius, // 상단
                width / 2 + radius, // 우측
                height / 2 + radius // 하단
        );

        // 하단 부분만 색칠하기 (아크 시작 각도와 그릴 각도를 조정)
        canvas.drawArc(
                rectF,  // 원의 범위를 지정
                180f - (sweepAngle / 2), // 시작 각도 (하단 중심에서 시작)
                sweepAngle,  // 계산된 각도만큼 색칠
                true,   // 원을 채우기
                partialPaint
        );
    }
}
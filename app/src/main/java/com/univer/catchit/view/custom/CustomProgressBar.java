package com.univer.catchit.view.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.univer.catchit.utils.DefineUtil;

public class CustomProgressBar extends View {

    private Paint paint;
    private RectF rect;
    private float startAngle = 180; // 시작 각도
    private float sweepAngle = 180; // 그려질 각도
    private float progress = 0; // 진행 상황 (0~100)
    private Paint backgroundPaint; // 배경 색을 위한 Paint

    public CustomProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setColor(Color.BLUE);
        paint.setStrokeWidth(10* DefineUtil.DESTINY);
        paint.setStrokeCap(Paint.Cap.ROUND); // 둥근 끝 부분 설정
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(true);

        // 배경 Paint 설정
        backgroundPaint = new Paint();
        backgroundPaint.setColor(Color.LTGRAY); // 배경색 (연한 회색)
        backgroundPaint.setStyle(Paint.Style.FILL); // 채우기 스타일

    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);


        // 부모 뷰의 너비와 높이
        int width = getWidth();
        int height = getHeight();
        int padding = 20; // 여백 설정

        // 부모 뷰의 크기를 기준으로 RectF 설정
        int size = Math.min(width, height); // 정사각형을 위해 너비와 높이 중 작은 값 사용
        int left = (width - size) / 2;
        int top = (height - size) / 2;
        int right = (width + size) / 2;
        int bottom = (height + size) / 2;

        // 정사각형 형태의 RectF 설정
        rect = new RectF(left + padding, top + padding, right - padding, bottom - padding);

        // RectF 영역의 배경 그리기
        canvas.drawRect(left, top, right, bottom, backgroundPaint);

        // 배경용 반원 그리기
        paint.setColor(Color.parseColor("#f1f1f1"));
        canvas.drawArc(rect, startAngle, sweepAngle, false, paint);

        // 진행 상태 반원 그리기
        paint.setColor(Color.parseColor("#8de5db"));
        canvas.drawArc(rect, startAngle, (sweepAngle * (progress / 100)), false, paint);
    }

    public void setProgress(float progress) {
        this.progress = progress;
        invalidate(); // 뷰를 다시 그려서 갱신
    }

    public RectF getArcBounds() {
        return rect;
    }
}

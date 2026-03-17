package com.univer.catchit.view.custom;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatImageView;

import com.univer.catchit.R;


public class RadiusImageView extends AppCompatImageView {

	private static final int[] ATTRS = new int[] {
			android.R.attr.textSize,
			android.R.attr.textColor
	};
	public float radius = 18.0f;

	public RadiusImageView(Context context) {
		super(context);
	}

	public RadiusImageView(Context context, AttributeSet attrs) {
		super(context, attrs);
		TypedArray a = context.obtainStyledAttributes(attrs, ATTRS);
		a.recycle();
		a = context.obtainStyledAttributes(attrs, R.styleable.RadiusImageView);
		int r = a.getDimensionPixelSize(R.styleable.RadiusImageView_riCornerRadius, 18);
//		Debug.showDebug("r:"+r);
		this.radius = r;
	}

	public RadiusImageView(Context context, AttributeSet attrs, int defStyle) {
		super(context, attrs, defStyle);
		TypedArray a = context.obtainStyledAttributes(attrs, ATTRS);
		a.recycle();
		a = context.obtainStyledAttributes(attrs, R.styleable.RadiusImageView);

		int r = a.getDimensionPixelSize(R.styleable.RadiusImageView_riCornerRadius, 18);
//		Debug.showDebug("r:"+r);
		this.radius = r;
	}

	@Override
	protected void onDraw(Canvas canvas) {
//		float radius = 50f;

		Path clipPath = new Path();
		RectF rect = new RectF(0, 0, this.getWidth(), this.getHeight());
		clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
		canvas.clipPath(clipPath);
		super.onDraw(canvas);
	}
}
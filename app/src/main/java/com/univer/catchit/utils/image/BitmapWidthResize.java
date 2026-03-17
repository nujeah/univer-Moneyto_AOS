package com.univer.catchit.utils.image;


import android.graphics.Bitmap;

import com.squareup.picasso.Transformation;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.FileUtil;


public class BitmapWidthResize implements Transformation{

	private	int width;
	
	public BitmapWidthResize(int width){
		Debug.showDebug("원하는 넓이 : "+ width);
		this.width = width;
	}
	
	@Override
	public String key() {
		return "square()";
	}

	@Override
	public Bitmap transform(Bitmap arg0) {
		Bitmap loadedImage = FileUtil.resizeBitmapWithWidth(arg0, width);
		Debug.showDebug("넓이 : "+ loadedImage.getWidth());
		Debug.showDebug("높이 : "+ loadedImage.getHeight());
		if (arg0 != loadedImage) {
			arg0.recycle();
		}
		return loadedImage;
	}

}

package com.univer.catchit.listener;

import android.graphics.Bitmap;

public interface TakePictureListener {
	public void takePicture(Bitmap bm);
	public void takePicture(Bitmap bm, String imageFilePath);
	public void takeFile( String path, String mimeType);

}

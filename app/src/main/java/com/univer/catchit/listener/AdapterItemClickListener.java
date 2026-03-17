package com.univer.catchit.listener;

import android.view.View;


/**
 * @author hyojoong2
 */
public interface AdapterItemClickListener {
	void onAdapterItemClick(View view, int position);
	void onAdapterItemClick(View view, Object data);
	void onAdapterItemLongClick(View view, int position);

}

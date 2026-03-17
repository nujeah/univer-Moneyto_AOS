package com.univer.catchit.base;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;


/**
 * Created by wonderland on 16. 5. 17..
 */
public abstract class BaseFragment extends Fragment implements CallRetrofit.NetworkCallback {

	//public Tracker mTracker;


	public abstract void init(); /* 초기화 */
	public abstract void dataUpdate(); /* 데이터 업데이트 */
	public abstract void uiRefresh(); /* 화면 갱신 */
	public abstract void onBack();
	public int flameLayoutId;
	public CallRetrofit callRetrofit;
	public BaseActivity baseActivity;
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		callRetrofit = new CallRetrofit(this,getActivity());
		baseActivity = (BaseActivity) getActivity();
	}

	@Override
	public void onStart() {
		super.onStart();
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
	}



	@Override
	public void onActivityCreated(@Nullable Bundle savedInstanceState) {
		super.onActivityCreated(savedInstanceState);
		//flameLayoutId = ((ViewGroup)getView().getParent()).getId();
	}



	public void showLoading() {
		if (getActivity() != null && getActivity() instanceof BaseActivity)
			((BaseActivity) getActivity()).showLoading();
	}

	public void hideLoading() {
		if (getActivity() != null && getActivity() instanceof BaseActivity)
			((BaseActivity) getActivity()).hideLoading();
	}

	/**
	 * fragment가 현재 동작하는 중인지 확인
	 * @return 현재 add 되어 있고 activity가 동작 중이라면 true, 아니라면 false
	 */
	public boolean isFragmentCurrentRunning() {
		if (isAdded() && getActivity() != null && !getActivity().isFinishing())
			return true;
		else
			return false;
	}

	@Override
	public void onNetworkEnd(int networkCode, NetworkJson resultData) {
		hideLoading();
	}

	@Override
	public void onNetworkStart(int networkCode) {
		showLoading();

	}

	@Override
	public void onNetworkFail(int networkCode, NetworkJson resultData) {
		hideLoading();
	}


}

package com.univer.catchit.base;

import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.network.CallRetrofit;
import com.univer.catchit.utils.Debug;


/**
 * Created by wonderland on 16. 5. 17..
 */
public abstract class BaseDlgFragment extends DialogFragment implements CallRetrofit.NetworkCallback {

	//public Tracker mTracker;

	public CallRetrofit callRetrofit;
	public abstract void init(); /* 초기화 */
	public abstract void dataUpdate(); /* 데이터 업데이트 */
	public abstract void uiRefresh(); /* 화면 갱신 */
	public abstract void dlgDismiss();
	public abstract void dlgCancel();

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
	public void onDismiss(@NonNull DialogInterface dialog) {
		dlgDismiss();
		super.onDismiss(dialog);
		Debug.showDebug("-------------------->> onDismiss");

	}

	@Override
	public void onCancel(@NonNull DialogInterface dialog) {
		dlgCancel();
		super.onCancel(dialog);
		Debug.showDebug("-------------------->> onCancel");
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

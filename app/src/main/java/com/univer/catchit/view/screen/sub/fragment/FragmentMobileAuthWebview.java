package com.univer.catchit.view.screen.sub.fragment;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.gson.Gson;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentWebBinding;
import com.univer.catchit.network.RetrofitClient;
import com.univer.catchit.utils.Debug;
import org.greenrobot.eventbus.EventBus;
import java.net.URISyntaxException;


public class FragmentMobileAuthWebview extends BaseFragment {

    private FragmentWebBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWebBinding.inflate(inflater, container, false);
        init();
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void init() {

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("본인인증");
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        웹뷰 설정
         */
        binding.web.getSettings().setJavaScriptEnabled(true);	//필수설정(true)
        binding.web.getSettings().setDomStorageEnabled(true);		//필수설정(true)
        binding.web.getSettings().setJavaScriptCanOpenWindowsAutomatically(true);	//필수설정(true)
        binding.web.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        binding.web.getSettings().setLoadsImagesAutomatically(true);
        binding.web.getSettings().setSupportMultipleWindows(false);
        binding.web.getSettings().setLoadWithOverviewMode(true);
        binding.web.getSettings().setUseWideViewPort(true);
        binding.web.addJavascriptInterface(new WebViewInterface(getActivity()), "AndroidInterface");


        binding.web.setWebViewClient(new DemoWebViewClient());
        binding.web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, android.os.Message resultMsg) {
                // 새 창을 열지 않고 현재 WebView에서 처리
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(view);
                resultMsg.sendToTarget();
                return true;
            }
        });
        binding.web.loadUrl(RetrofitClient.MOBILE_AUTH_URL);

    }

    /*
    안드로이드 자바스크립스 인터페이스 설정
     */
    private class WebViewInterface {
        Activity activity;
        Handler uiHandler;
        public WebViewInterface(Activity activity){
            this.activity = activity;
            uiHandler = new Handler();
        }
        @JavascriptInterface
        public void receiveDataFromJs(String message) {
            uiHandler.post(new Runnable() {
                @Override
                public void run() {
                    Gson gson = new Gson();
                    NetworkData data = gson.fromJson(message, NetworkData.class);
                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.MOBILE_AUTH_COMPLETE,data));
                    activity.finish();
                }
            });
        }
    }
    public class DemoWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            //웹뷰 내 표준창에서 외부앱(통신사 인증앱)을 호출하려면 intent:// URI를 별도로 처리해줘야 합니다.
            //다음 소스를 적용 해주세요.
            if (url.startsWith("intent://")) {
                Intent intent = null;
                try {
                    intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                    if (intent != null) {
                        //앱실행
                        startActivity(intent);
                    }
                } catch (URISyntaxException e) {
                    //URI 문법 오류 시 처리 구간

                } catch (ActivityNotFoundException e) {
                    String packageName = intent.getPackage();
                    if (!packageName.equals("")) {
                        // 앱이 설치되어 있지 않을 경우 구글마켓 이동
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
                    }
                }
                //return  값을 반드시 true로 해야 합니다.
                return true;

            } else if (url.startsWith("https://play.google.com/store/apps/details?id=") || url.startsWith("market://details?id=")) {
                //표준창 내 앱설치하기 버튼 클릭 시 PlayStore 앱으로 연결하기 위한 로직
                Uri uri = Uri.parse(url);
                String packageName = uri.getQueryParameter("id");
                if (packageName != null && !packageName.equals("")) {
                    // 구글마켓 이동
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
                }
                //return  값을 반드시 true로 해야 합니다.
                return true;
            }
            //return  값을 반드시 false로 해야 합니다.
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
        }
    }

    @Override
    public void dataUpdate() {
    }

    @Override
    public void uiRefresh() {



    }
    @Override
    public void onBack() {

    }


    @Override
    public void onNetworkStart(int networkCode) {

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {

    }
}




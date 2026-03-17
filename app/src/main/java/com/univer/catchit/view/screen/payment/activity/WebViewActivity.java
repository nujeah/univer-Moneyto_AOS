package com.univer.catchit.view.screen.payment.activity;


import static com.univer.catchit.network.RetrofitClient.PG_URL;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;


import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;

public class WebViewActivity extends BaseActivity {
    private static final String TAG = "NICE";
//    private static final String MERCHANT_URL = "https://web.nicepay.co.kr/demo/v3/mobileReq.jsp";
    //private static final String MERCHANT_URL = "https://staging.nicepay.co.kr/smart/payRequest.jsp";

    private NetworkData pgInfo;
    private WebView mWebView = null;

    @Override
    public void init() {

    }

    @Override
    public void dataUpdate() {

    }

    @Override
    public void uiRefresh() {

    }

//    @Override
//    public void onBackPressed() {
//
//    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        setContentView(R.layout.activity_webview);

        pgInfo = (NetworkData) getIntent().getSerializableExtra(DefineUtil.INTENT_KEY.DATA);

        mWebView = (WebView)findViewById(R.id.webview);

        //setup default
        mWebView.setWebViewClient(new WebViewClientClass());

        //javascript allow
        mWebView.getSettings().setJavaScriptEnabled(true);

        //use local storage
        mWebView.getSettings().setDomStorageEnabled(true);

        //alert
        mWebView.setWebChromeClient(new WebChromeClient() {

        });

        //setup cache
        /*
         * WebView에서 캐시사용 관련 Default 설정은 WebSettings.LOAD_DEFAULT 입니다.
         * ex) mWebView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
         * 가급적 캐시 사용 설정을 변경하지 않을것을 권고 드립니다.
         * @중요 : 'WebSettings.LOAD_CACHE_ELSE_NETWORK' 로 변경금지.
         * @중요 : Do not change the setting to 'WebSettings.LOAD_CACHE_ELSE_NETWORK'
        */

        mWebView.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);

        //setup cookie
        if( Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP ) {    //Android 5.0 이상
            mWebView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
            cookieManager.setAcceptThirdPartyCookies(mWebView, true);
        } else {
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
        }

        String postData = "token="+ ProjectManager.getAccessToken();
        if(!TextUtil.isNull(pgInfo.point_product_id))postData += "&point_product_id="+ pgInfo.point_product_id;
        if(!TextUtil.isNull(pgInfo.pet_image_id))postData += "&pet_image_id="+ pgInfo.pet_image_id;


        //load url
        mWebView.postUrl(PG_URL, postData.getBytes(StandardCharsets.UTF_8));
    }

    private class WebViewClientClass extends WebViewClient {
        // API 수준 24 이상을 위한 메서드
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            String url = request.getUrl().toString();
            return handleUrl(url);
        }
    }

    private boolean handleUrl(String url) {
        if (!URLUtil.isNetworkUrl(url) && !URLUtil.isJavaScriptUrl(url)) {
            final Uri uri;
            try {
                uri = Uri.parse(url);
            } catch (Exception e) {
                return false;
            }

            if ("intent".equals(uri.getScheme())) {
                return startSchemeIntent(url);
            }
            if ("moneyto".equals(uri.getScheme())) {
                return startPayResult(url);
            }
            else {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        } else {
            return false;
        }
    }
    private boolean startPayResult(String url){
        Uri uri = Uri.parse(url);
        Debug.showDebug("---------------------------->>"+url);
        String result = uri.getQueryParameter("result");
        String code = uri.getQueryParameter("code");
        String pay_type = uri.getQueryParameter("pay_type");
        String msg = uri.getQueryParameter("msg");
        if(result.equals("-1")){
            if(!TextUtil.isNull(msg)){
                Debug.showToast(WebViewActivity.this,msg);
            }else{
                Debug.showToast(WebViewActivity.this,"결제에 실패하였습니다.");
            }
            finish();
        }else if(result.equals("1")){
            Debug.showToast(WebViewActivity.this,"결제에 성공하였습니다.");
            finish();
            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE));
        }

        return  true;
    }

    private boolean startSchemeIntent(String url) {
        final Intent schemeIntent;

        try {
            schemeIntent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
        } catch (URISyntaxException e) {
            return false;
        }

        try {
            startActivity(schemeIntent);
            return true;
        } catch (ActivityNotFoundException e) {
            final String packageName = schemeIntent.getPackage();

            if (!TextUtils.isEmpty(packageName)) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName)));
                return true;
            }
        }

        return false;
    }

    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.NETWORK_CONNECT_FAIL){
            //showNetrworkErrorPopup();
        }
    }
}

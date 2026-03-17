package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentMyProductDetailBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;


public class FragmentMyProductDetail extends BaseFragment {


    private FragmentMyProductDetailBinding binding;
    private BaseActivity baseActivity;
    private NetworkData receiveData;
    private NetworkData orderInfo;

    public void setData(NetworkData receiveData){
        this.receiveData = receiveData;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyProductDetailBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);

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
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void onStart() {
        super.onStart();
        dataUpdate();
    }

    @Override
    public void init() {

        if(receiveData==null){
            baseActivity.finish();
            return;
        }

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.txtTitle.setText("내 상품");

        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });
        binding.llCouponNumberCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                TextUtil.textToClipboardCopy(baseActivity, orderInfo.coupon_num);
                baseActivity.showAlert2(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                },"닫기","쿠폰번호가 복사되었어요!",false);
            }
        });

        binding.txtGiftManage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "manage_state";
                params.user_gift_id = orderInfo.user_gift_id;
                if(view.isSelected()){
                    // 사용 완료처리된 상태
                    params.exchange_use_yn = "n";
                }
                else{
                    // 사용 전 상태
                    params.exchange_use_yn = "y";
                }
                callRetrofit.gift(NetworkConstant.GIFT_MANAGE_STATE, params);
            }
        });

        dataUpdate();


    }



    @Override
    public void dataUpdate() {

        NetworkData params = new NetworkData();
        params.func_type = "order_detail";
        params.user_gift_id = receiveData.user_gift_id;
        callRetrofit.gift(NetworkConstant.GIFT_ORDER_DETAIL, params);

    }

    @Override
    public void uiRefresh() {
        if(orderInfo == null){
            baseActivity.finish();
            return;
        }

        if(orderInfo.supplier.equals("honey")){
            binding.txtBrandName.setText(orderInfo.rcompany_name);
            binding.txtWarningMessage.setText(orderInfo.rcompany_name+" 유의사항");
            Picasso.get().load(orderInfo.goods_info_url).into(binding.imgProduct);
            String exchangeEnddate = TimeUtil.timeConvert(orderInfo.exchange_enddate,"yyyyMMdd", "yyyy.MM.dd까지");
            binding.txtProductExpireDate.setText(exchangeEnddate);
        }else{
            binding.txtBrandName.setText(orderInfo.brand_name);
            binding.txtWarningMessage.setText(orderInfo.brand_name+" 유의사항");
            Picasso.get().load(orderInfo.goods_img_b).into(binding.imgProduct);
            String exchangeEnddate = TimeUtil.timeConvert(orderInfo.exchange_enddate,"yyyyMMddHHmmss", "yyyy.MM.dd까지");
            binding.txtProductExpireDate.setText(exchangeEnddate);
            Debug.showDebug("---------------------->>"+orderInfo.coupon_img_url);
        }

        binding.txtProductName.setText(orderInfo.goods_name);
        binding.txtProductCouponNumber.setText(orderInfo.coupon_num);
        binding.txtStatusComment.setText(orderInfo.exchange_status_comment);


        if(!TextUtil.isNull(orderInfo.coupon_num)){
            String couponNum = orderInfo.coupon_num.replace("-","");
            Bitmap barcodeBitmap = generateBarcode(couponNum);
            binding.imgBarcode.setImageBitmap(barcodeBitmap);
        }


        binding.txtGiftManage.setSelected(false);
        binding.txtGiftManage.setEnabled(true);
        if(orderInfo.expire_yn.equals("y")){
            binding.txtGiftManage.setEnabled(false);
            binding.txtGiftManage.setText("기간 만료");
        }else{
            if(orderInfo.exchange_status.equals("0")){
                binding.txtGiftManage.setText("쿠폰 사용 완료");
            }else{
                binding.txtGiftManage.setSelected(true);
                binding.txtGiftManage.setText("사용 완료 취소하기");
            }
        }


    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        super.onNetworkStart(networkCode);

    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
        if(networkCode == NetworkConstant.GIFT_ORDER_DETAIL){
            orderInfo = null;
            orderInfo = resultData.data;
            uiRefresh();
        }else if(networkCode == NetworkConstant.GIFT_MANAGE_STATE){
            dataUpdate();
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);


    }

    @Subscribe
    public void onEvent(final EventData event) {

    }


    public Bitmap generateBarcode(String couponCode) {
        try {
            MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            return barcodeEncoder.createBitmap(
                    multiFormatWriter.encode(couponCode, BarcodeFormat.CODE_128, 600, 300)
            );
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

}




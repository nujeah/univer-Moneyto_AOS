package com.univer.catchit.view.screen.sub.fragment;

import android.graphics.Paint;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.DlgData;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentProductDetailBinding;
import com.univer.catchit.listener.DialogListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.ProjectManager;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.dialog.DlgAlertProductConfirm;
import com.univer.catchit.view.dialog.DlgAlertProductNeedBasicPet;
import com.univer.catchit.view.dialog.DlgAlertProductPaymentComplete;
import com.univer.catchit.view.dialog.DlgAlertProductShortagePoint;
import com.univer.catchit.view.dialog.DlgAlertProductWarning;
import com.univer.catchit.view.dialog.DlgTodayNoGiftconPayment;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;


public class FragmentProductDetail extends BaseFragment {


    private FragmentProductDetailBinding binding;
    private BaseActivity baseActivity;
    private NetworkData receiveData;
    private NetworkData productInfo;
    private boolean isPetProduct = false;
    private boolean isGiftProduct = false;
    private boolean isNetworkIng =false;
    private NetworkData paymentCompleteInfo;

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
        binding = FragmentProductDetailBinding.inflate(inflater, container, false);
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
        // 결제 완료페이지가 안떴을경우
        if(isPayComplete){
            isPayComplete = false;
            if(dlgAlertProductPaymentComplete!=null &&
                    dlgAlertProductPaymentComplete.isAdded() &&
                    dlgAlertProductPaymentComplete.isVisible()){
                return;
            }
            dlgAlertProductPaymentComplete = null;
            dlgAlertProductPaymentComplete = new DlgAlertProductPaymentComplete();
            dlgAlertProductPaymentComplete.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        if(isPetProduct){
                            baseActivity.finish();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET_CLOSE,productInfo));
                        }else{
                            baseActivity.finish();
                        }

                    }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        if(isPetProduct){
                            baseActivity.finish();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET,productInfo));
                        }
                        if(isGiftProduct){
                            baseActivity.finish();
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT, null,false);
                        }

                    }
                }
            }, productInfo);
            baseActivity.dialogShow(dlgAlertProductPaymentComplete,"DLG_ALERT_PRODUCT_PAYMENT_COMPLETE");
        }
    }

    @Override
    public void init() {

        if(receiveData==null){
            baseActivity.finish();
            return;
        }
        if(!TextUtil.isNull(receiveData.pet_id)) isPetProduct = true;
        if(!TextUtil.isNull(receiveData.gift_id)) isGiftProduct = true;

        /*
        타이틀 설정
         */
        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        if(isGiftProduct)binding.viewTitle.txtTitle.setText("상품 상세");

        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });

        /*
        클릭 설정
         */
        binding.txtProductPaymentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData popupInfo = (isGiftProduct) ? receiveData : productInfo;
                DlgAlertProductConfirm dlgAlertProductConfirm = new DlgAlertProductConfirm();
                dlgAlertProductConfirm.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            NetworkData params = new NetworkData();
                            if(isPetProduct){
                                paymentCompleteInfo = productInfo;
                                params.func_type = "payment";
                                params.pet_image_id = productInfo.pet_image_id;
                                callRetrofit.product(NetworkConstant.PRODUCT_PAYMENT, params);
                            }
                            if(isGiftProduct){
                                if(!isNetworkIng){
                                    isNetworkIng = true;
                                    paymentCompleteInfo = receiveData;
                                    params.func_type = "payment_kt";
                                    params.gift_id = receiveData.gift_id;
                                    callRetrofit.gift(NetworkConstant.GIFT_PAYMENT, params);
                                }

                            }


                        }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM2){
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.POINT_PRODUCT,null,false);
                        }
                    }
                },popupInfo);
                baseActivity.dialogShow(dlgAlertProductConfirm,"DLG_ALERT_PRODUCT_CONFIRM");
            }
        });

        binding.txtProductPointPaymentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData popupInfo = (isGiftProduct) ? receiveData : productInfo;
                DlgAlertProductConfirm dlgAlertProductConfirm = new DlgAlertProductConfirm();
                dlgAlertProductConfirm.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                            NetworkData params = new NetworkData();
                            if(isPetProduct){
                                if(productInfo == null)return;
                                if(TextUtil.isNull(productInfo.pet_image_id))return;
                                paymentCompleteInfo = productInfo;
                                params.func_type = "payment";
                                params.pet_image_id = productInfo.pet_image_id;
                                callRetrofit.product(NetworkConstant.PRODUCT_PAYMENT, params);
                            }
                            if(isGiftProduct){
                                if(!isNetworkIng){
                                    isNetworkIng = true;
                                    paymentCompleteInfo = receiveData;
                                    params.func_type = "payment_kt";
                                    params.gift_id = receiveData.gift_id;
                                    callRetrofit.gift(NetworkConstant.GIFT_PAYMENT, params);
                                }

                            }


                        }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM2){
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.POINT_PRODUCT,null,false);
                        }
                    }
                },popupInfo);
                baseActivity.dialogShow(dlgAlertProductConfirm,"DLG_ALERT_PRODUCT_CONFIRM");
            }
        });

        binding.txtProductPricePaymentGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(productInfo!=null && productInfo.upgrade_yn.equals("y")){
                        NetworkData params = new NetworkData();
                        params.func_type = "payment_check";
                        params.pet_image_id = productInfo.pet_image_id;
                        callRetrofit.product(NetworkConstant.PRODUCT_PAYMENT_CHECK, params);
                }else{
//                    String tag = (String) view.getTag();
//                    baseActivity.purchaseItem(tag);
                    baseActivity.goPgWeb(productInfo);
                }
            }
        });

        binding.llBrandInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData giftInfo = new NetworkData();
                giftInfo.brand_code = receiveData.brand_code;
                giftInfo.brand_name = receiveData.brand_name;
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.GIFTCON_SEARCH, giftInfo, false);
            }
        });
        binding.txtProductWarningComment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DlgAlertProductWarning dlgAlertProductWarning = new DlgAlertProductWarning();
                dlgAlertProductWarning.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                }, receiveData.content);
                baseActivity.dialogShow(dlgAlertProductWarning,"DLG_ALERT_PRODUCT_WARNING");
            }
        });

        binding.llPetPaymentWarning.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               view.setSelected(!view.isSelected());
               if(view.isSelected()){
                   binding.llPetPaymentWarningDetail.setVisibility(View.VISIBLE);
               }else{
                   binding.llPetPaymentWarningDetail.setVisibility(View.GONE);
               }
            }
        });

        /*
        초기 UI설정
         */
        binding.imgPoint.setVisibility(View.GONE);
        binding.llPriceInfo.setVisibility(View.GONE);
        binding.llBrandInfo.setVisibility(View.GONE);
        binding.txtProductWarningComment.setVisibility(View.GONE);
        binding.txtProductPaymentGo.setVisibility(View.GONE);
        binding.llPetPaymentButton.setVisibility(View.GONE);
        binding.llPetPaymentWarning.setVisibility(View.GONE);
        if(isGiftProduct){
            binding.txtProductPaymentGo.setVisibility(View.VISIBLE);
            binding.llBrandInfo.setVisibility(View.VISIBLE);
            binding.txtProductWarningComment.setVisibility(View.VISIBLE);
            TextUtil.textviewUnderLine(binding.txtProductWarningComment,binding.txtProductWarningComment.getText().toString());
        }else{
            binding.llPetPaymentButton.setVisibility(View.VISIBLE);
            binding.llPetPaymentWarning.setVisibility(View.VISIBLE);
        }


        /*
        기프티콘 상품일 경우 리스트에서 전달된 데이터로 구현
         */
        if(isGiftProduct){
            binding.txtBrandName.setText(receiveData.brand_name);
            binding.txtProductName.setText(receiveData.goods_name);
            binding.txtProductPoint.setText(TextUtil.makeStringWithComma(receiveData.sale_price,false)+"P");
            binding.txtProductExpireDate.setText("유효기간 : "+receiveData.valid_prd_day);
            Picasso.get().load(receiveData.goods_img_b).into(binding.imgProduct);
            Debug.showDebug("-------------------->>"+ receiveData.goods_img_b);
        }


    }



    @Override
    public void dataUpdate() {
        // 실시간 포인트를 가져오기 위해 사용자 정보 갱신
        NetworkData params2 = new NetworkData();
        params2.func_type = "select";
        callRetrofit.profile(NetworkConstant.PROFILE_SELECT, params2);


        if(isPetProduct){
            // 인앱 제품 가져오기

            ArrayList<NetworkData> petProductList = new ArrayList<>();
            if(!TextUtil.isNull(receiveData.price)){
                NetworkData priceInfo = new NetworkData();
                priceInfo.inapp_id = "pet_"+receiveData.price;
                petProductList.add(priceInfo);
                baseActivity.getInAppItem(petProductList);
            }


            // 펫 상세 데이터 가져오기
            NetworkData params = new NetworkData();
            params.func_type = "detail";
            params.pet_image_id = receiveData.pet_image_id;
            callRetrofit.product(NetworkConstant.PRODUCT_DETAIL, params);
        }



    }

    @Override
    public void uiRefresh() {


        if(isPetProduct && productInfo!=null){
            binding.imgPoint.setVisibility(View.VISIBLE);
            binding.txtProductName.setText(productInfo.pet_image_name);
            binding.txtProductPoint.setText(TextUtil.makeStringWithComma(productInfo.point,false)+"P");
            binding.txtProductExpireDate.setText("유효기간 : "+productInfo.expire_day);
            Picasso.get().load(productInfo.basic_image_path).into(binding.imgProduct);

            if(productInfo.upgrade_yn.equals("y"))binding.viewTitle.txtTitle.setText("스킨 구매");
            else binding.viewTitle.txtTitle.setText("펫 구매");

            binding.llPriceInfo.setVisibility(View.GONE);
            binding.llProductPricePaymentGo.setVisibility(View.GONE);
            if(!TextUtil.isNull(productInfo.price)) {
                binding.llProductPricePaymentGo.setVisibility(View.VISIBLE);
                binding.llPriceInfo.setVisibility(View.VISIBLE);
                binding.txtProductPricePaymentGo.setTag("pet_"+productInfo.price);
                binding.txtPrice.setText(TextUtil.makeStringWithComma(productInfo.price,false)+"원");

                binding.txtOrgPrice.setVisibility(View.GONE);
                binding.txtPriceTipComment.setVisibility(View.GONE);
                binding.llPriceTip.setVisibility(View.GONE);
                int price = TextUtil.getStringToInt(productInfo.price,0);
                int orgPrice = TextUtil.getStringToInt(productInfo.org_price,0);
                if(price< orgPrice){
                    binding.llPriceTip.setVisibility(View.VISIBLE);
                    binding.txtOrgPrice.setVisibility(View.VISIBLE);
                    binding.txtOrgPrice.setText(TextUtil.makeStringWithComma(productInfo.org_price,false)+"원");
                    binding.txtOrgPrice.setPaintFlags(binding.txtOrgPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                    if(!TextUtil.isNull(productInfo.pay_tip)){
                        binding.txtPriceTipComment.setVisibility(View.VISIBLE);
                        binding.txtPriceTipComment.setText(productInfo.pay_tip);
                    }
                }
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
        if(networkCode == NetworkConstant.PROFILE_SELECT){
            ProjectManager.saveNetworkUserInfo(resultData);
        }
        else if(networkCode == NetworkConstant.PRODUCT_DETAIL){
            productInfo = resultData.data;
            uiRefresh();
        }
        else if(networkCode ==NetworkConstant.PRODUCT_PAYMENT_CHECK){
//            String tag = (String) binding.txtProductPricePaymentGo.getTag();
//            baseActivity.purchaseItem(tag);
            baseActivity.goPgWeb(productInfo);
        }
        else if(networkCode == NetworkConstant.PRODUCT_PAYMENT || networkCode == NetworkConstant.GIFT_PAYMENT){
            if(isNetworkIng) isNetworkIng = false;
            if(networkCode ==NetworkConstant.PRODUCT_PAYMENT){
                EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE));
            }
            DlgAlertProductPaymentComplete dlgAlertProductPaymentComplete = new DlgAlertProductPaymentComplete();
            dlgAlertProductPaymentComplete.setDialogSetting(new DialogListener() {
                @Override
                public void onSendDlgData(DlgData dlgData) {
                    if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
                        if(isPetProduct){
                            baseActivity.finish();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET_CLOSE,paymentCompleteInfo));
                        }else{
                            baseActivity.finish();
                        }

                    }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
                        if(isPetProduct){
                            baseActivity.finish();
                            EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET,paymentCompleteInfo));
                        }
                        if(isGiftProduct){
                            baseActivity.finish();
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT, null,false);
                        }

                    }
                }
            }, paymentCompleteInfo);
            baseActivity.dialogShow(dlgAlertProductPaymentComplete,"DLG_ALERT_PRODUCT_PAYMENT_COMPLETE");
        }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.PRODUCT_PAYMENT
                ||networkCode == NetworkConstant.PRODUCT_PAYMENT_CHECK
                || networkCode == NetworkConstant.GIFT_PAYMENT){
            if(isNetworkIng) isNetworkIng = false;
            if(resultData.result_code == NetworkConstant.ResultCode.RESULT_SHORTAGE_POINT){
                DlgAlertProductShortagePoint dlgAlertProductShortagePoint = new DlgAlertProductShortagePoint();
                dlgAlertProductShortagePoint.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType ==DlgData.DLG_SELECT.CONFIRM){
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE,null,false);
                        }
                    }
                },productInfo);
                baseActivity.dialogShow(dlgAlertProductShortagePoint,"DLG_ALERT_PRODUCT_SHORTAGE_POINT");
            }
            else if(resultData.result_code == NetworkConstant.ResultCode.RESULT_TODAY_MAX_PAYMENT){
                DlgTodayNoGiftconPayment dlgTodayNoGiftconPayment = new DlgTodayNoGiftconPayment();
                dlgTodayNoGiftconPayment.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {

                    }
                });
                baseActivity.dialogShow(dlgTodayNoGiftconPayment,"DLG_TODAY_NO_GIFTCON_PAYMENT");
            }
            else if(resultData.result_code == NetworkConstant.ResultCode.RESULT_NEED_BASIC_PET){
                DlgAlertProductNeedBasicPet dlgAlertProductNeedBasicPet = new DlgAlertProductNeedBasicPet();
                dlgAlertProductNeedBasicPet.setDialogSetting(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                        if(dlgData!=null && dlgData.dlgBtnType ==DlgData.DLG_SELECT.CONFIRM){
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_FRIEND_INVITE,null,false);
                        }
                        if(dlgData!=null && dlgData.dlgBtnType ==DlgData.DLG_SELECT.CANCEL){
                            NetworkData petInfo = dlgData.selectData;
                            baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL, petInfo, true);
//                            paymentCompleteInfo = petInfo;
//                            NetworkData params = new NetworkData();
//                            params.func_type = "payment";
//                            params.pet_image_id = petInfo.pet_image_id;
//                            callRetrofit.product(NetworkConstant.PRODUCT_PAYMENT, params);
                        }
                    }
                },resultData.data, resultData.error_message);
                baseActivity.dialogShow(dlgAlertProductNeedBasicPet,"DLG_ALERT_PRODUCT_NEED_BASIC_PET");
            }else{
                baseActivity.showAlert2(new DialogListener() {
                    @Override
                    public void onSendDlgData(DlgData dlgData) {
                    }
                },"닫기",resultData.error_message,true);
            }
        }

    }


    private DlgAlertProductPaymentComplete dlgAlertProductPaymentComplete;
    private boolean isPayComplete = false;
    @Subscribe
    public void onEvent(final EventData event) {
        if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_STORE_COMPLETE){
            String orderInfo = (String) event.getData();
            NetworkData params = new NetworkData();
            paymentCompleteInfo = productInfo;
            params.func_type = "payment";
            params.pet_image_id = productInfo.pet_image_id;
            params.order_info = orderInfo;
            params.store_payment_yn = "y";
            callRetrofit.product(NetworkConstant.PRODUCT_PAYMENT, params);
        }else if(event.getEvent() == EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE){
            isPayComplete = true;
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    dlgAlertProductPaymentComplete = null;
//                    dlgAlertProductPaymentComplete = new DlgAlertProductPaymentComplete();
//                    dlgAlertProductPaymentComplete.setDialogSetting(new DialogListener() {
//                        @Override
//                        public void onSendDlgData(DlgData dlgData) {
//                            if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CANCEL){
//                                if(isPetProduct){
//                                    baseActivity.finish();
//                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET_CLOSE,productInfo));
//                                }else{
//                                    baseActivity.finish();
//                                }
//
//                            }else if(dlgData!=null && dlgData.dlgBtnType == DlgData.DLG_SELECT.CONFIRM){
//                                if(isPetProduct){
//                                    baseActivity.finish();
//                                    EventBus.getDefault().post(new EventData(EventData.EVENTBUS_TYPE.PAYMENT_COMPLETE_GO_PET,productInfo));
//                                }
//                                if(isGiftProduct){
//                                    baseActivity.finish();
//                                    baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MY_PRODUCT, null,false);
//                                }
//
//                            }
//                        }
//                    }, productInfo);
//                    baseActivity.dialogShow(dlgAlertProductPaymentComplete,"DLG_ALERT_PRODUCT_PAYMENT_COMPLETE");
//                }
//            },1000);

        }
    }

}




package com.univer.catchit.view.screen.sub.fragment;

import static android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentGiftconSearchListBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.network.NetworkConstant;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.GiftconProductAdapter;
import com.univer.catchit.view.adapter.GiftconSearchKeywordAdapter;
import com.univer.catchit.view.adapter.decoration.TwoGridSpacesItemDecoration;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import java.util.ArrayList;


public class FragmentGiftconSearchList extends BaseFragment {


    private FragmentGiftconSearchListBinding binding;
    private BaseActivity baseActivity;
    private GiftconProductAdapter giftconProductAdapter;
    private GiftconSearchKeywordAdapter giftconSearchKeywordAdapter;
    private ArrayList<NetworkData> giftconList;
    private ArrayList<NetworkData> keywordList;
    private NetworkData receiveData;

    private String keyword;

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
        binding = FragmentGiftconSearchListBinding.inflate(inflater, container, false);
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
    public void init() {

        /*
        타이틀 설정
         */
        if(receiveData!=null && !TextUtil.isNull(receiveData.brand_code)){
            binding.viewTitle.txtTitle.setVisibility(View.VISIBLE);
            binding.txtBrandTitle.setText(receiveData.brand_name);
        }else{
            binding.viewTitle.llEditBox.setVisibility(View.VISIBLE);
            binding.viewTitle.edCommon.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    if(charSequence!=null &&
                            charSequence.toString().length() >0){ // 단어 수정 시
                        binding.viewTitle.llEditDelete.setVisibility(View.VISIBLE);
                    }else{
                        binding.viewTitle.llEditDelete.setVisibility(View.GONE);
                    }
                }

                @Override
                public void afterTextChanged(Editable editable) {

                }
            });
            binding.viewTitle.llEditDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    binding.viewTitle.edCommon.setText(null);
                    uiRefresh();
                }
            });
            binding.viewTitle.edCommon.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                    if(i == IME_ACTION_SEARCH){
                        keyword = binding.viewTitle.edCommon.getText().toString();
                        search();
                    }
                    return false;
                }
            });
        }

        binding.viewTitle.imgBack.setVisibility(View.VISIBLE);
        binding.viewTitle.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                baseActivity.getOnBackPressedDispatcher().onBackPressed();
            }
        });



        /*
        어답터 설정
         */
        giftconSearchKeywordAdapter = new GiftconSearchKeywordAdapter(getActivity());
        giftconSearchKeywordAdapter.setParentAct((BaseActivity) getActivity());
        giftconSearchKeywordAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData keywordInfo = keywordList.get(position);
                binding.viewTitle.edCommon.setText(keywordInfo.keyword);
                keyword = binding.viewTitle.edCommon.getText().toString();
                search();
            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        LinearLayoutManager layoutManager = new LinearLayoutManager(baseActivity, LinearLayoutManager.HORIZONTAL, false);
        binding.listGiftconKeyword.setLayoutManager(layoutManager);
        binding.listGiftconKeyword.setAdapter(giftconSearchKeywordAdapter);


        giftconProductAdapter = new GiftconProductAdapter(getActivity());
        giftconProductAdapter.setParentAct((BaseActivity) getActivity());
        giftconProductAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

            @Override
            public void onAdapterItemClick(View view, int position) {
                NetworkData giftconInfo = giftconList.get(position);
                baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.PRODUCT_DETAIL,giftconInfo, false);

            }

            @Override
            public void onAdapterItemClick(View view, Object data) {

            }

            @Override
            public void onAdapterItemLongClick(View view, int position) {

            }
        });
        int space = (int) (12 * DefineUtil.DESTINY);
        int bSpace = (int) (20 * DefineUtil.DESTINY);
        binding.listSearchGiftcon.setNestedScrollingEnabled(false);
        binding.listSearchGiftcon.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        binding.listSearchGiftcon.addItemDecoration(new TwoGridSpacesItemDecoration(space,bSpace,getActivity()));
        binding.listSearchGiftcon.setAdapter(giftconProductAdapter);

        /*
        클릭 설정
         */
        binding.txtAllDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                NetworkData params = new NetworkData();
                params.func_type = "search_init";
                callRetrofit.gift(NetworkConstant.GIFT_SEARCH_INIT, params);
            }
        });




        uiRefresh();
        if(receiveData!=null && !TextUtil.isNull(receiveData.brand_code)){
            search();
        }

    }

    @Override
    public void onStart() {
        super.onStart();

    }



    @Override
    public void dataUpdate() {
        NetworkData params = new NetworkData();
        params.func_type = "search_list";
        callRetrofit.gift(NetworkConstant.GIFT_SEARCH_LIST, params);

    }

    private boolean isSearching = false;
    private void search(){
        if(isSearching)return;
        isSearching = true;
        Debug.showDebug("---------------------------------->>search");
        NetworkData params = new NetworkData();
        params.func_type = "list_kt";
        if(receiveData!=null && !TextUtil.isNull(receiveData.brand_code)){
            params.brand_code =  receiveData.brand_code;
        }else{
            params.keyword = ""+keyword;
        }
        callRetrofit.gift(NetworkConstant.GIFT_LIST, params);
    }


    @Override
    public void uiRefresh() {

        binding.llRecentSearchInfo.setVisibility(View.GONE);
        binding.llSearchResult.setVisibility(View.GONE);
        if(receiveData!=null && !TextUtil.isNull(receiveData.brand_code)){
            binding.llSearchResult.setVisibility(View.VISIBLE);
            binding.txtSearchResultTitle.setVisibility(View.GONE);
            binding.llBrandTitle.setVisibility(View.VISIBLE);
        }else{
            String keyword = binding.viewTitle.edCommon.getText().toString();
            if(TextUtil.isNull(keyword)){
                Debug.showDebug("---------------------------------->>2");
                binding.llRecentSearchInfo.setVisibility(View.VISIBLE);
                dataUpdate();
            }else{
                binding.llSearchResult.setVisibility(View.VISIBLE);

                binding.listSearchGiftcon.setVisibility(View.GONE);
                binding.txtEmpty.setVisibility(View.GONE);
                if(giftconList!=null && giftconList.size()>0){
                    binding.listSearchGiftcon.setVisibility(View.VISIBLE);
                }else{
                    binding.txtEmpty.setVisibility(View.VISIBLE);
                }
            }
        }





    }

    @Override
    public void onBack() {

    }

    @Override
    public void onNetworkStart(int networkCode) {
        if(networkCode == NetworkConstant.GIFT_LIST){
            super.onNetworkStart(networkCode);
        }
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);
       if(networkCode == NetworkConstant.GIFT_LIST){
            isSearching = false;
            giftconList = resultData.list;
            giftconProductAdapter.setArrayList(giftconList);
            giftconProductAdapter.notifyDataSetChanged();

            if(receiveData==null || TextUtil.isNull(receiveData.rcompany_id)){
                uiRefresh();
            }

        }else if(networkCode == NetworkConstant.GIFT_SEARCH_LIST){
           Debug.showDebug("---------------------------------->>1");
           keywordList = resultData.list;
           giftconSearchKeywordAdapter.setArrayList(keywordList);
           giftconSearchKeywordAdapter.notifyDataSetChanged();
       }else if(networkCode == NetworkConstant.GIFT_SEARCH_INIT){
           keywordList = null;
           giftconSearchKeywordAdapter.setAdapterArrayListNull();
           giftconSearchKeywordAdapter.notifyDataSetChanged();
       }

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);
        if(networkCode == NetworkConstant.GIFT_LIST) {
            isSearching = false;
        }

    }

    @Subscribe
    public void onEvent(final EventData event) {

    }






}




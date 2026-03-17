package com.univer.catchit.view.screen.image.fragment;

import android.graphics.RectF;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.base.BaseFragment;
import com.univer.catchit.data.EventData;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.data.NetworkJson;
import com.univer.catchit.databinding.FragmentImageBinding;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.TextUtil;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import uk.co.senab.photoview.PhotoViewAttacher;


public class FragmentImage extends BaseFragment {


    private FragmentImageBinding binding;
    View view = null;
    private BaseActivity baseActivity;
    private float imageScale;

    private NetworkData imageData;
    public void  setImageData(NetworkData imageData){
        this.imageData =imageData;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        baseActivity = (BaseActivity) getActivity();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentImageBinding.inflate(inflater, container, false);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
        view = binding.getRoot();
        if (savedInstanceState != null){
            imageScale = savedInstanceState.getFloat("scale");
            binding.imgExtend.setScale(imageScale);
        }
        init();


        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void init() {


        binding.imgExtend.setOnMatrixChangeListener(new PhotoViewAttacher.OnMatrixChangedListener() {
            @Override
            public void onMatrixChanged(RectF rect) {
                imageScale = binding.imgExtend.getScale();
                if(imageScale<=1.0f){
                    binding.imgExtend.setAllowParentInterceptOnEdge(true);
                }else{
                    binding.imgExtend.setAllowParentInterceptOnEdge(false);
                }
            }
        });


        if(imageData!=null && !TextUtil.isNull(imageData.file_url)){
            Picasso.get().load(imageData.file_url).into(binding.imgExtend);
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
        super.onNetworkStart(networkCode);
    }

    @Override
    public void onNetworkEnd(int networkCode, NetworkJson resultData) {
        super.onNetworkEnd(networkCode, resultData);

    }

    @Override
    public void onNetworkFail(int networkCode, NetworkJson resultData) {
        super.onNetworkFail(networkCode, resultData);

    }

    @Subscribe
    public void onEvent(final EventData event) {

    }
    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putFloat("scale", imageScale);
        super.onSaveInstanceState(outState);
    }

}




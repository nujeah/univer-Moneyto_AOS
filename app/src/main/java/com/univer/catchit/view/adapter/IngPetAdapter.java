package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemInquiryBinding;
import com.univer.catchit.databinding.ItemMainIngPetBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.ArrayList;
import java.util.Calendar;


public class IngPetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemMainIngPetBinding itemMainIngPetBinding;

        public ItemViewHolder(ItemMainIngPetBinding itemMainIngPetBinding) {
            super(itemMainIngPetBinding.getRoot());
            this.itemMainIngPetBinding = itemMainIngPetBinding;
            itemMainIngPetBinding.getRoot().setOnClickListener(this);
        }

        public void setClickListener(AdapterItemClickListener itemClickListener) {
            this.itemClickListener = itemClickListener;
        }

        @Override
        public void onClick(View v) {
            if (itemClickListener != null)
                itemClickListener.onAdapterItemClick(v, getLayoutPosition());
        }


    }



    public void setArrayList(ArrayList<NetworkData> adapterList) {
        if (adapterArrayList != null && adapterArrayList.size() > 0)
            adapterArrayList = null;
        adapterArrayList = adapterList;
    }

    public void setAdapterArrayListNull() {
        adapterArrayList = null;
    }

    // Provide a suitable constructor (depends on the kind of dataset)
    public IngPetAdapter(Context context) {
        this.context = context;
    }

    public void setAdapterItemClickListener(AdapterItemClickListener adapterItemClickListener) {
        this.adapterItemClickListener = adapterItemClickListener;
    }

    public void setParentAct(BaseActivity baseActivity) {
        this.baseActivity = baseActivity;
    }


    @Override
    public int getItemViewType(int position) {
//        if (isPositionFooter(position)) {
//            return TYPE_FOOTER;
//        }

        return TYPE_ITEM;
    }

    private boolean isPositionFooter(int position) {
        if (adapterArrayList == null) return false;
        return position >= adapterArrayList.size();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {


        if (viewType == TYPE_ITEM) {
            ItemViewHolder vh = new ItemViewHolder(ItemMainIngPetBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
            vh.setClickListener(adapterItemClickListener);
            return vh;
        } else {
//			View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_footer_progress2, parent, false);
//			TargetGridAdapter.FooterViewHolder vh = new TargetGridAdapter.FooterViewHolder(v);
//			return vh;
        }
        return null;


    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, final int position) {


        if (holder instanceof ItemViewHolder) {
            ItemViewHolder hol = ((ItemViewHolder) holder);
            if(adapterArrayList!=null && position < adapterArrayList.size()){
                NetworkData data = adapterArrayList.get(position);

                hol.itemMainIngPetBinding.viewPetIng.setBaseActivity(baseActivity);
                hol.itemMainIngPetBinding.viewPetIng.settingIngInfo(data);

//                Picasso.get().load(data.basic_image_path_no_bg).into(hol.itemMainIngPetBinding.imgIngPet);
//                hol.itemMainIngPetBinding.txtIngArriveRemainTime.setBackgroundColor(Color.parseColor(data.main_color));
//                hol.itemMainIngPetBinding.circularPetProgressBar.setProgressBarColor(Color.parseColor(data.main_color));
//
//                if(data.state.equals("arrive")){
//                    hol.itemMainIngPetBinding.txtIngArriveRemainTime.setText("도착");
//                    hol.itemMainIngPetBinding.circularPetProgressBar.setProgressWithAnimation(100);
//                }else{
//                    String currdate = TimeUtil.calToDateString(Calendar.getInstance(),"yyyy-MM-dd HH:mm:ss");
//                    long sec = TimeUtil.differSec(data.end_expect_time, currdate);
////                    Debug.showDebug("--------------------------------------------남은 시간 : "+sec);
//                    if(sec>60){
//                        hol.itemMainIngPetBinding.txtIngArriveRemainTime.setText(sec/60+"분");
//                    }else{
//
//                        if(sec<=0)hol.itemMainIngPetBinding.txtIngArriveRemainTime.setText("도착");
//                        else hol.itemMainIngPetBinding.txtIngArriveRemainTime.setText(sec+"초");
//                    }
//                    int totalCount = TextUtil.getStringToInt(data.path_total_position,0);
//                    int currentCount = TextUtil.getStringToInt(data.path_current_position,0);
//
//                    if(totalCount>0){
//                        float percent = (float)((float)currentCount/(float)totalCount)*100;
//                        hol.itemMainIngPetBinding.circularPetProgressBar.setProgressWithAnimation(percent);
//                    }else{
//                        hol.itemMainIngPetBinding.circularPetProgressBar.setProgress(0);
//                    }
//                }



            }

        }


    }

    @Override
    public int getItemCount() {
        int adapterCnt = 0;

        if (adapterArrayList != null && adapterArrayList.size() > 0) {
            adapterCnt = adapterArrayList.size();
        }
        return adapterCnt;
    }

    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(context, android.R.anim.fade_in);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }

    public boolean isLastPage = false;

    public void setLastPage(boolean isLastPage) {
        this.isLastPage = isLastPage;
    }

}
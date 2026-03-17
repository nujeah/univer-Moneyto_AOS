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

import com.univer.catchit.R;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemPointConditionBinding;
import com.univer.catchit.databinding.ItemPointProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class PointConditionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPointConditionBinding itemPointConditionBinding;

        public ItemViewHolder(ItemPointConditionBinding itemPointConditionBinding) {
            super(itemPointConditionBinding.getRoot());
            this.itemPointConditionBinding = itemPointConditionBinding;
            itemPointConditionBinding.getRoot().setOnClickListener(this);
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
    public PointConditionAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPointConditionBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemPointConditionBinding.llLegendPet.setVisibility(View.GONE);
                hol.itemPointConditionBinding.imgBasicPet.setVisibility(View.GONE);
                hol.itemPointConditionBinding.txtMissionState.setVisibility(View.GONE);

                hol.itemPointConditionBinding.txtPointConditionTitle.setText(data.name);
                hol.itemPointConditionBinding.txtAddAblePoint.setText("+"+data.add_point+"P");
                hol.itemPointConditionBinding.llPointCondition.setSelected(false);

                if(data.condition_type.equals("legend")){
                    hol.itemPointConditionBinding.llPointCondition.setBackgroundResource(R.drawable.bg_fdffd7_r20);
                    hol.itemPointConditionBinding.txtAddAblePoint.setTextColor(Color.parseColor("#F0AF2A"));
                    hol.itemPointConditionBinding.imgArrow.setBackgroundResource(R.drawable.ic_legend_arrow);
                    hol.itemPointConditionBinding.llLegendPet.setVisibility(View.VISIBLE);
                    hol.itemPointConditionBinding.txtPointConditionTitle.setTextColor(Color.parseColor("#F0AF2A"));
                    hol.itemPointConditionBinding.txtAddAblePoint.setTextColor(Color.parseColor("#F0AF2A"));
                }else{
                    hol.itemPointConditionBinding.llPointCondition.setBackgroundResource(R.drawable.bg_point_condition);
                    hol.itemPointConditionBinding.txtAddAblePoint.setTextColor(Color.parseColor("#333D4B"));
                    hol.itemPointConditionBinding.imgArrow.setBackgroundResource(R.drawable.ic_basuc_arrow);
                    hol.itemPointConditionBinding.imgBasicPet.setVisibility(View.VISIBLE);
                    hol.itemPointConditionBinding.txtPointConditionTitle.setTextColor(Color.parseColor("#333D4B"));
                    hol.itemPointConditionBinding.txtAddAblePoint.setTextColor(Color.parseColor("#333D4B"));
                    if(!TextUtil.isNull(data.success_yn) && data.success_yn.equals("y")){
                        hol.itemPointConditionBinding.txtMissionState.setVisibility(View.VISIBLE);
                        hol.itemPointConditionBinding.txtMissionState.setText("성공");
                        hol.itemPointConditionBinding.txtMissionState.setBackgroundResource(R.drawable.bg_2accc8_r15);
                    }else  if(!TextUtil.isNull(data.ing_yn) && data.ing_yn.equals("y")){
                        hol.itemPointConditionBinding.llPointCondition.setSelected(true);
                        hol.itemPointConditionBinding.txtMissionState.setVisibility(View.VISIBLE);
                        hol.itemPointConditionBinding.txtMissionState.setText("도전 중");
                        hol.itemPointConditionBinding.txtMissionState.setBackgroundResource(R.drawable.bg_ff9270_r15);
                    }

                }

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

    public boolean getLastPage(){
        return isLastPage;
    }
}
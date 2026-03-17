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
import com.univer.catchit.databinding.ItemSmallPet2Binding;
import com.univer.catchit.databinding.ItemSmallPetBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class MainSmall2PetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;
    private int bgRes;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemSmallPet2Binding itemSmallPetBinding;

        public ItemViewHolder(ItemSmallPet2Binding itemSmallPetBinding) {
            super(itemSmallPetBinding.getRoot());
            this.itemSmallPetBinding = itemSmallPetBinding;
            itemSmallPetBinding.getRoot().setOnClickListener(this);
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
    public MainSmall2PetAdapter(Context context) {
        this.context = context;
    }

    public void setAdapterItemClickListener(AdapterItemClickListener adapterItemClickListener) {
        this.adapterItemClickListener = adapterItemClickListener;
    }

    public void setParentAct(BaseActivity baseActivity) {
        this.baseActivity = baseActivity;
    }
    public void setBg(int bgRes){
        this.bgRes = bgRes;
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
            ItemViewHolder vh = new ItemViewHolder(ItemSmallPet2Binding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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
                NetworkData myPetInfo = data.my_pet_info;


                String petImageUrl = data.basic_image_path_no_bg;
                if(myPetInfo!=null){
                    petImageUrl  = myPetInfo.basic_image_path_no_bg;
                }

                if(!TextUtil.isNull(data.basic_image_path_no_bg)){
                    Picasso.get().load(petImageUrl).into(hol.itemSmallPetBinding.imgPet);
                }
                hol.itemSmallPetBinding.llLock.setVisibility(View.GONE);

                if(myPetInfo==null){
                    hol.itemSmallPetBinding.llLock.setVisibility(View.VISIBLE);
                }
                hol.itemSmallPetBinding.llContent.setBackgroundResource(bgRes);
                hol.itemSmallPetBinding.llContent.setSelected(false);
                if(data.isSelect)hol.itemSmallPetBinding.llContent.setSelected(true);

                hol.itemSmallPetBinding.imgFire.setVisibility(View.GONE);
                if(myPetInfo!=null && !TextUtil.isNull(myPetInfo.upgrade_yn) && myPetInfo.upgrade_yn.equals("y")){
                    hol.itemSmallPetBinding.imgFire.setVisibility(View.VISIBLE);
                }

            }



        }


    }

    @Override
    public int getItemCount() {
        int adapterCnt = 0;
        if(adapterArrayList!=null) adapterCnt = adapterArrayList.size();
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
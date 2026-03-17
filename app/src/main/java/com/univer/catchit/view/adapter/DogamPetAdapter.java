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
import com.univer.catchit.databinding.ItemDogamPetBinding;
import com.univer.catchit.databinding.ItemSmallPetBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class DogamPetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;
    private String bgColor;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemDogamPetBinding itemDogamPetBinding;

        public ItemViewHolder(ItemDogamPetBinding itemDogamPetBinding) {
            super(itemDogamPetBinding.getRoot());
            this.itemDogamPetBinding = itemDogamPetBinding;
            itemDogamPetBinding.getRoot().setOnClickListener(this);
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



    public void setBgColor(String color){
        this.bgColor = color;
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
    public DogamPetAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemDogamPetBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                hol.itemDogamPetBinding.llPetBg.setBackgroundColor(Color.parseColor("#F3F4F6"));
                hol.itemDogamPetBinding.txtPetTitle.setTextColor(Color.parseColor("#999999"));

                hol.itemDogamPetBinding.imgPet.setImageBitmap(null);

                if(data.have_yn.equals("y")){
                    hol.itemDogamPetBinding.txtPetTitle.setTextColor(Color.parseColor("#333D4B"));
                    Picasso.get().load(data.dogam_image_path_basic).into(hol.itemDogamPetBinding.imgPet);
                }else{
                    Picasso.get().load(data.dogam_image_path_enable).into(hol.itemDogamPetBinding.imgPet);
                }
                hol.itemDogamPetBinding.txtPetTitle.setText(data.name);

                if(data.grade.equals("전설") && data.have_yn.equals("y")){
                    if(data.name.equals("피니"))hol.itemDogamPetBinding.llPetBg.setBackgroundColor(Color.parseColor("#FFD8CC"));
                    if(data.name.equals("수호"))hol.itemDogamPetBinding.llPetBg.setBackgroundColor(Color.parseColor("#D9F1FF"));
                    if(data.name.equals("루아"))hol.itemDogamPetBinding.llPetBg.setBackgroundColor(Color.parseColor("#E8E3FF"));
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
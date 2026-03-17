package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
import com.univer.catchit.databinding.ItemMainPetBinding;
import com.univer.catchit.databinding.ItemOnboardingPetBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.ViewUtil;

import java.util.ArrayList;


public class MainPetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemMainPetBinding itemMainPetBinding;

        public ItemViewHolder(ItemMainPetBinding itemMainPetBinding) {
            super(itemMainPetBinding.getRoot());
            this.itemMainPetBinding = itemMainPetBinding;
            itemMainPetBinding.getRoot().setOnClickListener(this);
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
    public MainPetAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemMainPetBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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
            int realPos = position % adapterArrayList.size();
            if(adapterArrayList!=null && realPos < adapterArrayList.size()){
                NetworkData data = adapterArrayList.get(realPos);

                if(!TextUtil.isNull(data.basic_image_path_no_bg)){
                    Picasso.get().load(data.basic_image_path_no_bg).into(hol.itemMainPetBinding.imgPet);
                }

                ViewUtil.setRadiusBg(hol.itemMainPetBinding.viewPetBg, data.theme_color, 0);

                hol.itemMainPetBinding.llLock.setVisibility(View.GONE);
                hol.itemMainPetBinding.txtHavePetSkin.setVisibility(View.GONE);
                NetworkData myPetInfo = data.my_pet_info;
                if(myPetInfo==null){
                    hol.itemMainPetBinding.llLock.setVisibility(View.VISIBLE);
                    if(!TextUtil.isNull(data.have_skin_names)){
                        hol.itemMainPetBinding.txtHavePetSkin.setVisibility(View.VISIBLE);


                        GradientDrawable drawable = new GradientDrawable();
                        drawable.setShape(GradientDrawable.RECTANGLE); // 사각형 모양 설정
                        drawable.setColor(Color.parseColor(data.theme_color)); // 배경색 설정 (0xFF + 색상 코드)
                        drawable.setCornerRadius(DefineUtil.DESTINY * 3f); // 모서리를 둥글게 설정 (반지름)

                        hol.itemMainPetBinding.txtHavePetSkin.setBackground(drawable);
                    }
                }

            }


        }


    }

    @Override
    public int getItemCount() {
        int adapterCnt = (adapterArrayList!=null) ? Integer.MAX_VALUE : 0;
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
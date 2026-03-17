package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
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
import com.univer.catchit.databinding.ItemPetProduct2Binding;
import com.univer.catchit.databinding.ItemPetProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class PetSkinProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPetProduct2Binding itemPetProduct2Binding;

        public ItemViewHolder(ItemPetProduct2Binding itemPetProduct2Binding) {
            super(itemPetProduct2Binding.getRoot());
            this.itemPetProduct2Binding = itemPetProduct2Binding;
            itemPetProduct2Binding.getRoot().setOnClickListener(this);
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
    public PetSkinProductAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPetProduct2Binding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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
            hol.itemPetProduct2Binding.llContent.setVisibility(View.INVISIBLE);
            if(adapterArrayList!=null && position < adapterArrayList.size()){
                hol.itemPetProduct2Binding.llContent.setVisibility(View.VISIBLE);
                NetworkData data = adapterArrayList.get(position);

                hol.itemPetProduct2Binding.llContent.setSelected(false);
                hol.itemPetProduct2Binding.imgPet.setImageBitmap(null);
                hol.itemPetProduct2Binding.txtPetName.setText(null);
                hol.itemPetProduct2Binding.viewBg.setVisibility(View.GONE);

                hol.itemPetProduct2Binding.txtPetName.setText(data.pet_image_name);
                if(!TextUtil.isNull(data.basic_image_path_no_bg)){
                    Picasso.get().load(data.basic_image_path_no_bg).into(hol.itemPetProduct2Binding.imgPet);
                }
                if(!TextUtil.isNull(data.new_payment_able_yn) && data.new_payment_able_yn.equals("y")){
                    hol.itemPetProduct2Binding.viewBg.setVisibility(View.VISIBLE);
                }
                if(data.isSelect)  hol.itemPetProduct2Binding.llContent.setSelected(true);

            }


        }


    }

    @Override
    public int getItemCount() {
        int adapterCnt = 0;

        if (adapterArrayList != null && adapterArrayList.size() > 0) {
            adapterCnt = adapterArrayList.size();
            int size = adapterCnt /3;
            adapterCnt = 3 * (size+1);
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
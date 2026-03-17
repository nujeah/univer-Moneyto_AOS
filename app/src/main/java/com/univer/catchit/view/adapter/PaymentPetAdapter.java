package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemOnboardingPetBinding;
import com.univer.catchit.databinding.ItemPetPaymentBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class PaymentPetAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPetPaymentBinding itemPetPaymentBinding;

        public ItemViewHolder(ItemPetPaymentBinding itemPetPaymentBinding) {
            super(itemPetPaymentBinding.getRoot());
            this.itemPetPaymentBinding = itemPetPaymentBinding;
            itemPetPaymentBinding.getRoot().setOnClickListener(this);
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
    public PaymentPetAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPetPaymentBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemPetPaymentBinding.txtPetName.setText(null);
                hol.itemPetPaymentBinding.txtPetName.setSelected(false);
                hol.itemPetPaymentBinding.txtPetName.setTypeface(DefineUtil.regularFont);
                hol.itemPetPaymentBinding.imgPet.setImageBitmap(null);
                hol.itemPetPaymentBinding.viewLine.setVisibility(View.GONE);
                hol.itemPetPaymentBinding.imgNew.setVisibility(View.GONE);


//                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) hol.itemPetPaymentBinding.llContent.getLayoutParams();
//                params.width = (int) (DefineUtil.PHONE_W - (56 * DefineUtil.DESTINY)-(20 * (adapterArrayList.size()-1) * DefineUtil.DESTINY)) / adapterArrayList.size();
//                if(position>0)params.leftMargin = (int) (DefineUtil.DESTINY * 20);
//                hol.itemPetPaymentBinding.llContent.setLayoutParams(params);

                hol.itemPetPaymentBinding.txtPetName.setText(data.name);
                if(!TextUtil.isNull(data.basic_image_path_no_bg)){
                    Picasso.get().load(data.basic_image_path_no_bg).into(hol.itemPetPaymentBinding.imgPet);
                }
                if(data.isSelect){
                    hol.itemPetPaymentBinding.txtPetName.setSelected(true);
                    hol.itemPetPaymentBinding.viewLine.setVisibility(View.VISIBLE);
                    hol.itemPetPaymentBinding.txtPetName.setTypeface(DefineUtil.boldFont);
                }
                if(!TextUtil.isNull(data.new_yn) && data.new_yn.equals("y")){
                    hol.itemPetPaymentBinding.imgNew.setVisibility(View.VISIBLE);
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

}
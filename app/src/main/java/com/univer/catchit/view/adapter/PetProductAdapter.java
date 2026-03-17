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
import com.univer.catchit.databinding.ItemPetPaymentBinding;
import com.univer.catchit.databinding.ItemPetProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class PetProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPetProductBinding itemPetPaymentBinding;

        public ItemViewHolder(ItemPetProductBinding itemPetPaymentBinding) {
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
    public PetProductAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPetProductBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemPetPaymentBinding.imgPet.setImageBitmap(null);
                hol.itemPetPaymentBinding.txtPetName.setText(null);
                hol.itemPetPaymentBinding.txtPetImageName.setText(null);
                hol.itemPetPaymentBinding.txtPoint.setText(null);
                hol.itemPetPaymentBinding.llAlreadyPayment.setVisibility(View.GONE);
                hol.itemPetPaymentBinding.llNoPayment.setVisibility(View.GONE);
                hol.itemPetPaymentBinding.txtEtcComment.setVisibility(View.GONE);
                hol.itemPetPaymentBinding.llPrice.setVisibility(View.GONE);

                hol.itemPetPaymentBinding.txtPetName.setText(data.name);
                hol.itemPetPaymentBinding.txtPetImageName.setText(data.pet_image_name);
                if(!TextUtil.isNull(data.basic_image_path)){
                    Picasso.get().load(data.basic_image_path).into(hol.itemPetPaymentBinding.imgPet);
                }
                hol.itemPetPaymentBinding.txtPoint.setText(TextUtil.makeStringWithComma(data.point, false)+"P");

                if(!TextUtil.isNull(data.have_yn) && data.have_yn.equals("y")){
                    hol.itemPetPaymentBinding.llAlreadyPayment.setVisibility(View.VISIBLE);
                }
                else if(!TextUtil.isNull(data.sales_yn) && data.sales_yn.equals("n")){
                    hol.itemPetPaymentBinding.txtEtcComment.setVisibility(View.VISIBLE);
                    if(!TextUtil.isNull(data.invite_select_yn) && data.invite_select_yn.equals("y")){
                        hol.itemPetPaymentBinding.txtEtcComment.setText("친구 초대로만 획득 가능");
                    }else{
                        hol.itemPetPaymentBinding.txtEtcComment.setText("언제 찾아올지 몰라요");
                    }
                }
                else if(!TextUtil.isNull(data.skin_user_get_yn) && data.skin_user_get_yn.equals("n")){
                    hol.itemPetPaymentBinding.txtEtcComment.setVisibility(View.VISIBLE);
                    hol.itemPetPaymentBinding.txtEtcComment.setText("이벤트로만 획득 가능");
                }
                else{
                    hol.itemPetPaymentBinding.llNoPayment.setVisibility(View.VISIBLE);
                    if(!TextUtil.isNull(data.price)){
                        Debug.showDebug("------------------------>> 가격정보 있음");
                        hol.itemPetPaymentBinding.llPrice.setVisibility(View.VISIBLE);
                        hol.itemPetPaymentBinding.txtPrice.setText(TextUtil.makeStringWithComma(data.price, false)+"원");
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

}
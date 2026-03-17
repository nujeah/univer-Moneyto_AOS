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
import com.univer.catchit.databinding.ItemPaymentBreakdownBinding;
import com.univer.catchit.databinding.ItemPointBreakdownBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.image.CircleTransform;

import java.util.ArrayList;


public class PaymentBreakdownAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPaymentBreakdownBinding itemPaymentBreakdownBinding;

        public ItemViewHolder(ItemPaymentBreakdownBinding itemPaymentBreakdownBinding) {
            super(itemPaymentBreakdownBinding.getRoot());
            this.itemPaymentBreakdownBinding = itemPaymentBreakdownBinding;
            itemPaymentBreakdownBinding.getRoot().setOnClickListener(this);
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
    public PaymentBreakdownAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPaymentBreakdownBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                hol.itemPaymentBreakdownBinding.txtPointUseTitle.setText(null);
                hol.itemPaymentBreakdownBinding.txtPointUseSubTitle.setText(null);
                hol.itemPaymentBreakdownBinding.txtPointUseAmount.setText(null);
                hol.itemPaymentBreakdownBinding.imgPoint.setImageBitmap(null);
                hol.itemPaymentBreakdownBinding.viewLastLine.setVisibility(View.GONE);

                hol.itemPaymentBreakdownBinding.txtPointUseTitle.setText(data.sub_title);
                hol.itemPaymentBreakdownBinding.txtPointUseSubTitle.setText(data.title);
                if(TextUtil.getStringToInt(data.amout,-1)>0){
                    if(!TextUtil.isNull(data.point_type) && data.point_type.equals("admin_deduct")){
                        hol.itemPaymentBreakdownBinding.txtPointUseAmount.setText("-"+TextUtil.makeStringWithComma(data.amout,false)+"P");
                        hol.itemPaymentBreakdownBinding.txtPointUseAmount.setTextColor(Color.parseColor("#ff0000"));
                    }else{
                        hol.itemPaymentBreakdownBinding.txtPointUseAmount.setText(TextUtil.makeStringWithComma(data.amout,false)+"P");
                        hol.itemPaymentBreakdownBinding.txtPointUseAmount.setTextColor(Color.parseColor("#2cafac"));
                    }

                }else{
                    hol.itemPaymentBreakdownBinding.txtPointUseAmount.setText(data.amout);
                    hol.itemPaymentBreakdownBinding.txtPointUseAmount.setTextColor(Color.parseColor("#999999"));
                }



                if(!TextUtil.isNull(data.image_url)){
                    Picasso.get().load(data.image_url).transform(new CircleTransform()).into(hol.itemPaymentBreakdownBinding.imgPoint);
                }
                if(position < adapterArrayList.size()-1)hol.itemPaymentBreakdownBinding.viewLastLine.setVisibility(View.VISIBLE);
            }

        }


    }

    @Override
    public int getItemCount() {
        int adapterCnt = 4;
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
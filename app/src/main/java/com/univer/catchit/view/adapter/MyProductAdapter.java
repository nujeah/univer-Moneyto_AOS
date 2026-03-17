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
import com.univer.catchit.databinding.ItemInquiryBinding;
import com.univer.catchit.databinding.ItemMyProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.ArrayList;


public class MyProductAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemMyProductBinding itemMyProductBinding;

        public ItemViewHolder(ItemMyProductBinding itemMyProductBinding) {
            super(itemMyProductBinding.getRoot());
            this.itemMyProductBinding = itemMyProductBinding;
            itemMyProductBinding.getRoot().setOnClickListener(this);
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
    public MyProductAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemMyProductBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                hol.itemMyProductBinding.txtBrandName.setText(null);
                hol.itemMyProductBinding.txtProductName.setText(null);
                hol.itemMyProductBinding.txtStatusComment.setText(null);
                hol.itemMyProductBinding.txtProductExpireDate.setText(null);
                hol.itemMyProductBinding.txtStatusComment.setSelected(false);
                hol.itemMyProductBinding.llContent.setAlpha(1f);

                if(data.supplier.equals("honey")){
                    hol.itemMyProductBinding.txtBrandName.setText(data.rcompany_name);
                    if(!TextUtil.isNull(data.goods_info_url)){
                        Picasso.get().load(data.goods_info_url).into(hol.itemMyProductBinding.imgGiftcon);
                    }
                    String exchangeEnddate = TimeUtil.timeConvert(data.exchange_enddate,"yyyyMMdd", "yyyy.MM.dd까지");
                    hol.itemMyProductBinding.txtProductExpireDate.setText(exchangeEnddate);
                }else{
                    hol.itemMyProductBinding.txtBrandName.setText(data.brand_name);
                    if(!TextUtil.isNull(data.goods_img_s)){
                        Picasso.get().load(data.goods_img_s).into(hol.itemMyProductBinding.imgGiftcon);
                    }
                    String exchangeEnddate = TimeUtil.timeConvert(data.exchange_enddate,"yyyyMMddHHmmss", "yyyy.MM.dd까지");
                    hol.itemMyProductBinding.txtProductExpireDate.setText(exchangeEnddate);
                }

                hol.itemMyProductBinding.txtProductName.setText(data.goods_name);
                hol.itemMyProductBinding.txtStatusComment.setText(data.exchange_status_comment);
                if(data.exchange_status.equals("0")){
                    hol.itemMyProductBinding.txtStatusComment.setSelected(true);
                }else{
                    hol.itemMyProductBinding.llContent.setAlpha(0.4f);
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
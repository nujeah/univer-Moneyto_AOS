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
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;


import java.util.ArrayList;


public class InquiryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemInquiryBinding itemInquiryBinding;

        public ItemViewHolder(ItemInquiryBinding itemInquiryBinding) {
            super(itemInquiryBinding.getRoot());
            this.itemInquiryBinding = itemInquiryBinding;
            itemInquiryBinding.getRoot().setOnClickListener(this);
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
    public InquiryAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemInquiryBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemInquiryBinding.txtInquiryTitle.setText(null);
                hol.itemInquiryBinding.txtInquiryRegDate.setText(null);
                hol.itemInquiryBinding.txtInquiryDetail.setText(null);
                hol.itemInquiryBinding.imgDropDown.setSelected(false);

                hol.itemInquiryBinding.llDetail.setVisibility(View.GONE);
                hol.itemInquiryBinding.llAttachFile.setVisibility(View.GONE);
                hol.itemInquiryBinding.llAnswer.setVisibility(View.GONE);


                hol.itemInquiryBinding.imgFile1.setImageBitmap(null);
                hol.itemInquiryBinding.imgFile2.setImageBitmap(null);
                hol.itemInquiryBinding.imgFile3.setImageBitmap(null);
                hol.itemInquiryBinding.llFile1.setVisibility(View.INVISIBLE);
                hol.itemInquiryBinding.llFile2.setVisibility(View.INVISIBLE);
                hol.itemInquiryBinding.llFile3.setVisibility(View.INVISIBLE);
                hol.itemInquiryBinding.llFile1.setOnClickListener(null);
                hol.itemInquiryBinding.llFile2.setOnClickListener(null);
                hol.itemInquiryBinding.llFile3.setOnClickListener(null);


                hol.itemInquiryBinding.txtInquiryTitle.setText(data.title);
                hol.itemInquiryBinding.txtInquiryDetail.setText(data.comment);
                String regDate = TimeUtil.timeConvert(data.reg_date,"yyyy-MM-dd HH:mm:ss", DefineUtil.TIME_FORMAT2);
                if(data.isOpen){
                    hol.itemInquiryBinding.llDetail.setVisibility(View.VISIBLE);
                    hol.itemInquiryBinding.imgDropDown.setSelected(true);
                }else{

                }

                if(data.file_list!=null && data.file_list.size()>0){
                    int size = DefineUtil.PHONE_W / 3;
                    hol.itemInquiryBinding.llAttachFile.setVisibility(View.VISIBLE);
                    if(data.file_list.size()>0){
                        hol.itemInquiryBinding.llFile1.setVisibility(View.VISIBLE);
                        hol.itemInquiryBinding.llFile1.setOnClickListener(new OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                data.selectPos = 0;
                                baseActivity.goImage(data);
                            }
                        });
                        Picasso.get().load(data.file_list.get(0).file_url).resize(size,0).into(hol.itemInquiryBinding.imgFile1);
                    }
                    if(data.file_list.size()>1){
                        hol.itemInquiryBinding.llFile2.setVisibility(View.VISIBLE);
                        hol.itemInquiryBinding.llFile2.setOnClickListener(new OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                data.selectPos = 1;
                                baseActivity.goImage(data);
                            }
                        });
                        Picasso.get().load(data.file_list.get(1).file_url).resize(size,0).into(hol.itemInquiryBinding.imgFile2);
                    }
                    if(data.file_list.size()>2){
                        hol.itemInquiryBinding.llFile3.setVisibility(View.VISIBLE);
                        hol.itemInquiryBinding.llFile3.setOnClickListener(new OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                data.selectPos = 2;
                                baseActivity.goImage(data);
                            }
                        });
                        Picasso.get().load(data.file_list.get(2).file_url).resize(size,0).into(hol.itemInquiryBinding.imgFile3);
                    }
                }
                if(!TextUtil.isNull(data.answer_yn) && data.answer_yn.equals("y")){
                    regDate = "답변완료"+" | "+regDate;
                    hol.itemInquiryBinding.txtInquiryRegDate.setText(regDate);
                    if(!TextUtil.isNull(data.answer)){
                        hol.itemInquiryBinding.llAnswer.setVisibility(View.VISIBLE);
                        hol.itemInquiryBinding.txtAnswer.setText(data.answer);
                    }
                }else{
                    regDate = "처리중 | "+regDate;
                    hol.itemInquiryBinding.txtInquiryRegDate.setText(regDate);
                    TextUtil.setTextViewColorPartial(hol.itemInquiryBinding.txtInquiryRegDate, hol.itemInquiryBinding.txtInquiryRegDate.getText().toString(),"처리중 |","#2accc8", null, false);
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
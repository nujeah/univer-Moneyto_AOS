package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.recyclerview.widget.RecyclerView;

import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemPointBreakdownBinding;
import com.univer.catchit.databinding.ItemWithdrawalReasonBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;

import java.util.ArrayList;


public class WithdrawalReasonAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        public ItemWithdrawalReasonBinding itemWithdrawalReasonBinding;

        public ItemViewHolder(ItemWithdrawalReasonBinding itemWithdrawalReasonBinding) {
            super(itemWithdrawalReasonBinding.getRoot());
            this.itemWithdrawalReasonBinding = itemWithdrawalReasonBinding;
            itemWithdrawalReasonBinding.getRoot().setOnClickListener(this);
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
    public WithdrawalReasonAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemWithdrawalReasonBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemWithdrawalReasonBinding.llWithdrawalReason.setSelected(false);
                hol.itemWithdrawalReasonBinding.txtWithdrawalReason.setText(data.title);
                hol.itemWithdrawalReasonBinding.llReasonSubInfo.setVisibility(View.GONE);
                hol.itemWithdrawalReasonBinding.llReasonSubInfo2.setVisibility(View.GONE);
                hol.itemWithdrawalReasonBinding.llReasonSubInfo3.setVisibility(View.GONE);
                hol.itemWithdrawalReasonBinding.viewReasonSubInfo3.setViewId("");
                hol.itemWithdrawalReasonBinding.viewReasonSubInfo3.setString("");

                if(data.isSelect){
                    hol.itemWithdrawalReasonBinding.llWithdrawalReason.setSelected(true);
                    if(data.title.equals("사고 싶은 기프티콘이 없어요")){
                        hol.itemWithdrawalReasonBinding.llReasonSubInfo.setVisibility(View.VISIBLE);
                        TextUtil.textviewUnderLine(hol.itemWithdrawalReasonBinding.txtWithdrawalPointGo,hol.itemWithdrawalReasonBinding.txtWithdrawalPointGo.getText().toString());
                        TextUtil.textviewUnderLine(hol.itemWithdrawalReasonBinding.txtWithdrawalInquiryGo,hol.itemWithdrawalReasonBinding.txtWithdrawalInquiryGo.getText().toString());
                    }
                    if(data.title.equals("다른 펫을 얻고 싶어요")){
                        hol.itemWithdrawalReasonBinding.llReasonSubInfo2.setVisibility(View.VISIBLE);
                        TextUtil.textviewUnderLine(hol.itemWithdrawalReasonBinding.txtWithdrawalInviteGo,hol.itemWithdrawalReasonBinding.txtWithdrawalInviteGo.getText().toString());
                    }
                    if(data.title.equals("잘 이용하지 않아요/쓰지 않는 앱이에요")){
                        hol.itemWithdrawalReasonBinding.llReasonSubInfo3.setVisibility(View.VISIBLE);
                        hol.itemWithdrawalReasonBinding.viewReasonSubInfo3.setViewId("viewReasonSubInfo3");
                        hol.itemWithdrawalReasonBinding.viewReasonSubInfo3.setString(data.withdrawal_reason2);
                    }
                }

                hol.itemWithdrawalReasonBinding.txtWithdrawalPointGo.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(adapterItemClickListener!=null) adapterItemClickListener.onAdapterItemClick(view,position);
                    }
                });
                hol.itemWithdrawalReasonBinding.txtWithdrawalInquiryGo.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(adapterItemClickListener!=null) adapterItemClickListener.onAdapterItemClick(view,position);
                    }
                });
                hol.itemWithdrawalReasonBinding.txtWithdrawalInviteGo.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(adapterItemClickListener!=null) adapterItemClickListener.onAdapterItemClick(view,position);
                    }
                });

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
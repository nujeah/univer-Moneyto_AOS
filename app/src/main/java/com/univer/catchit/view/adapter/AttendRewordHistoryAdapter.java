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
import com.univer.catchit.databinding.ItemAttendRewordHistoryBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.ArrayList;


public class AttendRewordHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemAttendRewordHistoryBinding itemAttendRewordHistoryBinding;

        public ItemViewHolder(ItemAttendRewordHistoryBinding itemAttendRewordHistoryBinding) {
            super(itemAttendRewordHistoryBinding.getRoot());
            this.itemAttendRewordHistoryBinding = itemAttendRewordHistoryBinding;
            itemAttendRewordHistoryBinding.getRoot().setOnClickListener(this);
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
    public AttendRewordHistoryAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemAttendRewordHistoryBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                hol.itemAttendRewordHistoryBinding.txtRewordTitle.setText(null);
                hol.itemAttendRewordHistoryBinding.txtRewordDateTitle.setText(null);
                hol.itemAttendRewordHistoryBinding.txtRewordReceiveFun.setText(null);
                hol.itemAttendRewordHistoryBinding.txtRewordReceiveFun.setEnabled(true);

                hol.itemAttendRewordHistoryBinding.llContent.setAlpha(1f);

                String title= data.day+"일 연속 방문 보상";
                String subTitle= TimeUtil.timeConvert(data.reg_date,"yyyy-MM-dd HH:mm:ss", "yy년 MM월 dd일에 달성했어요");

                hol.itemAttendRewordHistoryBinding.txtRewordTitle.setText(title);
                hol.itemAttendRewordHistoryBinding.txtRewordDateTitle.setText(subTitle);

                if(TextUtil.isNull(data.reword_type)){
                    hol.itemAttendRewordHistoryBinding.txtRewordReceiveFun.setText("받기");
                }else{
                    hol.itemAttendRewordHistoryBinding.txtRewordReceiveFun.setText("획득완료");
                    hol.itemAttendRewordHistoryBinding.txtRewordReceiveFun.setEnabled(false);
                    hol.itemAttendRewordHistoryBinding.llContent.setAlpha(0.4f);
                }

                hol.itemAttendRewordHistoryBinding.imgAttendReword1020.setVisibility(View.GONE);
                hol.itemAttendRewordHistoryBinding.imgAttendReword30Point.setVisibility(View.GONE);
                hol.itemAttendRewordHistoryBinding.imgAttendReword30Tino.setVisibility(View.GONE);
                if(data.day.equals("10") || data.day.equals("20")){
                    hol.itemAttendRewordHistoryBinding.imgAttendReword1020.setVisibility(View.VISIBLE);
                }else{
                    if(data.mission_cycle.equals("1"))  hol.itemAttendRewordHistoryBinding.imgAttendReword30Tino.setVisibility(View.VISIBLE);
                    else hol.itemAttendRewordHistoryBinding.imgAttendReword30Point.setVisibility(View.VISIBLE);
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
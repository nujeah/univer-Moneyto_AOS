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
import com.univer.catchit.databinding.ItemShopTimeBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;

import java.util.ArrayList;
import java.util.Calendar;


public class ShopSalesInfoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemShopTimeBinding itemShopTimeBinding;

        public ItemViewHolder(ItemShopTimeBinding itemShopTimeBinding) {
            super(itemShopTimeBinding.getRoot());
            this.itemShopTimeBinding = itemShopTimeBinding;
            itemShopTimeBinding.getRoot().setOnClickListener(this);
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
    public ShopSalesInfoAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemShopTimeBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                //현재 요일
                Calendar calendar = Calendar.getInstance();
                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

                hol.itemShopTimeBinding.txtYoil.setText(null);
                hol.itemShopTimeBinding.txtDateInfo.setText(null);
                hol.itemShopTimeBinding.txtYoil.setTypeface(DefineUtil.regularFont);
                hol.itemShopTimeBinding.txtDateInfo.setTypeface(DefineUtil.regularFont);

                String yoil = data.day_of_week.replace("요일","");
                hol.itemShopTimeBinding.txtYoil.setText(yoil);

                StringBuilder buffer = new StringBuilder();
                if(!TextUtil.isNull(data.sales_yn) && data.sales_yn.equals("n")){
                    buffer.append("정기휴무");
                }else{
                    if(!TextUtil.isNull(data.open_time) && !TextUtil.isNull(data.close_time)){
                        buffer.append(data.open_time).append("~").append(data.close_time);
                    }
                    if(!TextUtil.isNull(data.break_start_time) && !TextUtil.isNull(data.break_end_time)){
                        buffer.append("\n").append(data.break_start_time).append("~").append(data.break_end_time).append(" 브레이크타임");
                    }
                }
                hol.itemShopTimeBinding.txtDateInfo.setText(buffer.toString());

                hol.itemShopTimeBinding.llSalesInfo.setSelected(false);
                if(yoil.equals(TimeUtil.getDayOfWeekString(dayOfWeek))){
                    hol.itemShopTimeBinding.llSalesInfo.setSelected(true);
                    hol.itemShopTimeBinding.txtYoil.setTypeface(DefineUtil.semiboldFont);
                    hol.itemShopTimeBinding.txtDateInfo.setTypeface(DefineUtil.semiboldFont);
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
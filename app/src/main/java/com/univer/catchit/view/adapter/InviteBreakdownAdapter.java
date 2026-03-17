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
import com.univer.catchit.databinding.ItemInviteBreakdownBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.utils.TimeUtil;
import java.util.ArrayList;


public class InviteBreakdownAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemInviteBreakdownBinding itemInviteBreakdownBinding;

        public ItemViewHolder(ItemInviteBreakdownBinding itemInviteBreakdownBinding) {
            super(itemInviteBreakdownBinding.getRoot());
            this.itemInviteBreakdownBinding = itemInviteBreakdownBinding;
            itemInviteBreakdownBinding.getRoot().setOnClickListener(this);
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
    public InviteBreakdownAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemInviteBreakdownBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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

                hol.itemInviteBreakdownBinding.txtInviteNumber.setText(null);
                hol.itemInviteBreakdownBinding.txtInviteRegdate.setText(null);
                hol.itemInviteBreakdownBinding.txtRewordState.setText(null);
                hol.itemInviteBreakdownBinding.llNoRewordState.setVisibility(View.GONE);
                hol.itemInviteBreakdownBinding.imgPet.setVisibility(View.GONE);
                hol.itemInviteBreakdownBinding.imgPet.setImageBitmap(null);


                hol.itemInviteBreakdownBinding.txtRewordState.setEnabled(true);
                if(TextUtil.isNull(data.reword_type)){// 리워드를 지급 받지 않은 상태
                    hol.itemInviteBreakdownBinding.txtRewordState.setText("받기");
                    hol.itemInviteBreakdownBinding.llNoRewordState.setVisibility(View.VISIBLE);
                }else{
                    hol.itemInviteBreakdownBinding.txtRewordState.setEnabled(false);
                    hol.itemInviteBreakdownBinding.txtRewordState.setText("획득완료");
                    hol.itemInviteBreakdownBinding.imgPet.setVisibility(View.VISIBLE);
                    Picasso.get().load(data.reword_image_url).into(hol.itemInviteBreakdownBinding.imgPet);
                }

                String title = data.number+"번째 친구";
                String date = TimeUtil.timeConvert(data.reg_date,"yyyy-MM-dd HH:mm:ss", "yy년 MM월 dd일에 초대");

                hol.itemInviteBreakdownBinding.txtInviteNumber.setText(title);
                hol.itemInviteBreakdownBinding.txtInviteRegdate.setText(date);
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
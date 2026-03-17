package com.univer.catchit.view.adapter;//package com.skmaterialsairplus.shehandbook.view.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;
import com.univer.catchit.base.BaseActivity;
import com.univer.catchit.data.NetworkData;
import com.univer.catchit.databinding.ItemPetDogamBinding;
import com.univer.catchit.databinding.ItemPetProductBinding;
import com.univer.catchit.listener.AdapterItemClickListener;
import com.univer.catchit.utils.Debug;
import com.univer.catchit.utils.DefineUtil;
import com.univer.catchit.utils.TextUtil;
import com.univer.catchit.view.adapter.decoration.ThreeGridSpacesItemDecoration;

import java.util.ArrayList;


public class PetDogamAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {


    public static final int TYPE_ITEM = 1;
    public static final int TYPE_FOOTER = 2;

    private ArrayList<NetworkData> adapterArrayList;
    private Context context;
    private int lastPosition = -1;
    private AdapterItemClickListener adapterItemClickListener;
    private BaseActivity baseActivity;


    public static class ItemViewHolder extends RecyclerView.ViewHolder implements OnClickListener {
        private AdapterItemClickListener itemClickListener;
        private ItemPetDogamBinding itemPetDogamBinding;

        public ItemViewHolder(ItemPetDogamBinding itemPetDogamBinding) {
            super(itemPetDogamBinding.getRoot());
            this.itemPetDogamBinding = itemPetDogamBinding;
            itemPetDogamBinding.getRoot().setOnClickListener(this);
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
    public PetDogamAdapter(Context context) {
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
            ItemViewHolder vh = new ItemViewHolder(ItemPetDogamBinding.inflate(LayoutInflater.from(parent.getContext()),parent,false));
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


                hol.itemPetDogamBinding.txtPetGradeTitle.setText(null);
                hol.itemPetDogamBinding.txtPetCountInfo.setText(null);


                String title = data.grade;
                if(title.equals("전설"))title += "의 펫";
                else title += " "+"등급";
                hol.itemPetDogamBinding.txtPetGradeTitle.setText(title);
                hol.itemPetDogamBinding.txtPetGradeTitle.setTextColor(Color.parseColor("#333D4B"));

                if(data.grade.equals("전설")){
                    hol.itemPetDogamBinding.txtPetGradeTitle.post(() -> {
                        Shader shader = new LinearGradient(
                                0, 0, hol.itemPetDogamBinding.txtPetGradeTitle.getWidth(), 0,
                                new int[]{Color.parseColor("#9494FF"),Color.parseColor("#44B9FF"), Color.parseColor("#44B9FF")},
                                null,
                                Shader.TileMode.CLAMP
                        );
                        hol.itemPetDogamBinding.txtPetGradeTitle.getPaint().setShader(shader);
                        hol.itemPetDogamBinding.txtPetGradeTitle.invalidate();
                    });
                }


                hol.itemPetDogamBinding.llPetCountInfo.setSelected(false);
                if(data.pet_all_have_yn.equals("y"))hol.itemPetDogamBinding.llPetCountInfo.setSelected(true);

                hol.itemPetDogamBinding.txtPetCountInfo.setText(data.total_pet_have_count+"/"+data.total_pet_count);



                DogamPetAdapter dogamPetAdapter = new DogamPetAdapter(baseActivity);
                dogamPetAdapter.setParentAct(baseActivity);
                dogamPetAdapter.setArrayList(data.pet_list);
                dogamPetAdapter.setAdapterItemClickListener(new AdapterItemClickListener() {

                    @Override
                    public void onAdapterItemClick(View view, int position) {
                        NetworkData petInfo = data.pet_list.get(position);
                        baseActivity.goSubTypeAct(DefineUtil.SUB_TYPE.MAIN_PET_MENU, petInfo,false);

                    }

                    @Override
                    public void onAdapterItemClick(View view, Object data) {

                    }

                    @Override
                    public void onAdapterItemLongClick(View view, int position) {

                    }
                });
                int space = (int) (14 * DefineUtil.DESTINY);
                int bSpace = (int) (10 * DefineUtil.DESTINY);
                hol.itemPetDogamBinding.listPet.setNestedScrollingEnabled(false);
                hol.itemPetDogamBinding.listPet.setLayoutManager(new GridLayoutManager(baseActivity, 3));
                hol.itemPetDogamBinding.listPet.addItemDecoration(new ThreeGridSpacesItemDecoration(space, bSpace, baseActivity));
                hol.itemPetDogamBinding.listPet.setAdapter(dogamPetAdapter);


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
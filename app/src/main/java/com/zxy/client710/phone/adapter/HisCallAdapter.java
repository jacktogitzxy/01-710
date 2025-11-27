package com.zxy.client710.phone.adapter;

import android.content.Context;
;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bean.CallLog;
import com.zxy.client710.utils.OnRecyclerViewItemOnClickListener;

import java.util.List;


/**
 * Created by CoderLengary
 */


public class HisCallAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Context context;
    private LayoutInflater inflater;
    private List<CallLog> mList;
    private OnRecyclerViewItemOnClickListener listener;

    public HisCallAdapter(Context context, List<CallLog> list){
        this.context = context;
        inflater = LayoutInflater.from(this.context);
        mList = list;
    }

    public void updateData(List<CallLog> list,boolean isRefresh){
        if(isRefresh){
            mList.clear();
        }
        if(list!=null) {
            mList.addAll(list);
            notifyItemRemoved(list.size());
        }
        notifyDataSetChanged();

    }



    public void setItemClickListener(OnRecyclerViewItemOnClickListener listener){
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_calllog, parent, false);
        return new NormalViewHolder(view,listener);
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        NormalViewHolder normalViewHolder = (NormalViewHolder) holder;
        CallLog data = mList.get(mList.size()-position-1);
        normalViewHolder.textphone.setText(data.getPhone());
        normalViewHolder.textTime.setText(data.getTime());
        if(data.getCall()){
            normalViewHolder.textphone.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getResources().getDrawable(R.drawable.ic_baseline_phone_forwarded_24),null,null,null);
        }else{
            normalViewHolder.textphone.setCompoundDrawablesRelativeWithIntrinsicBounds(context.getResources().getDrawable(R.drawable.ic_baseline_phone_callback_24),null,null,null);
        }
        if(data.getCallState()){
            normalViewHolder.textphone.setTextColor(context.getResources().getColor(R.color.black));
        }else{
            normalViewHolder.textphone.setTextColor(context.getResources().getColor(R.color.read));
        }

    }

    @Override
    public int getItemCount() {
        return mList.size();
    }
    private int getRealPosition(int position) {

        return position;
    }

    class NormalViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener ,View.OnLongClickListener{

        OnRecyclerViewItemOnClickListener listener;
        CardView cardView;
        AppCompatTextView textphone;
        AppCompatTextView textTime;




        public NormalViewHolder(View itemView, final OnRecyclerViewItemOnClickListener listener) {
            super(itemView);
            this.listener = listener;

            textphone = itemView.findViewById(R.id.text_view_phone);
            textTime = itemView.findViewById(R.id.text_view_time);
            cardView = itemView.findViewById(R.id.card_view_layout);
            cardView.setOnClickListener(this);
            cardView.setOnLongClickListener(this);

        }

        @Override
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.card_view_layout:
                    listener.onClick(view,getRealPosition(getAdapterPosition()));
                    break;
                default:break;

            }
        }

        @Override
        public boolean onLongClick(View view) {
            switch (view.getId()) {
                case R.id.card_view_layout:
                    listener.onlongClick(view,getRealPosition(getAdapterPosition()));
                    break;
                default:break;

            }
            return true;
        }
    }
}

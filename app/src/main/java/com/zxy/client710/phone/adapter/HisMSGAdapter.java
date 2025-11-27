package com.zxy.client710.phone.adapter;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bean.Msg;
import com.zxy.client710.utils.OnRecyclerViewItemOnClickListener;

import java.util.List;

;


/**
 * Created by CoderLengary
 */


public class HisMSGAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Context context;
    private LayoutInflater inflater;
    private List<Msg> mList;
    private OnRecyclerViewItemOnClickListener listener;

    public HisMSGAdapter(Context context, List<Msg> list){
        this.context = context;
        inflater = LayoutInflater.from(this.context);
        mList = list;
    }

    public void updateData(List<Msg> list,boolean isRefresh){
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
        View view = inflater.inflate(R.layout.item_msg, parent, false);
        return new NormalViewHolder(view,listener);
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN_MR1)
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        NormalViewHolder normalViewHolder = (NormalViewHolder) holder;
        Msg data = mList.get(mList.size()-position-1);
        normalViewHolder.msg_phone.setText(data.getPhone());
        normalViewHolder.msg_time.setText(data.getTime());
        normalViewHolder.msg_txt.setText(data.getMsg());//显示最后一条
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
//        SwipeMenuLayout swipeLayout;
        View msg_state;
        AppCompatTextView msg_phone,msg_time,msg_txt;
        public NormalViewHolder(View itemView, final OnRecyclerViewItemOnClickListener listener) {
            super(itemView);
            this.listener = listener;
            msg_state = itemView.findViewById(R.id.msg_state);
            msg_phone = itemView.findViewById(R.id.msg_phone);
            msg_time = itemView.findViewById(R.id.msg_time);
            msg_txt = itemView.findViewById(R.id.msg_txt);
            cardView = itemView.findViewById(R.id.card_view_layout);
            cardView.setOnClickListener(this);
            cardView.setOnLongClickListener(this);
            cardView.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    Log.i("zxy","onTouch"+motionEvent.getAction());
                    return false;
                }
            });
//            swipeLayout= itemView.findViewById(R.id.swipe_view);
//            swipeLayout.setOnClickListener(this);
//            swipeLayout.setOnLongClickListener(this);
        }

        @Override
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.card_view_layout:
                    Log.i("zxy","onClick"+view.findFocus());
                    listener.onClick(view,getRealPosition(getAdapterPosition()));
                    break;
                default:break;

            }
        }

        @Override
        public boolean onLongClick(View view) {
            switch (view.getId()) {
                case R.id.card_view_layout:
                    Log.i("zxy","onLongClick"+view.findFocus());
                    listener.onlongClick(view,getRealPosition(getAdapterPosition()));
                    break;
                default:break;

            }
            return true;
        }
    }
}

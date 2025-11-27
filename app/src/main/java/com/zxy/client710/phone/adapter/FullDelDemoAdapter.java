package com.zxy.client710.phone.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bean.Msg;

import java.util.Arrays;
import java.util.List;


/**
 * 介绍：
 * 作者：zhangxutong
 * 邮箱：zhangxutong@imcoming.com
 * 时间： 2016/9/12.
 */

public class FullDelDemoAdapter extends RecyclerView.Adapter<FullDelDemoAdapter.FullDelDemoVH> {
    private Context mContext;
    private LayoutInflater mInfalter;
    private List<Msg> mDatas;

    public FullDelDemoAdapter(Context context, List<Msg> mDatas) {
        mContext = context;
        mInfalter = LayoutInflater.from(context);
        this.mDatas = mDatas;
    }

    @Override
    public FullDelDemoVH onCreateViewHolder(ViewGroup parent, int viewType) {
        return new FullDelDemoVH(mInfalter.inflate(R.layout.item_cst_swipe, parent, false));
    }

    public void updateData(List<Msg> mDatas2,boolean isRefresh){
        if(isRefresh){
            mDatas.clear();
        }
        mDatas.addAll(mDatas2);
        notifyItemRangeInserted(mDatas.size(),mDatas2.size());
    }
    @Override
    public void onBindViewHolder(final FullDelDemoVH holder, final int position) {
        Msg data = mDatas.get(mDatas.size()-position-1);
        List<String> txts = Arrays.asList(data.getMsg().split("##"));
        String acontext = txts.get(txts.size()-1).replace("**","").replace("&&","").replace("##","");
        holder.content.setText(acontext);
        holder.phone.setText(data.getPhone());
        List<String> times = Arrays.asList(data.getTime().split("##"));
        String time = times.get(times.size()-1);
        holder.time.setText(time);

        Log.i("zxyisIsnew",data.isIsnew()+"");
        holder.btnUnRead.setVisibility(data.isIsnew() == false ? View.GONE : View.VISIBLE);
        holder.state.setVisibility(data.isIsnew() == false ? View.INVISIBLE : View.VISIBLE);
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mOnSwipeListener) {

                    mOnSwipeListener.onDel(v,data,holder.getAdapterPosition());
                }
            }
        });
        holder.btnUnRead.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mOnSwipeListener) {
                    mOnSwipeListener.onRead(v, data,holder.getAdapterPosition());
                }
            }
        });
        //注意事项，设置item点击，不能对整个holder.itemView设置咯，只能对第一个子View，即原来的content设置，这算是局限性吧。
        (holder.content).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            //打开
                if (null != mOnSwipeListener) {
                    mOnSwipeListener.onItemClick(v,data,holder.getAdapterPosition());
                }
            }
        });

        //验证长按
        holder.content.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (null != mOnSwipeListener) {
                    mOnSwipeListener.onItemLongClick(v,data,holder.getAdapterPosition());
                }
                return true;
            }
        });

    }


    @Override
    public int getItemCount() {
        return null != mDatas ? mDatas.size() : 0;
    }

    /**
     * 和Activity通信的接口
     */
    public interface onSwipeListener {
        void onDel(View view,Msg msg,int pos);

        void onRead(View view,Msg msg,int pos);
        void onItemClick(View view,Msg msg,int pos);
        void onItemLongClick(View view,Msg msg,int pos);
    }
    private onSwipeListener mOnSwipeListener;
    public onSwipeListener getOnDelListener() {
        return mOnSwipeListener;
    }
    public void setOnDelListener(onSwipeListener mOnDelListener) {
        this.mOnSwipeListener = mOnDelListener;
    }
    class FullDelDemoVH extends RecyclerView.ViewHolder {
        TextView content,phone,time;
        View state;
        ImageButton btnDelete;
        Button btnUnRead;
        public FullDelDemoVH(View itemView) {
            super(itemView);
            content = (TextView) itemView.findViewById(R.id.msg_txt);
            btnDelete = (ImageButton) itemView.findViewById(R.id.btnDelete);
            btnUnRead = (Button) itemView.findViewById(R.id.btnUnRead);
            phone = itemView.findViewById(R.id.msg_phone);
            time = itemView.findViewById(R.id.msg_time);
            state = itemView.findViewById(R.id.msg_state);
        }
    }
}


package com.zxy.client710.phone.adapter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.zxy.client710.R;
import com.zxy.client710.utils.OnRecyclerViewItemOnClickListener;

import java.util.ArrayList;
import java.util.List;


/**
 * Created by CoderLengary
 */


public class ChatsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Context context;
    private LayoutInflater inflater;
    private OnRecyclerViewItemOnClickListener listener;
    private List<String> mList = new ArrayList<>();
    private List<String> mListTime = new ArrayList<>();
    public ChatsAdapter(Context context, List<String> list,List<String> times){
        this.context = context;
        inflater = LayoutInflater.from(this.context);
        mList.addAll(list);
        mListTime.addAll(times);
    }

    public void updateData(List<String> list,List<String> times,boolean isRefresh){
        if(isRefresh){
            mList.clear();
            mListTime.clear();
        }
        mList.addAll(list);
        mListTime.addAll(times);
        notifyItemRangeInserted(mList.size(),list.size());
    }

    public void setItemClickListener(OnRecyclerViewItemOnClickListener listener){
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int lay =  R.layout.chat_a;
        Log.i("zxy", "onCreateViewHolder: viewType==="+viewType);
        switch (viewType) {
            case 1:
                lay = R.layout.chat_a;
                break;
            case 2:
                lay = R.layout.chat_b;
                break;
        }
        View view = inflater.inflate(lay, parent, false);
        return new NormalViewHolder(view,listener);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        NormalViewHolder normalViewHolder = (NormalViewHolder) holder;
        String model = mList.get(position);
        String time =mListTime.get(position);
        normalViewHolder.tv.setText(model.trim().replace("&&","").replace("**","").replace("##",""));
        normalViewHolder.time.setText(time);
    }

    @Override
    public int getItemViewType(int position) {
        String txt = mList.get(position);
        if(txt.trim().startsWith("&&")){
            return 1;//收
        }else  if(txt.trim().startsWith("**")){
            return 2;//发
        }
        return 1;
    }

    @Override
    public int getItemCount() {
        return mList.size();
    }

    class NormalViewHolder extends RecyclerView.ViewHolder{

        private TextView tv,time;

        public NormalViewHolder(View itemView, final OnRecyclerViewItemOnClickListener listener) {
            super(itemView);
            tv = (TextView) itemView.findViewById(R.id.tv);
            time=(TextView) itemView.findViewById(R.id.time);
            tv.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Label", tv.getText());
                    clipboard.setPrimaryClip(clip);
                    // 可以添加用户反馈，如弹出提示复制成功
                    Toast.makeText(context, "已复制到剪贴板", Toast.LENGTH_SHORT).show();

                    return true;
                }
            });
        }


    }

}

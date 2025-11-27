package com.zxy.client710.phone.view;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.zxy.client710.R;
import com.zxy.client710.phone.adapter.ContactsListAdapter;
import com.zxy.client710.phone.bean.Contacts;

import java.util.List;


/**
 * Created by 17120 on 2018/7/2.
 */
public class ConstactWindow extends PopupWindow {
    private View view;
    private ContactsListAdapter mContactsAdapter;
    private ListView listView;
    private TextView title_cancle;
    public ConstactWindow(Context mContext,List<Contacts> mAllCities,ContactsListAdapter.OnCityClickListener listener ) {
        this.view = LayoutInflater.from(mContext).inflate(R.layout.const_popu, null);
        // 设置外部可点击
        this.setOutsideTouchable(true);
        // mMenuView添加OnTouchListener监听判断获取触屏位置如果在选择框外面则销毁弹出框
        this.view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int height = view.findViewById(R.id.pop_layout).getTop();
                int y = (int) event.getY();
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (y < height) {
                        dismiss();
                    }
                }
                return true;
            }
        });
        listView = view.findViewById(R.id.listview_all_city);
        title_cancle = view.findViewById(R.id.title_cancle);
        title_cancle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        /* 设置弹出窗口特征 */
        // 设置视图
        this.setContentView(this.view);
        // 设置弹出窗体的宽和高
        this.setHeight(1800);
        this.setWidth(1000);
        // 设置弹出窗体可点击
        this.setFocusable(true);
//        // 实例化一个ColorDrawable颜色为半透明
//        ColorDrawable dw = new ColorDrawable(0xb0000000);
//        // 设置弹出窗体的背景
//        this.setBackgroundDrawable(dw);
        // 设置弹出窗体显示时的动画，从底部向上弹出
        this.setAnimationStyle(R.style.take_right_anim);
        mContactsAdapter = new ContactsListAdapter(mContext, mAllCities);
        if (mAllCities.size()>2){
            mContactsAdapter.updateLocateState(mAllCities.get(2));
        }
        mContactsAdapter.setOnCityClickListener(listener);
        listView.setAdapter(mContactsAdapter);
    }




}
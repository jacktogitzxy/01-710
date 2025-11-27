package com.zxy.client710.phone.view;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.zxy.client710.R;


/**
 * Created by 17120 on 2018/7/2.
 */
public class MenuPopuWindow extends PopupWindow {
    private View view;
    private TextView phone_name,phone_name2,del_txt;
    private LinearLayout ll1,ll2,ll3;
    public MenuPopuWindow(Context mContext,String name,int arg,View.OnTouchListener clickListener) {
        this.view = LayoutInflater.from(mContext).inflate(R.layout.menu_popu, null);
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
        phone_name = view.findViewById(R.id.phone_name);
        phone_name2 = view.findViewById(R.id.phone_name2);
        del_txt= view.findViewById(R.id.del_txt);
        if(arg==1){
            del_txt.setText(mContext.getResources().getString(R.string.del_contacts));
        }else if(arg==2){
            del_txt.setText(mContext.getResources().getString(R.string.del_calllog));
        }else if(arg==3){
            del_txt.setText(mContext.getResources().getString(R.string.del_msglog));
        }
        ll1 =  view.findViewById(R.id.ll1);
        ll2 =  view.findViewById(R.id.ll2);
        ll3 =  view.findViewById(R.id.ll3);
        ll1.setOnTouchListener(clickListener);
        ll2.setOnTouchListener(clickListener);
        ll3.setOnTouchListener(clickListener);
        setData(name);
        /* 设置弹出窗口特征 */
        // 设置视图
        this.setContentView(this.view);
        // 设置弹出窗体的宽和高
        this.setHeight(800);
        this.setWidth(1000);
        // 设置弹出窗体可点击
        this.setFocusable(true);
//        // 实例化一个ColorDrawable颜色为半透明
//        ColorDrawable dw = new ColorDrawable(0xb0000000);
//        // 设置弹出窗体的背景
//        this.setBackgroundDrawable(dw);
        // 设置弹出窗体显示时的动画，从底部向上弹出
        this.setAnimationStyle(R.style.take_right_anim);
    }


    public void setData(String name){
        phone_name.setText(name.substring(0,1));
        phone_name2.setText(name);
    }


}
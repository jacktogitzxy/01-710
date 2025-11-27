package com.zxy.client710.phone.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bdmsg.BDStates;

import java.util.List;


/**
 * Created by 17120 on 2018/7/2.
 */
public class BDStatesWindow extends PopupWindow {
    private View view;
    private TextView bdstate;
    public BDStatesWindow(Context mContext, BDStates bdStates) {
        this.view = LayoutInflater.from(mContext).inflate(R.layout.bdstate_popu, null);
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
        bdstate = view.findViewById(R.id.bdstate);
        bdstate .setText("用户地址："+bdStates.getPar1()+"\r\n"+
                        "通播地址："+bdStates.getPar2()+"\r\n"+
                "授启类型："+bdStates.getPar3()+"\r\n"+
                "用户标识："+bdStates.getPar4()+"\r\n"+
                "启用/暂停标记："+bdStates.getPar5()+"\r\n"+
                "保密标识："+bdStates.getPar6()+"\r\n"+
                "终端类型："+bdStates.getPar7()+"\r\n"+
                "搜救标识："+bdStates.getPar8()+"\r\n"+
                "J/民标识："+bdStates.getPar9()+"\r\n"+
                "J民交互权限："+bdStates.getPar10()+"\r\n"+
                "我国/友国标识："+bdStates.getPar11()+"\r\n"+
                "用户优先等级："+bdStates.getPar12()+"\r\n"+
                "RD区域等级标识："+bdStates.getPar13()+"\r\n"+
                "RDSS服务频度："+bdStates.getPar14()+"\r\n"+
                "RDSS通信长度等级："+bdStates.getPar15()+"\r\n"+
                "全球标识："+bdStates.getPar16()+"\r\n"+
                "全球短报文交互权限："+bdStates.getPar17()+"\r\n"+
                "全球短报文服务频度："+bdStates.getPar18()+"\r\n"+
                "全球短报文通信长度等级："+bdStates.getPar19()+"\r\n"+
                        "下属用户数："+bdStates.getPar20()+"\r\n"+
                "编组权限："+bdStates.getPar21()+"\r\n"
                );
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

    }




}
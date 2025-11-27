package com.zxy.client710.phone.view;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.TextView;

import com.zxy.client710.R;


/**
 * Created by 17120 on 2018/7/2.
 */
public class ContactsPopuWindow extends PopupWindow {
    private View view;
    private TextView ok,cancel;
    private EditText et_name,et_num;
    private RadioButton isbd;
    public ContactsPopuWindow(Context mContext, View.OnTouchListener clickListener) {
        this.view = LayoutInflater.from(mContext).inflate(R.layout.contacts_popu, null);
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
        ok= view.findViewById(R.id.btn_enter);
        et_name = view.findViewById(R.id.et_name);
        et_num = view.findViewById(R.id.et_num);
        isbd= view.findViewById(R.id.radioGroupButton3);
        ok.setOnTouchListener(clickListener);
        cancel = view.findViewById(R.id.btn_cancel);
        cancel.setOnTouchListener(clickListener);
        et_name.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    if(et_name.getText().toString().length()>0){
                        ok.setTextColor(mContext.getResources().getColor(R.color.blue));
                    }else{
                        ok.setTextColor(mContext.getResources().getColor(R.color.dcdcdc));
                    }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        /* 设置弹出窗口特征 */
        // 设置视图
        this.setContentView(this.view);
        // 设置弹出窗体的宽和高
        this.setHeight(1100);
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



    public void setName(String name){
        et_name.setText(name);
    }

    public String getName(){
        return et_name.getText().toString();
    }

    public void setNum(String num){
        et_num.setText(num);
    }

    public String getNum(){
        return et_num.getText().toString();
    }
    public boolean get4G(){
        return isbd.isChecked();
    }
    public EditText getEt_name() {
        return et_name;
    }

    public EditText getEt_num() {
        return et_num;
    }
}
package com.zxy.client710.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

@SuppressLint("AppCompatCustomView")
public class TextViewM extends TextView {
    public boolean isf=false;
    public TextViewM(Context context) {
        super(context);
        //setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
    }

    public TextViewM(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
       // setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
    }

    public TextViewM(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
       // setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public TextViewM(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
       // setInputType(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
    }

    @Override
    public boolean isFocused() {
        return true;
    }

    public boolean isIsf() {
        return isf;
    }

    public void setIsf(boolean isf) {
        this.isf = isf;
    }

}

package com.zxy.client710.service;

import android.view.View;

/**
 * Created by gaolei on 17/1/6.
 */

public class AllInterface {

    public  interface OnMenuSlideListener{
        void onMenuSlide(float offset);
    }
    public  interface IUnlock{
        void onUnlock();
    }
    public  interface IUpdateLocation{
        void updateLocation(String totalTime, String totalDistance);
        void endLocation();
    }
    public interface SerialPortCallBack{
        void onSerialPortMsg(byte[] msg);
        void onSerialPortMsgString(String msg);
    }
    public interface MqttCallBack{
        void onMqttMsgBytes(byte[] msg);
        void onMqttMsgString(String msg);
    }
    public interface OnItemClickListener {
        void onItemClick(View view, int position);
        void onItemLongClick(View view, int position);
    }
    public interface  OnItemFoucusListener{
        void OnItemFoucus(View view, int position);
    }
}

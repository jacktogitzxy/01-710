package com.zxy.client710.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.utils.Logger
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.lang.Thread.sleep
import java.net.ServerSocket
import java.net.Socket

//服务器
class SocketService : Service(){
    var  service: SocketService = this@SocketService
    lateinit var socketServer: ServerSocket
    lateinit var onmsg: OnmsgListener
    lateinit var socket:Socket
    var isReader:Boolean = false
    fun sendData(data:ByteArray){
        //   if (::socket.isLateinit) {
        try {
            socket.getOutputStream().write(data)
            Log.i(TAG,"sendData="+HexFormatUtils.formatHexString(data))
        }catch (e:Exception){
            Log.i(TAG,"Exception")
        }

        //}
    }
    companion object {
        var TAG = "SocketService"
    }
    override fun onBind(intent: Intent): IBinder? {
        return myBinder
    }
    fun setCallBack(call: OnmsgListener){
        onmsg = call
    }

    inner class MyBinder : Binder() {
        fun get():SocketService{
            return service
        }
    }

    private var myBinder = MyBinder()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
//        initServerSocket()
//        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
//            var notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager;
//            var channel  = NotificationChannel("CHANNEL_ID_STRING", getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH);
//            notificationManager.createNotificationChannel(channel);
//            var notification =  Notification.Builder(getApplicationContext(), "CHANNEL_ID_STRING").build();
//            startForeground(1, notification);
//        }
        return super.onStartCommand(intent, flags, startId)
    }

     fun initServerSocket() {
        socketServer = ServerSocket(Constant.port)
        //监听数据
        ServerAccept()
    }

    override fun onDestroy() {
        Log.i(TAG,"onDestroy close socketServer")
        socketServer.close()
        super.onDestroy()
    }
    private fun ServerAccept(){
        Thread(Runnable {
            while(true){
                try {
                    Log.i(TAG, "等待连接")
                    socket = socketServer.accept()
                    Log.i(TAG, "已连接")
                    getData(socket)
                }catch (e:Exception){
                    e.printStackTrace()
                }
                try {
                    sleep(1000)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }).start()
    }


    private fun getData(s:Socket){
        isReader = true
        Thread(Runnable {
            try {
                val dis = DataInputStream(BufferedInputStream(s.getInputStream()))
                val bytes = ByteArray(1)
                var main = ByteArray(50)
                var i = 0
                while (isReader&&s.isConnected) {
                    try {
                        while (dis.read(bytes) !== -1) {
                            if (i >= 50) {
                                main = ByteArray(50)
                                i = 0
                            }
                            main[i] = bytes[0]
                            if (main[0].toInt()!=0x7F){
                                main = ByteArray(50)
                                i = 0
                            }
                            if (i > 4 && main[0].toInt() == 0x7F&&main[1].toInt() == 0x7F&&main[i-1].toInt()==0x7E&&main[i].toInt()==0x7E
                            ) {
                                //end
                                val byteso = ByteArray(i-3)
                                System.arraycopy(main, 2, byteso, 0, i-3)
                                Log.i(TAG, "完整包 main[i]="+ HexFormatUtils.formatHexString(main))
                                //处理完整head-end
                                if(onmsg!=null) {
                                    onmsg!!.onReceiveByte(byteso)
                                }
                                main = ByteArray(50)
                                i = 0
                            }else {
                                i++
                            }
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                        dis.close();
                        isReader=false;
                        s.close();
                    }
                }
            }catch (e:Exception){
                e.printStackTrace()
            }
        }).start()
    }


}
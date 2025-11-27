package com.zxy.client710.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.util.Log
import android_serialport_api.SerialPort
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.utils.Logger
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.InvalidParameterException


/**
 * Created by Administrator on 2019/7/17.
 */
class SerialPortService : Service() {
    private var mSerialPort: SerialPort? = null
    private var mOutputStream: OutputStream? = null
    private var mInputStream: InputStream? = null
    private var serialPortDataReceiveThread: SerialPortDataReceiveThread? = null
    private var callBack: AllInterface.SerialPortCallBack?=null
    var  service: SerialPortService = this@SerialPortService
    override fun onBind(intent: Intent): IBinder? {
        return myBinder
    }
    fun setCallBack(call: AllInterface.SerialPortCallBack){
        callBack = call
    }

    inner class MyBinder : Binder() {
     fun get():SerialPortService{
         return service
     }
    }

    private var myBinder = MyBinder()

    companion object {

        private val TAG = " BindService "
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        if(serialPortDataReceiveThread!=null){
             serialPortDataReceiveThread!!.interrupt()
             serialPortDataReceiveThread=null
        }
        if(mOutputStream!=null){
            mOutputStream!!.close()
        }
        if(mInputStream!=null){
            mInputStream!!.close()
        }
        if(callBack!=null){
            callBack=null
        }
        LogMsg("onUnbind")
        return super.onUnbind(intent)
    }

    /**
     * 初始化 串口
     */
    fun initSerialPort() {
        LogMsg("initSerialPort4G")
        try {
            if (mSerialPort == null) {
                mSerialPort = SerialPort(File(Constant.devPath4G), Constant.baudRate, 0)
                Log.i(TAG, "initSerialPort: mSerialPort="+mSerialPort)
            }
            mOutputStream = mSerialPort!!.getOutputStream()
            mInputStream = mSerialPort!!.getInputStream()
            Log.i(TAG, "initSerialPort: mOutputStream="+mOutputStream)
            Log.i(TAG, "initSerialPort: mInputStream="+mInputStream)
            if (null != mOutputStream && null != mInputStream) {
                if (null == serialPortDataReceiveThread) {
                    serialPortDataReceiveThread = SerialPortDataReceiveThread()
                }
                serialPortDataReceiveThread!!.start()
            }
        }catch (e:Exception){
           Handler().postDelayed(Runnable {
               initSerialPort()
           },5000)
        }
    }

    fun stopSerial(){
        if (mSerialPort != null) {
            mSerialPort!!.close()
            mSerialPort=null
            serialPortDataReceiveThread!!.interrupt()
            Log.i(TAG, "run: stopSerial="+serialPortDataReceiveThread!!.isInterrupted)
           serialPortDataReceiveThread=null
            mOutputStream=null
        }
    }
    private inner class SerialPortDataReceiveThread : Thread() {
        override fun run() {
            super.run()
            synchronized(this) {
                Log.i(TAG, "run: start read=")
//                val dis = DataInputStream(BufferedInputStream(mInputStream))
                while (!isInterrupted) {
                    var main = ByteArray(500)

                    var len =mInputStream!!.read(main)
                    while (len!=-1){
//                        Logger.i("data=="+HexFormatUtils.encodeHexStr(main))
                        var s = String(main, 0, len).replace("\r","").replace("\n","")
                      //  Logger.i("read-data="+ s)
                        if (callBack!=null){
                            callBack!!.onSerialPortMsgString(s)
                        }
                        len=-1
                    }
                }
            }
        }
    }
    /*synchronized*/
    fun onDataSend(sendDataBuffers: ByteArray) {
        try {
            if (mOutputStream != null) {
                //var sendDataBuffers = byteArrayOf(0x0D,0x0A,0x41, 0x54, 0x2B, 0x53, 0x4F, 0x55, 0x52,0x43,0x45,0x23,0x0D,0x0A)
//                LogMsg("send-data="+HexFormatUtils.encodeHexStr(sendDataBuffers))
                mOutputStream!!.write(sendDataBuffers)
            }
        } catch (e: IOException) {
            LogMsg("----------------------IOException")
            e.printStackTrace()
        }
    }
    fun LogMsg(msg:String){
        Log.i("SeriPortService",msg)
    }
}
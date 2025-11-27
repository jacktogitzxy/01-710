package com.zxy.client710.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import android_serialport_api.SerialPort
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.utils.Logger
import java.io.*
import java.security.InvalidParameterException


/**
 * Created by Administrator on 2019/7/17.
 */
class SerialPortServiceTTYS2 : Service() {
    private var mSerialPort: SerialPort? = null
    private var mOutputStream: OutputStream? = null
    private var mInputStream: InputStream? = null
    private var serialPortDataReceiveThread: SerialPortDataReceiveThread? = null
    private var callBack: AllInterface.SerialPortCallBack?=null
    var  service: SerialPortServiceTTYS2 = this@SerialPortServiceTTYS2
    override fun onBind(intent: Intent): IBinder? {
        return myBinder
    }
    fun setCallBack(call: AllInterface.SerialPortCallBack){
        callBack = call
    }

    inner class MyBinder : Binder() {
     fun get():SerialPortServiceTTYS2{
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
        LogMsg("initSerialPortBD")
        try {
            if (mSerialPort == null) {
                mSerialPort = SerialPort(File(Constant.devPathBD), Constant.baudRate, 0)
            }
            mOutputStream = mSerialPort!!.getOutputStream()
            mInputStream = mSerialPort!!.getInputStream()
            Log.i(TAG, "initSerialPort: mOutputStream="+mOutputStream)
            Log.i(TAG, "initSerialPort: mInputStream="+mInputStream)
            if (null != mOutputStream && null != mInputStream) {
                if (null == serialPortDataReceiveThread) {
                    serialPortDataReceiveThread = SerialPortDataReceiveThread()
                    serialPortDataReceiveThread!!.start()
                }
            }
        }catch (e:SecurityException){
            LogMsg("SecurityException" )
        } catch ( e1:IOException) {
            LogMsg("IOException" )
        } catch ( e2: InvalidParameterException) {
            LogMsg("InvalidParameterException" )
        }
    }

    fun checkBytes(b:ByteArray,len:Int){
        for (i in 0..len){
            if (b[i].toInt()==0x00){
                b[i]=0x20
            }
        }
    }
//    private inner class SerialPortDataReceiveThread : Thread() {
//        override fun run() {
//            super.run()
//            synchronized(this) {
//                Log.i(TAG, "run: start read=")
//                while (!isInterrupted) {
//                    var main = ByteArray(500)
//                    var len =mInputStream!!.read(main)
//                    while (len!=-1){
//                        Logger.i("datalen=="+HexFormatUtils.encodeHexStr(main))
//                        checkBytes(main,len)
//                        var s = String(main, 0, len)
//                        if (callBack!=null){
//                            callBack!!.onSerialPortMsgString(s.trim().replace(" ",""))
//                        }
//                        len=-1
//                    }
//                }
//            }
//        }
//    }
private inner class SerialPortDataReceiveThread : Thread() {
    override fun run() {
        super.run()
        synchronized(this) {
            Log.i(TAG, "run: start read=")
            val dis = DataInputStream(BufferedInputStream(mInputStream))
            while (!isInterrupted) {
                val bytes = ByteArray(1)
                var main = ByteArray(500)
                var i = 0
                try {
                    while (dis.read(bytes) !== -1) {
                        if (i >= 500) {
                            main = ByteArray(500)
                            i = 0
                        }
                        if(main[0].toInt()!=0x24){
                            main = ByteArray(500)
                            i = 0
                        }
                        if(bytes[0].toInt()!=0x00) {
                            main[i] = bytes[0]
                        // Logger.i("read-data=byte"+i+"/"+HexFormatUtils.encodeHexStr(main))
                        if (i > 6
                                && main[i -1].toInt() == 0x0D&&main[i].toInt() == 0x0A
                        ) {
                            //end
                            var byteso = ByteArray(i+1)
                            System.arraycopy(main, 0, byteso, 0, i+1)
                            //  Logger.i("TTYS2-read-data="+HexFormatUtils.encodeHexStr(byteso))
                            //   Logger.i("read-data-size="+byteso.size)
                            //处理完整head-end
                            if(callBack!=null) {
                                var s =String(byteso)
                               //   Logger.i("TTYS2-s=="+s)
                                //  callBack!!.onSerialPortMsg(byteso)
                                callBack!!.onSerialPortMsgString(s)
                            }
                            main = ByteArray(500)
                            i = 0
                        }else {
                            i++
                        }
                        }
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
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
                LogMsg("send-data="+HexFormatUtils.encodeHexStr(sendDataBuffers))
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
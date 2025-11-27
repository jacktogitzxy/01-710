package com.zxy.client710

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import com.lzf.easyfloat.EasyFloat
import com.zxy.client710.phone.database.DaoMaster
import com.zxy.client710.phone.database.DaoSession


/**
 * @author: zxy
 * @function:
 * @date: 2024-0702  15:28
 */
class App : Application() {
    companion object {
        @SuppressLint("StaticFieldLeak")
        lateinit var context: App
//        var server = false
//        var LTEMODEL = 1//4g 模块开关
//        var LTEDATA =1 //4g 数据
//        var BDONOFF = 1//北斗模块

        lateinit var serverInt: Intent
        private lateinit var mHelper: DaoMaster.DevOpenHelper
        private lateinit var db: SQLiteDatabase
        private lateinit var  mDaoMaster:DaoMaster
        private lateinit var mDaoSession: DaoSession
        var commandSerialPort:MutableList<String> = ArrayList()
        var commandSerialPortS0:MutableList<ByteArray> = ArrayList()
        var commandSerialPortS0Back:MutableList<ByteArray> = ArrayList()
        var MIYAOINDEX :MutableList<ByteArray> = ArrayList()
        var BDPACKINDEX = 1
        var MQTTPACKINDEX = 1
        var BDDATAPACKLENGTH = 229
        var BDDATAPACKLENGTHWORD = 70
        var ISSUPPORT =false//支持全球
        // 区域通信长度等级
        //1级-86字节
        //2级-229字节
        //3级-485字节
        //4级-997字节
        //5级-1750字节
        //全球短报文长度
        //70字节
         var MQTT_STATE = false
        lateinit  var  msg:String

//        fun startServer(){
//            App.context.startForegroundService(serverInt)
//            server=true
//        }
//
//        fun stopService(){
//            App.context.stopService(serverInt)
//            server=false
//        }

    }

    override fun onCreate() {
        super.onCreate()
        context = this
        setDatabase(context)
        EasyFloat.init(this, true)
        MIYAOINDEX.add(byteArrayOf(0x55,0x01,0x02,0x03,0x04,0x05,0x05,0x05,0x06,0x06,0x06,0x07,0x06,0x06,0xa6.toByte(),0x02))
        MIYAOINDEX.add(byteArrayOf(0xd2.toByte(),0x03,0x04,0x03,0x01,0x00,0x23,0x23,0x33,0x44,0x44,0x55,0x06,0x06,0x06,0x03))
        MIYAOINDEX.add(byteArrayOf(0x55,0x01,0x02,0x03,0xe4.toByte(),0x05,0x05,0x05,0xd5.toByte(),0x30,0x36,0x07,0x06,0x06,0x06,0x04))
        MIYAOINDEX.add(byteArrayOf(0x55,0xd5.toByte(),0x30,0x36,0x04,0x05,0x05,0x05,0x06,0xd6.toByte(),0x06,0x07,0x06,0x06,0x06,0x05))
        MIYAOINDEX.add(byteArrayOf(0x55,0x01,0x02,0x03,0x04,0x05,0x55,0x05,0x06,0x06,0x06,0x07,0x06,0x06,0x06,0x0a))
        MIYAOINDEX.add(byteArrayOf(0x55,0x01,0x02,0x03,0x04,0x05,0x05,0x55,0x06,0x06,0xd5.toByte(),0x30,0x36,0x06,0xe6.toByte(),0x0c))
    }

    private fun setDatabase(context: Context) {
        mHelper =  DaoMaster.DevOpenHelper(context, "contacts_db", null)
        db = mHelper.getWritableDatabase()
        mDaoMaster =  DaoMaster(db)
        mDaoSession = mDaoMaster.newSession()
    }

    fun getDaoSession():DaoSession{
        return mDaoSession
    }
     fun getDb():SQLiteDatabase{
        return db
    }
}
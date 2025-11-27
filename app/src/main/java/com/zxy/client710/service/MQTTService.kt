package com.zxy.client710.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PreferenceManager
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*


/**
 * Created by Administrator on 2019/7/17.
 */
class MQTTService : Service() {
    var TAG = "MQTTService"
    private lateinit var mqttClient: MqttAndroidClient
    var  service: MQTTService = this@MQTTService
    private lateinit var pm:PreferenceManager
    private var callBack: AllInterface.MqttCallBack?=null
    override fun onBind(intent: Intent): IBinder? {
        pm = PreferenceManager.getInstance(this@MQTTService)
        return myBinder
    }
    fun setCallBack(call: AllInterface.MqttCallBack){
        callBack = call
    }

    inner class MyBinder : Binder() {
     fun get():MQTTService{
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
        Logger.i("onUnbind,unsubscribe,disconnect")
       var subscribe = pm.getPackage("MQTT_SUBSCRIBE")
       if (subscribe==null||subscribe.equals("null")){
           subscribe=Constant.subscribe
       }
        if( App.MQTT_STATE) {
            unsubscribe(subscribe)
            disconnect()
        }
        LogMsg("onUnbind")
        return super.onUnbind(intent)
    }

    /**
     * 初始化 MQTT
     */
    //连接服务器
    fun connect(context: Context) {
        var serverURI = pm.getPackage("WIFISERVER")
        var port = pm.getPackage("WIFISERVER_PORT")
        var clientID =  pm.getPackage("MQTT_CLIENTID")
        var username = pm.getPackage("MQTT_USERNAME")
        var pwd= pm.getPackage("MQTT_PWD")
        var subscribe = pm.getPackage("MQTT_SUBSCRIBE")
        //"tcp://59.110.125.231:1883";
        if (serverURI==null||port==null||serverURI.equals("null")||port.equals("null")){
            serverURI="59.110.125.231"
            port = "1883"
            pm.putString("WIFISERVER","59.110.125.231")
            pm.putString("WIFISERVER_PORT","1883")
        }
        if (clientID==null||clientID.equals("null")){
            clientID=Constant.clientID
            pm.putString("MQTT_CLIENTID",clientID)
        }
        //
        mqttClient = MqttAndroidClient(context, "tcp://$serverURI:$port", clientID)
        mqttClient.setCallback(object : MqttCallback {
            override fun messageArrived(topic: String?, message: MqttMessage?) {
                Log.d(TAG, "Receive message: ${message.toString()} from topic: $topic")
                if(callBack!=null){
                   // callBack!!.onMqttMsgString(message.toString())
                    callBack!!.onMqttMsgBytes(message!!.payload)
                }
            }

            override fun connectionLost(cause: Throwable?) {
                Log.d(TAG, "Connection lost ${cause.toString()}")
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) {

            }
        })
        val options = MqttConnectOptions()
        if (username==null||pwd==null||username.equals("null")||pwd.equals("null")){
            username=Constant.username
            pwd = Constant.password
            pm.putString("MQTT_USERNAME",username)
            pm.putString("MQTT_PWD",pwd)
        }
        options.userName =username
        options.password = pwd.toCharArray()
        if (subscribe==null||subscribe.equals("null")){
            subscribe=Constant.subscribe
            pm.putString("MQTT_SUBSCRIBE",subscribe)
        }
        try {
            mqttClient.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Connection success")
                    App.MQTT_STATE=true
                    subscribe(subscribe)
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Connection failure")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }

    }
    //订阅
    fun subscribe(topic: String, qos: Int = 1) {
        try {
            mqttClient.subscribe(topic, qos, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Subscribed to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to subscribe $topic")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }
    //取消订阅
    fun unsubscribe(topic: String) {
        try {
            mqttClient.unsubscribe(topic, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "Unsubscribed to $topic")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to unsubscribe $topic")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }
    //发布消息
    fun publish(topic: String, msg: ByteArray, qos: Int = 1, retained: Boolean = false) {

        try {
            val message = MqttMessage()
            message.payload = msg
            message.qos = qos
            message.isRetained = retained
            mqttClient.publish(topic, message, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    Log.d(TAG, "$msg published to $topic"+"---HEX="+HexFormatUtils.formatHexString(msg))
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "$msg failed published to $topic"+"---HEX="+HexFormatUtils.formatHexString(msg))
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }
    //断开连接
    fun disconnect() {
        try {
            mqttClient.disconnect(null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
                    App.MQTT_STATE=false
                    Log.d(TAG, "Disconnected")
                }

                override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                    Log.d(TAG, "Failed to disconnect")
                }
            })
        } catch (e: MqttException) {
            e.printStackTrace()
        }
    }


    fun LogMsg(msg:String){
        Log.i("SeriPortService",msg)
    }
}
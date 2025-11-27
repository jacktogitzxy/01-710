package com.zxy.client710

import android.app.Activity
import android.content.*
import android.os.*
import android.text.TextUtils
import android.text.format.DateFormat
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.lzf.easyfloat.EasyFloat
import com.lzf.easyfloat.enums.ShowPattern
import com.lzf.easyfloat.enums.SidePattern
import com.lzf.easyfloat.interfaces.OnInvokeView
import com.zxy.ase_model.JniUtils
import com.zxy.client710.applist.AppListActivity
import com.zxy.client710.mqtt.bean.MQTTdataFile
import com.zxy.client710.mqtt.bean.MQTTpackUtils
import com.zxy.client710.net.Connect
import com.zxy.client710.phone.MsgActivity
import com.zxy.client710.phone.PhoneActiviy
import com.zxy.client710.phone.bdmsg.BDMsgActivity
import com.zxy.client710.phone.bdmsg.BDStates
import com.zxy.client710.phone.bdmsg.BDpackUtils
import com.zxy.client710.phone.bean.BDMsg
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.BDStatesWindow
import com.zxy.client710.service.*
import com.zxy.client710.setting.SettingsTabActivity
import com.zxy.client710.udp.UdpMessageTool
import com.zxy.client710.upload.UploadActivity
import com.zxy.client710.utils.FileUtils
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinUtils
import com.zxy.client710.utils.PreferenceManager
import com.zxy.client710.view.BattaryView
import kotlinx.android.synthetic.main.activity_main.*
import java.io.*
import java.lang.ref.WeakReference
import java.net.DatagramSocket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*
import kotlin.collections.ArrayList


@ExperimentalStdlibApi
class MainActivity : AppCompatActivity() {
    //socket
    var socketService: SocketService? = null
    //串口
    var serialPortService: SerialPortService? = null
    //串口ttyS2
    var bm:BatteryManager?=null
    var serialPortServiceTTYS2: SerialPortServiceTTYS2? = null
    var serialPortServiceTTYS0: SerialPortServiceTTYS0? = null
    //mqtt
    var mqttService: MQTTService? = null
    private lateinit var  dbutil: DataUtil
    private lateinit var pm:PreferenceManager
    private var pushtopic="null"
    private var mqtt_flag="null"
    private var blockSize = "1"
    private var JINGMO=10
    private var LTEPW =0
    private var BDPW =0
    private var WIFIPW =0
    private var LTESERVER =""
    private var LTESERVER_PORT =0
    private var WIFISERVER =""
    private var WIFISERVER_PORT =""
    private var QUYU = -1
    private var AUTO =-1
    private var BDID =10000
    private var CLIENTID =10000000
    private var MIYAO =-1
    private var MIYAOTYPE =-1
    private var LTEMODEL =1//1开启 0关闭
    private var LTEDATA =1
    private var BDONOFF =1
    private var hidbd = false
    private var SENDS0_FW = 61//北斗发送间隔
    private var SOSLOCATION= false//活动范围SOS
    private var SOSUSB= false//USB SOS
    private var SOSBAT= false//电量
    private var lat = 0.00
    private var lng = 0.00
    private var latSOS = 0.00//sos lat
    private var lngSOS = 0.00//sos lng
    private var rSOS = 0L//sos活动半径
    private var a400a4 = ByteArray(18)
    var handler = MyHandler(this@MainActivity)
    class MyHandler(activity: MainActivity) : Handler() {
        private val mActivity: WeakReference<MainActivity>
        init {
            mActivity = WeakReference<MainActivity>(activity)
        }
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            val activity = mActivity.get()
            if (activity != null) {
                if(msg.what==101){
                    activity.ToastA(msg.arg1)
                }else if (msg.what==119){
                    var command = "\$CCICR,0,00*68\r\n"
                    activity.serialPortServiceSendS0B(command.encodeToByteArray())
                    Logger.i("serialPortServiceSendS0B")
                }else if(msg.what==120){
                    activity.showPoupmenu(activity.main_root,activity.bdStates)
                }else if(msg.what==121){
                    activity.ToastB("发送失败")

                }else if(msg.what==122){
                    activity.ToastB("已发送")

                }else if(msg.what==123){
                    activity.ToastB("收到非法消息:"+msg.obj.toString())

                }else if(msg.what==124){
                    var command = "\$BDGLS,0*42\r\n"
                    if(msg.arg1==4){
                        command = "\$BDGLS,1*43\r\n"
                    }
                    activity.serialPortServiceSendS0B(command.encodeToByteArray())
                }else if(msg.what==125){
                    var command = "\$CCRIS,*64\r\n"
                    activity.serialPortServiceSendS0B(command.encodeToByteArray())
                }
                else if(msg.what==130){
                    activity.setBdRssi()
                }else if(msg.what==131){//补报
                    activity.ToastB("对方接收丢包，重新补发，请等待！！")
                }else if(msg.what==132){//接收完成
                    activity.ToastB("对方接收完成！！")
                }else if(msg.what==133){
                    activity.setBdWORLDRssi()
                }

            }
        }
    }
    private fun ToastB(res:String){
        Toast.makeText(this@MainActivity,res,Toast.LENGTH_SHORT).show()
    }

    private fun ToastA(time:Int){
        Toast.makeText(this@MainActivity,"发送失败：频率未到!请等待"+time+"秒",Toast.LENGTH_SHORT).show()
    }
//    var UDPDatatets:MutableList<String> = ArrayList()
//    private lateinit  var pool: ScheduledExecutorService
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                //    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                //    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(R.layout.activity_main)
        registerReceivers()
        setUdpData("'$'GNRMC,080758.00,A,2306.01961,N,11318.98277,E,0.143,,150824,,,A,V*1B")
        init()

   //     handler.postDelayed(Runnable {
//            //$BDTCI,2031958,2031960,2,145059,2,0,0123456789*36
//            //2443435443512c3132333435363332312c322c312c332ca400a605f5e10000000000003e00010000000f0000000000a4b4f3b8c5bbb9d3d02d313233a3a12c302a44320d0a
//            var byte_m = byteArrayOf(0x24,0x42,0x44,0x54,0x43,0x49,0x2C,0x31,0x32,0x33,0x34,0x35,0x36,0x33,
//                0x32,0x31,0x2C,0x32,0x30,0x33,0x31,0x39,0x36,0x30,0x32,0x2C,0x32,0x2C,0x31,0x34,0x35,
//                0x30,0x35,0x39,0x2C,0x33,0x2C,0x30,0x2C,
//                0xA4.toByte(),0x00,0xA6.toByte(),0x05,0xF5.toByte(),0xE1.toByte(),0x00,0x00,0x00,0x00,0x00,0x00,0x3E,0x00,0x02,0x00,0x00,
//                0x00,0x11,0x00,0x00,0x00,0x00,0x00,0xA4.toByte(),0xB4.toByte(),0xF3.toByte(),0xBA.toByte(),0xD3.toByte(),0xBE.toByte(),0xE7.toByte(),0xB2.toByte(),0xC5.toByte(),0xB2.toByte(),0xBB.toByte(),
//                0xBB.toByte(),0xE1.toByte(),0x31,0x32,0x33,0x2B,0x2A,0x39,0x30)
//
          // callTTYS0.onSerialPortMsgString("\$BDTCI,4223619,4223619,2,060219,3,1,A4A400A605F5E10000000000003E000100000007000000000034323233363139*47")
           // callTTYS0.onSerialPortMsgString("\$BDTCI,4223619,4223619,2,072806,3,0,A4A400A605F5E10000000000003E00030204002D0000000000FDCDBFCDBFDFB4DFB4B9BEB9BEC8CBC8A5C2A5BFD5C8E7CDBCCDC1CCE5BAFACDBCCDBCCEDECDBCBCB8B8F6BAC5*32")
      //  },5000)
//        var ns = "11318.98277"
//       var dufen = ns.split(".")[0]
//        var du = dufen.subSequence(0,dufen.length-2).toString()
//        var fen = dufen.subSequence(dufen.length-2,dufen.length).toString()
//       var  miao = ns.split(".")[1]
//        Logger.i("du ="+du +"--"+Integer.parseInt(du))
//        Logger.i("fen ="+fen +"--"+(Integer.parseInt(fen).toFloat())/60)
//        Logger.i("miao ="+miao +"--"+(Integer.parseInt(miao).toFloat())/36000)
//      var   dd = Integer.parseInt(du)+(Integer.parseInt(fen).toFloat())/60+(Integer.parseInt(miao).toFloat())/360000
//        Logger.i("经度=="+ns+"---转换="+dd)
        //半径航向

//        var hangxing = HexFormatUtils.floattobyte2 ("5.5",0,0)
//       Logger.i("hangxing"+hangxing[0]+"---"+hangxing[1])

//        UDPDatatets.add("'$'GNRMC,081331.00,A,2306.02909,N,11318.98127,E,0.552,,220824,,,A,V*1A")
//        UDPDatatets.add("'$'GNRMC,081332.00,A,2306.02893,N,11318.98158,E,0.801,,220824,,,A,V*18")
//        UDPDatatets.add("'$'GNRMC,081333.00,A,2306.02825,N,11318.98137,E,0.037,,220824,,,A,V*10")
//        UDPDatatets.add("'$'GNRMC,081334.00,A,2306.02764,N,11318.98110,E,2.445,,220824,,,A,V*1B")
//        UDPDatatets.add("'$'GNRMC,081335.00,A,2306.02693,N,11318.98065,E,2.109,,220824,,,A,V*1D")
//        UDPDatatets.add("'$'GNRMC,081336.00,A,2306.02695,N,11318.98094,E,1.054,,220824,,,A,V*1C")
//        UDPDatatets.add("'$'GNRMC,081337.00,A,2306.02587,N,11318.98035,E,0.150,,220824,,,A,V*12")
//        UDPDatatets.add("'$'GNRMC,081338.00,A,2306.02577,N,11318.98040,E,0.762,,220824,,,A,V*17")
//        UDPDatatets.add("'$'GNRMC,081339.00,A,2306.02577,N,11318.98060,E,1.621,,220824,,,A,V*13")
//        UDPDatatets.add("'$'GNRMC,081340.00,A,2306.02497,N,11318.98008,E,1.162,,220824,,,A,V*1C")
//        UDPDatatets.add("'$'GNRMC,081341.00,A,2306.02519,N,11318.98024,E,0.820,,220824,,,A,V*1A")
//        UDPDatatets.add("'$'GNRMC,081342.00,A,2306.02598,N,11318.98101,E,0.428,,220824,,,A,V*12")
//        UDPDatatets.add("'$'GNRMC,081343.00,A,2306.02805,N,11318.98245,E,0.654,,220824,,,A,V*10")
    }

    private fun registerReceivers() {
        var filter =  IntentFilter()
//        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
//        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
//        filter.addAction(UsbManager.ACTION_USB_ACCESSORY_ATTACHED)
        filter.addAction(/*"android.hardware.usb.action.USB_STATE"*/Intent.ACTION_POWER_CONNECTED)
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED)
//        filter.addAction(Intent.ACTION_UMS_CONNECTED)
        registerReceiver(mUsbReceiver, filter)
        filter =  IntentFilter()
        filter.addAction(Constant.ACTION_SETTING_MSG)
        registerReceiver(mSettingsReceiver, filter)
        filter =  IntentFilter()
        filter.addAction(Constant.ACTION_SEND_FILE)
        registerReceiver(mSendFileReceiver, filter)
    }

    private fun sendFileByBDPOWER(res:String){
        var pd =pm.getPackage("BDPD")
        if(pd==null||pd.equals("null")){
            pd = "2"
        }
        Thread(Runnable {
            var data = HexFormatUtils.ChineseToBytes(res)
            Logger.i("BDSEND size=" + data.size)
            if(data.size>1) {
                var cutLength = 32//分包固定字节长度
                if (MIYAO == 1) {
                    cutLength = 32 + 4//加密多4byte
                }
                var datascut = HexFormatUtils.cutData(data, (App.BDDATAPACKLENGTH - cutLength * 2) / 2, MIYAO, String(App.MIYAOINDEX.get(MIYAOTYPE)))
                if(datascut.size>50){
                    handler.post(Runnable {
                        ToastB("文件太大，不允许发送!!!!")
                    })

                }else {
                    App.commandSerialPortS0Back.clear()
                    var num = "4223619"//BDID.toString()
                    var rz = "1"
                    var code = "3"
                    var typeindex = ".txt"

                    if (num.length > 0) {
                        //组合包
                        //  var head: ByteArray = ("\$"+"CCTCQ,$num,$pd,$rz,$code,").encodeToByteArray()
                        // var end: ByteArray = ",0".encodeToByteArray()
                        for (i in 0..datascut.size - 1) {
                            //长报文组装
                            var packdataLong = ByteArray(32)
                            if (i == 0) {
                                App.BDPACKINDEX++
                                if (App.BDPACKINDEX > 255) {
                                    App.BDPACKINDEX = 1
                                }
                                pm.putInt("BDPACKINDEX", App.BDPACKINDEX)
                                packdataLong = BDpackUtils.CalculatePack(MIYAO, MIYAOTYPE, SENDS0_FW, datascut.size, datascut[i].size, typeindex,true)

                            } else {
                                packdataLong = BDpackUtils.CalculatePackSecond(MIYAO, MIYAOTYPE, SENDS0_FW, datascut.size, datascut[i].size, i+1)
                            }
                            Log.i("TESTBDpack", "packdataLong=" + HexFormatUtils.formatHexString(packdataLong))
                            var headstr =  HexFormatUtils.encodeHexStr(packdataLong, false) + HexFormatUtils.encodeHexStr(datascut[i], false)//包头
                            Log.i("TESTBDpack", "headstr=" + headstr)
                            var cmd = ("\$" + "CCTCQ,$num,$pd,$rz,$code,") + headstr + ",0"
                            var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                            var checkar = ByteArray(1)
                            checkar[0] = checksum
                            var cmdcheck = (cmd + "*" + HexFormatUtils.encodeHexStr(checkar, false) + "\r\n").encodeToByteArray()
                            //添加到发送队列
                            App.commandSerialPortS0.add(cmdcheck)
                            //备份
                            //  App.commandSerialPortS0Back.add(cmdcheck)

                        }
                    }

                }
            }else{

            }
        }).start()

        Thread(Runnable {
            var data = HexFormatUtils.ChineseToBytes(res)
                Logger.i("MQTTSEND size=" + data.size)
                if(data.size>1) {
                    var datascut = HexFormatUtils.cutData(data, 200*1024, MIYAO, String(App.MIYAOINDEX.get(MIYAOTYPE)))
                    Logger.i("MQTTSEND datascut size=" + datascut.size)
                    var typeindex = ".txt"
                    //组合包
                    for (i in 0..datascut.size - 1) {
                        //长报文组装
                        var packdataLong = ByteArray(32)
                        if (i == 0) {
                            packdataLong = MQTTpackUtils.CalculatePack(MIYAO, MIYAOTYPE, datascut.size, datascut[i].size, typeindex)
                            App.MQTTPACKINDEX++
                            pm.putInt("MQTTPACKINDEX", App.MQTTPACKINDEX)
                        } else {
                            packdataLong = MQTTpackUtils.CalculatePackSecond(MIYAO, MIYAOTYPE, datascut.size, datascut[i].size, i)
                        }
                        Log.i("MQTTSEND", "packdataLong=" + HexFormatUtils.formatHexString(packdataLong))

                        var sendMqttPack =ByteArray(packdataLong.size+datascut[i].size)
                        System.arraycopy(packdataLong, 0, sendMqttPack, 0, packdataLong.size)
                        System.arraycopy(datascut[i], 0, sendMqttPack, packdataLong.size, datascut[i].size)
                        Log.i("MQTTSEND", "packdataLong=" + HexFormatUtils.formatHexString(sendMqttPack))
                        mqttService!!.publish(Constant.pushtopic,sendMqttPack)
                    }

                }else{

                }
            }).start()


    }

    //brocast
    var mUsbReceiver = object: BroadcastReceiver(){
        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        override fun onReceive(p0: Context, intent: Intent) {
           /* var conn = intent.extras!!.getBoolean("connected")
              //  ToastB("USB "+conn)
            if(conn){
                SOSBAT= false
            }else{
                SOSBAT = true
            }

            */
           if(intent.action==Intent.ACTION_POWER_CONNECTED){
               var res = "已连接宿主"
               ToastB(res)
               sendFileByBDPOWER(res)
           }else if(intent.action==Intent.ACTION_POWER_DISCONNECTED){
               var res = "脱离宿主"
               ToastB(res)
               sendFileByBDPOWER(res)
           }
        }
    }
    var mSettingsReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context?, p1: Intent?) {
            var data = p1!!.extras!!.getByteArray("command")
            checkSettingMsgData(data!!)
        }


    }

    //发送文件
    var mSendFileReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context?, p1: Intent?) {
           var path = p1!!.getStringExtra("PATH")
            var type =p1!!.getIntExtra("TYPE",0)

            var port = p1!!.getIntExtra("PORT",1)
            Logger.i("BDSENDFILE---------PATH=="+path+"----TYPE="+type+"-----------port="+port)
            if(port==1) {
                sendFileByBD(type, path!!)
            }else  if(port==2) {
                snedDataByMqttFile(type, path!!)
            }
        }
    }
    private fun sendFileByBD(type:Int,path:String){
        var pd =pm.getPackage("BDPD")
        if(pd==null||pd.equals("null")){
            pd = "2"
        }
        Thread(Runnable {
            var data = getFileData(path)
            Logger.i("BDSEND size=" + data.size)
            if(data.size>1) {
                var cutLength = 32//分包固定字节长度
                if (MIYAO == 1) {
                    cutLength = 32 + 4//加密多4byte
                }
                var datascut = HexFormatUtils.cutData(data, (App.BDDATAPACKLENGTH - cutLength * 2) / 2, MIYAO, String(App.MIYAOINDEX.get(MIYAOTYPE)))
                if(datascut.size>50){
                    handler.post(Runnable {
                        ToastB("文件太大，不允许发送!!!!")
                    })

                }else {
                    App.commandSerialPortS0Back.clear()
                    var num = BDID.toString()
                    var rz = "1"
                    var code = "3"
                    var typeindex = ".jpg"
                    if (type == 1) {
                        typeindex = ".mp3"
                    }
                    if (num.length > 0) {
                        //组合包
                        //  var head: ByteArray = ("\$"+"CCTCQ,$num,$pd,$rz,$code,").encodeToByteArray()
                        // var end: ByteArray = ",0".encodeToByteArray()
                        for (i in 0..datascut.size - 1) {
                            //长报文组装
                            var packdataLong = ByteArray(32)
                            if (i == 0) {
                                App.BDPACKINDEX++
                                if (App.BDPACKINDEX > 255) {
                                    App.BDPACKINDEX = 1
                                }
                                pm.putInt("BDPACKINDEX", App.BDPACKINDEX)
                                packdataLong = BDpackUtils.CalculatePack(MIYAO, MIYAOTYPE, SENDS0_FW, datascut.size, datascut[i].size, typeindex,true)

                            } else {
                                packdataLong = BDpackUtils.CalculatePackSecond(MIYAO, MIYAOTYPE, SENDS0_FW, datascut.size, datascut[i].size, i+1)
                            }
                            Log.i("TESTBDpack", "packdataLong=" + HexFormatUtils.formatHexString(packdataLong))
                            var headstr =  HexFormatUtils.encodeHexStr(packdataLong, false) + HexFormatUtils.encodeHexStr(datascut[i], false)//包头
                            Log.i("TESTBDpack", "headstr=" + headstr)
                            var cmd = ("\$" + "CCTCQ,$num,$pd,$rz,$code,") + headstr + ",0"
                            var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                            var checkar = ByteArray(1)
                            checkar[0] = checksum
                            var cmdcheck = (cmd + "*" + HexFormatUtils.encodeHexStr(checkar, false) + "\r\n").encodeToByteArray()
                            //添加到发送队列
                            App.commandSerialPortS0.add(cmdcheck)
                            //备份
                          //  App.commandSerialPortS0Back.add(cmdcheck)

                        }
                    }
                    handler.post(Runnable {
                        ToastB("文件发送成功")
                    })
                }
            }else{
                handler.post(Runnable {
                    ToastB("文件读取错误发送失败")
                })
            }
        }).start()

    }
    private fun snedDataByMqttFile(type:Int,path:String){
        Thread(Runnable {
            var data = getFileData(path)
            Logger.i("MQTTSEND size=" + data.size)
            if(data.size>1) {
                var datascut = HexFormatUtils.cutData(data, 200*1024, MIYAO, String(App.MIYAOINDEX.get(MIYAOTYPE)))
                Logger.i("MQTTSEND datascut size=" + datascut.size)
                    var typeindex = ".jpg"
                    if (type == 1) {
                        typeindex = ".mp3"
                    }
                        //组合包
                        for (i in 0..datascut.size - 1) {
                            //长报文组装
                            var packdataLong = ByteArray(32)
                            if (i == 0) {
                                packdataLong = MQTTpackUtils.CalculatePack(MIYAO, MIYAOTYPE, datascut.size, datascut[i].size, typeindex)
                                App.MQTTPACKINDEX++
                                pm.putInt("MQTTPACKINDEX", App.MQTTPACKINDEX)
                            } else {
                                packdataLong = MQTTpackUtils.CalculatePackSecond(MIYAO, MIYAOTYPE, datascut.size, datascut[i].size, i)
                            }
                            Log.i("MQTTSEND", "packdataLong=" + HexFormatUtils.formatHexString(packdataLong))

                            var sendMqttPack =ByteArray(packdataLong.size+datascut[i].size)
                            System.arraycopy(packdataLong, 0, sendMqttPack, 0, packdataLong.size)
                            System.arraycopy(datascut[i], 0, sendMqttPack, packdataLong.size, datascut[i].size)
                            Log.i("MQTTSEND", "packdataLong=" + HexFormatUtils.formatHexString(sendMqttPack))
                            mqttService!!.publish(Constant.pushtopic,sendMqttPack)
                        }
                handler.post(Runnable {
                    ToastB("文件发送成功")
                })


            }else{
                handler.post(Runnable {
                ToastB("文件读取错误发送失败")
                })
            }
        }).start()

       /* Thread(Runnable {
            var data = getFileData(path)
            Logger.i("MQTTSEND size="+data.size)
            var mqData:MQTTdataFile? =null
            if(data.size>1) {
                if (type == 3) {//pic
                    mqData = MQTTdataFile("407", Constant.clientID, MIYAO, "000" + MIYAOTYPE, "png", type, data, System.currentTimeMillis())
                } else if (type == 1) {//mp3
                    mqData = MQTTdataFile("408", Constant.clientID, MIYAO, "000" + MIYAOTYPE, "mp3", type, data, System.currentTimeMillis())
                }
                var jsonString = Gson().toJson(mqData)
                Logger.i("MQTTSEND SENDFILE="+jsonString)
                mqttService!!.publish(Constant.pushtopic,jsonString.toByteArray())
                ToastB("文件发送成功")
            }else{
                ToastB("文件发送失败")
            }
        }).start()
*/

    }
    private fun getFileData(path: String):ByteArray{
        var data = ByteArray(1)
        var inputStream: InputStream? =null
        var bufferedInputStream:BufferedInputStream? =null
        try {
             inputStream= FileInputStream(path)
             bufferedInputStream = BufferedInputStream(inputStream)
             data = ByteArray(inputStream.available())
            bufferedInputStream.read(data)
            // do something with the data
        } catch (e: IOException) {
            e.printStackTrace()
        }finally {
            inputStream!!.close()
            bufferedInputStream!!.close()
        }
        return data
    }
    private fun init4G() {
        //AT^DSCI=1  设置消息提示
        //AT+QURCCFG="urcport","usbat" 设置usb ttyusb1 通信
        //AT+CNMI=2,2,0,0,0  设置消息直接收
        //AT+CMGF=1  设置短消息文本模式
        var command0="AT^DSCI=1"+";\r\n"
        var command1 = "AT+QURCCFG=\"urcport\",\"usbat\""+";\r\n"//usbat  //uart1
        var command2="AT+CNMI=2,2,0,0,0"+";\r\n"
        var command3 ="AT+CMGF=1;\r\n"
        var command4 ="AT+QNETDEVCTL=1,1,1;\r\n"//usb网卡
        var command5="AT+CSCS=UCS2"+";\r\n"
        App.commandSerialPort.add(command0)
        App.commandSerialPort.add(command1)
        App.commandSerialPort.add(command2)
        App.commandSerialPort.add(command3)
        App.commandSerialPort.add(command4)
        App.commandSerialPort.add(command5)
    }
    var resetMQTT=Thread(Runnable {
            unbindService(connMQTT)
            initMQTTservice()
    })
fun checkSettingMsgData(data: ByteArray){
    Logger.i("checkSettingMsgData="+HexFormatUtils.formatHexString(data))
    when(data[1].toInt()){
        0x01->{//4g频率
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            LTEPW = HexFormatUtils.Byte2Int(byte_data)
            Logger.i("LTEPW="+LTEPW)
            pm.putInt("LTEPW",LTEPW)
            stopPool()
            initUDP()
        }
        0x02->{//北斗频率
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            BDPW = HexFormatUtils.Byte2Int(byte_data)
            Logger.i("BDPW="+BDPW)
            pm.putInt("BDPW",BDPW)
        }
//        0x03->{//wifi频率
//            var  byte_data = ByteArray(4)
//            byte_data[0]=data[3]
//            byte_data[1]=data[4]
//            byte_data[2]=data[5]
//            byte_data[3]=data[6]
//            WIFIPW = HexFormatUtils.Byte2Int(byte_data)
//            Logger.i("WIFIPW="+WIFIPW)
//            pm.putInt("WIFIPW2",WIFIPW)
//        }
        0x04->{//4G 地址
            WIFISERVER =(data[3].toInt() and 0xff).toString()+"."+(data[4].toInt() and 0xff).toString()+"."+(data[5].toInt() and 0xff).toString()+"."+(data[6].toInt() and 0xff).toString()
            Logger.i("WIFISERVER="+WIFISERVER)
            pm.putString("WIFISERVER",WIFISERVER)
        }
        0x05->{//4G 端口
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            WIFISERVER_PORT = HexFormatUtils.Byte2Int(byte_data).toString()
            Logger.i("WIFISERVER_PORT="+WIFISERVER_PORT)
            pm.putString("WIFISERVER_PORT",WIFISERVER_PORT)
        }
        0x06->{//区域全球
            QUYU=data[3].toInt()
            pm.putInt("QUYU",QUYU)
            pm.putInt("QUYUAUTO",data[2].toInt())
            var msg = Message()
            msg.what=124
            msg.arg1= QUYU
            handler.sendMessage(msg)

            handler.postDelayed(Runnable {
                //关闭北斗
                var  byte_data = ByteArray(3)
                byte_data[0]=0x01
                byte_data[1]=0x02
                byte_data[2]=0x08
                sendDataCommandByUDP(byte_data)
                BDONOFF=0
                pm.putInt("BDONOFF",BDONOFF)
                Logger.i("关闭北斗")
                rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                bdp="00"
            },1000)


            handler.postDelayed(Runnable {
                var  byte_data = ByteArray(3)
                byte_data[0]=0x01
                byte_data[1]=0x02
                byte_data[2]=0x07
                sendDataCommandByUDP(byte_data)
                BDONOFF=1
                pm.putInt("BDONOFF",BDONOFF)
                Logger.i("打开北斗")
            },3000)
        }
        0x07->{//手动自动
            AUTO=data[3].toInt()
            pm.putInt("AUTO",AUTO)
            Log.i("AUTO=",AUTO.toString())
        }
        0x08->{//北斗ID
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            BDID = HexFormatUtils.Byte2Int(byte_data)
            Logger.i("BDID="+BDID)
            pm.putInt("BDID",BDID)
        }
        0x0A->{//wifi 地址
            WIFISERVER =(data[3].toInt() and 0xff).toString()+"."+(data[4].toInt() and 0xff).toString()+"."+(data[5].toInt() and 0xff).toString()+"."+(data[6].toInt() and 0xff).toString()
            Logger.i("WIFISERVER="+WIFISERVER)
            pm.putString("WIFISERVER",WIFISERVER)
        }
        0x0B->{//wifi 端口
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            WIFISERVER_PORT = HexFormatUtils.Byte2Int(byte_data).toString()
            Logger.i("WIFISERVER_PORT="+WIFISERVER_PORT)
            pm.putString("WIFISERVER_PORT",WIFISERVER_PORT)
        }
        0x0C->{//终端ID
            var  byte_data = ByteArray(4)
            byte_data[0]=data[3]
            byte_data[1]=data[4]
            byte_data[2]=data[5]
            byte_data[3]=data[6]
            CLIENTID = HexFormatUtils.Byte2Int(byte_data)
            Logger.i("CLIENTID="+CLIENTID)
            pm.putInt("CLIENTID",CLIENTID)
        }
        0x0E->{//加密
            MIYAO = data[3].toInt()
            Logger.i("MIYAO="+MIYAO)
            pm.putInt("MIYAO",MIYAO)
//            var  byte_data = ByteArray(4)
//            byte_data[0]=data[4]
//            byte_data[1]=data[5]
//            byte_data[2]=data[6]
//            byte_data[3]=data[7]
//            MIYAOTYPE = HexFormatUtils.Byte2Int(byte_data)
            MIYAOTYPE =data[7].toInt()
            Logger.i("MIYAOTYPE="+MIYAOTYPE)
            pm.putInt("MIYAOTYPE",MIYAOTYPE)
        }
        0x10->{//打开4G
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x03
            sendDataCommandByUDP(byte_data)
            LTEMODEL=1
            pm.putInt("LTEMODEL",LTEMODEL)
            Logger.i("打开4G")
            handler.postDelayed(Runnable {
                Logger.i("打开串口")
                serialPortService!!.initSerialPort()
                init4G()
            },15000)
        }
        0x11->{//关闭4G
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x04
            sendDataCommandByUDP(byte_data)
            LTEMODEL=0
            pm.putInt("LTEMODEL",LTEMODEL)
            Logger.i("关闭4G")
            serialPortService!!.stopSerial()
            rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
            rssi=0
        }
        0x12->{//打开数据
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x05
            sendDataCommandByUDP(byte_data)
            var command ="AT+QNETDEVCTL=1,1,1;\r\n"
            App.commandSerialPort.add(command)
            LTEDATA=1
            pm.putInt("LTEDATA",LTEDATA)
            Logger.i("打开数据")
        }
        0x13->{//关闭数据
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x06
            sendDataCommandByUDP(byte_data)
            var command ="AT+QNETDEVCTL=0,1,1;\r\n"
            App.commandSerialPort.add(command)
            LTEDATA=0
            pm.putInt("LTEDATA",LTEDATA)
            Logger.i("关闭数据")
        }
        0x14->{//打开北斗
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x07
            sendDataCommandByUDP(byte_data)
            BDONOFF=1
            pm.putInt("BDONOFF",BDONOFF)
            Logger.i("打开北斗")
        }
        0x15->{//关闭北斗
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x08
            sendDataCommandByUDP(byte_data)
            BDONOFF=0
            pm.putInt("BDONOFF",BDONOFF)
            Logger.i("关闭北斗")
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
            bdp="00"
        }
        0x16->{//MQTT username
           var datares = ByteArray(data[2].toInt())
            System.arraycopy(data, 3, datares, 0, datares.size)
            Logger.i("MQTT username="+ String(datares))
            pm.putString("MQTT_USERNAME",String(datares))
        }
        0x17->{//MQTT pwd
            var datares = ByteArray(data[2].toInt())
            System.arraycopy(data, 3, datares, 0, datares.size)
            Logger.i("MQTT pwd="+ String(datares))
            pm.putString("MQTT_PWD",String(datares))
            unbindService(connMQTT)
            initMQTTservice()
        }
        0x18->{//MQTT CLIENTID
            var datares = ByteArray(data[2].toInt())
            System.arraycopy(data, 3, datares, 0, datares.size)
            Logger.i("MQTT CLIENTID="+ String(datares))
            pm.putString("MQTT_CLIENTID",String(datares))
            handler.postDelayed(resetMQTT
                    ,2000)

        }
        0x19->{//MQTT SUBSCRIBE
        var datares = ByteArray(data[2].toInt())
        System.arraycopy(data, 3, datares, 0, datares.size)
        Logger.i("MQTT SUBSCRIBE="+ String(datares))
        pm.putString("MQTT_SUBSCRIBE",String(datares))
           handler.removeCallbacks(resetMQTT)
            handler.postDelayed(resetMQTT
                    ,2000)
         }
        0x1A->{//MQTT TOPIC
            var datares = ByteArray(data[2].toInt())
            System.arraycopy(data, 3, datares, 0, datares.size)
            Logger.i("MQTT TOPIC="+ String(datares))
            pm.putString("MQTT_TOPIC",String(datares))
            pushtopic = String(datares)
        }
        0x1B->{//MQTT FLAG
            pm.putString("MQTT_FLAG","0")
            mqtt_flag ="0"
        }
        0x1C->{//MQTT FLAG
            pm.putString("MQTT_FLAG","1")
            mqtt_flag ="1"
        }
        0x1D->{
            //关机
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x0D
            sendDataCommandByUDP(byte_data)
        }
        0x1E->{
            handler.sendEmptyMessage(125)
            //恢复出厂
            var intent = Intent("android.intent.action.FACTORY_RESET")
            intent.setPackage("android")
            intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            intent.putExtra("android.intent.extra.REASON", "MasterClearConfirm")
            intent.putExtra("android.intent.extra.WIPE_EXTERNAL_STORAGE", true)
            intent.putExtra("com.android.internal.intent.extra.WIPE_ESIMS", false)
            sendBroadcast(intent)

        }
        0x1F->{
            //删除密钥
            App.MIYAOINDEX.clear()
            var file = File("/data/zxy/rand_outtest1.dat")
            if(file.exists()){
                file.delete()
            }
        }
        0x20->{
            //restart MQTT
            handler.postDelayed(resetMQTT
                    ,2000)

        }
    }

}
    var onmsg = object : OnmsgListener {
        override fun onReceive(data: String) {

        }

        override fun onReceiveByte(data: ByteArray) {
            if(data[0]==0x88.toByte()){
                //查询
                Logger.i("查询=="+HexFormatUtils.formatHexString(data))
                setDatatoSocket()
            }
           if(data[0]==0x80.toByte()){
               checkSettingMsgData(data)
               //返回结果
               setBackData(data[1],0x00.toByte())
               //发送更新
               Log.i("LoadData","ACTION_SETTING_MSG_REFRESH")
               sendBroadcast(Intent(Constant.ACTION_SETTING_MSG_REFRESH))
           }
//            runOnUiThread {
//                get_data.text = HexFormatUtils.formatHexString(data)
//            }

        }

    }
    private fun setBackData(cmd:Byte,res:Byte){
        var  byte_data = ByteArray(9)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x81.toByte()
        byte_data[3]=cmd
        byte_data[4]=0x01
        byte_data[5]=res
        byte_data[6]=(byte_data[2]+byte_data[3]+byte_data[4]+byte_data[5]).toByte()
        byte_data[7]=0x7E.toByte()
        byte_data[8]=0x7E.toByte()
        socketService!!.sendData(byte_data)
    }
    private fun setDatatoSocket(){

        var  byte_data = ByteArray(49)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x88.toByte()
        //4g频率
        var datas = HexFormatUtils.IntToByte(LTEPW)
        byte_data[3]=datas[0]
        byte_data[4]=datas[1]
        byte_data[5]=datas[2]
        byte_data[6]=datas[3]
        //北三频率
        var datasbd = HexFormatUtils.IntToByte(BDPW)
        byte_data[7]=datasbd[0]
        byte_data[8]=datasbd[1]
        byte_data[9]=datasbd[2]
        byte_data[10]=datasbd[3]
        //wifi频率
        var dataswifi = HexFormatUtils.IntToByte(WIFIPW)
        byte_data[11]=dataswifi[0]
        byte_data[12]=dataswifi[1]
        byte_data[13]=dataswifi[2]
        byte_data[14]=dataswifi[3]
        //4g地址
        var ips = LTESERVER.split(".")
        byte_data[15]=Integer.parseInt(ips[0]).toByte()
        byte_data[16]=Integer.parseInt(ips[1]).toByte()
        byte_data[17]=Integer.parseInt(ips[2]).toByte()
        byte_data[18]=Integer.parseInt(ips[3]).toByte()
        //4G端口
        var datas4gport = HexFormatUtils.IntToByte(LTESERVER_PORT)
        byte_data[19]=datas4gport[0]
        byte_data[20]=datas4gport[1]
        byte_data[21]=datas4gport[2]
        byte_data[22]=datas4gport[3]
        //wifi地址
        var ipswifi = WIFISERVER.split(".")
        byte_data[23]=Integer.parseInt(ipswifi[0]).toByte()
        byte_data[24]=Integer.parseInt(ipswifi[1]).toByte()
        byte_data[25]=Integer.parseInt(ipswifi[2]).toByte()
        byte_data[26]=Integer.parseInt(ipswifi[3]).toByte()
        //wifiport
        var dataswifiport = HexFormatUtils.IntToByte(Integer.parseInt(WIFISERVER_PORT))
        byte_data[27]=dataswifiport[0]
        byte_data[28]=dataswifiport[1]
        byte_data[29]=dataswifiport[2]
        byte_data[30]=dataswifiport[3]
        byte_data[31]=QUYU.toByte()
        byte_data[32]=AUTO.toByte()
        //北斗id
        var datasbdid = HexFormatUtils.IntToByte(BDID)
        byte_data[33]=datasbdid[0]
        byte_data[34]=datasbdid[1]
        byte_data[35]=datasbdid[2]
        byte_data[36]=datasbdid[3]
        //终端id
        var datasbdclient = HexFormatUtils.IntToByte(CLIENTID)
        byte_data[37]=datasbdclient[0]
        byte_data[38]=datasbdclient[1]
        byte_data[39]=datasbdclient[2]
        byte_data[40]=datasbdclient[3]
        //加密
        byte_data[41]=MIYAO.toByte()
        byte_data[42]=(MIYAOTYPE+1).toByte()
        byte_data[43]=LTEMODEL.toByte()
        byte_data[44]=LTEDATA.toByte()
        byte_data[45]=BDONOFF.toByte()
        byte_data[46]=BDONOFF.toByte()
        byte_data[46]=pm.getInt("QUYUAUTO").toByte()
        byte_data[47]=0x7E.toByte()
        byte_data[48]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //username
        var username = pm.getPackage("MQTT_USERNAME").toByteArray()
          byte_data = ByteArray(6+username.size)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x89.toByte()
        byte_data[3]=username.size.toByte()
        System.arraycopy(username, 0, byte_data, 4, username.size)
        byte_data[byte_data.size-2]=0x7E.toByte()
        byte_data[byte_data.size-1]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //pwd
        var pwd = pm.getPackage("MQTT_PWD").toByteArray()
        byte_data = ByteArray(6+pwd.size)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8A.toByte()
        byte_data[3]=pwd.size.toByte()
        System.arraycopy(pwd, 0, byte_data, 4, pwd.size)
        byte_data[byte_data.size-2]=0x7E.toByte()
        byte_data[byte_data.size-1]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //clientid
        var clientid = pm.getPackage("MQTT_CLIENTID").toByteArray()
        byte_data = ByteArray(6+clientid.size)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8B.toByte()
        byte_data[3]=clientid.size.toByte()
        System.arraycopy(clientid, 0, byte_data, 4, clientid.size)
        byte_data[byte_data.size-2]=0x7E.toByte()
        byte_data[byte_data.size-1]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //subscribe
        var subscribe =pm.getPackage("MQTT_SUBSCRIBE").toByteArray()
        byte_data = ByteArray(6+subscribe.size)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8C.toByte()
        byte_data[3]=subscribe.size.toByte()
        System.arraycopy(subscribe, 0, byte_data, 4, subscribe.size)
        byte_data[byte_data.size-2]=0x7E.toByte()
        byte_data[byte_data.size-1]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //pushtopic
        var pushtopic = pm.getPackage("MQTT_TOPIC").toByteArray()
        byte_data = ByteArray(6+pushtopic.size)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8D.toByte()
        byte_data[3]=pushtopic.size.toByte()
        System.arraycopy(pushtopic, 0, byte_data, 4, pushtopic.size)
        byte_data[byte_data.size-2]=0x7E.toByte()
        byte_data[byte_data.size-1]=0x7E.toByte()
        socketService!!.sendData(byte_data)

        //mqtt_flag
        byte_data = ByteArray(6)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8E.toByte()
        if(mqtt_flag.equals("0")) {
            byte_data[3] = 0x00
        }else{
            byte_data[3] = 0x01
        }
        byte_data[4]=0x7E.toByte()
        byte_data[5]=0x7E.toByte()
        socketService!!.sendData(byte_data)
        //state

        byte_data = ByteArray(18)
        byte_data[0]=0x7F.toByte()
        byte_data[1]=0x7F.toByte()
        byte_data[2]=0x8F.toByte()
        //电量
        var bat = bm!!.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        byte_data[3]= bat.toByte()
        //4G 通道
        if (rssi==0||rssi==99) {
            byte_data[4] = 0x00
        } else {
            byte_data[4] = 0x01
        }
        //北斗通道
        if(bdp.equals("00")||bdp.equals("0")) {
            byte_data[5] = 0x00
        } else {
            byte_data[5]= 0x01
        }
        if(bdpWORLD.equals("00")||bdpWORLD.equals("0")) {
            byte_data[6] = 0x00
        } else {
            byte_data[6]= 0x01
        }
        var ddl = HexFormatUtils.longToBytes((lat*1000000).toLong())
        byte_data[7]=ddl[0]
        byte_data[8]=ddl[1]
        byte_data[9]=ddl[2]
        byte_data[10]=ddl[3]
        ddl = HexFormatUtils.longToBytes((lng*1000000).toLong())
        byte_data[11]=ddl[0]
        byte_data[12]=ddl[1]
        byte_data[13]=ddl[2]
        byte_data[14]=ddl[3]
        if(App.MQTT_STATE) {
            byte_data[15] =0x01
        }else{
            byte_data[15] =0x00
        }
        byte_data[16]=0x7E.toByte()
        byte_data[17]=0x7E.toByte()
        socketService!!.sendData(byte_data)
    }

    override fun onResume() {
        super.onResume()
        hidbd = pm.getBoolean("HIDDENBD")
        if(hidbd){
            setting.visibility = View.INVISIBLE
            bdmsg.visibility = View.INVISIBLE
            bdstate_v.visibility = View.INVISIBLE
        }else{
            setting.visibility = View.VISIBLE
            bdmsg.visibility = View.VISIBLE
            bdstate_v.visibility = View.VISIBLE
        }
    }
    private fun init() {
        pm = PreferenceManager.getInstance(this@MainActivity)
        pm.putInt("LTEMODEL",1)
        pm.putInt("BDONOFF",1)
        pm.putInt("LTEDATA",1)
        hidbd = pm.getBoolean("HIDDENBD")
        if(hidbd){
            setting.visibility = View.INVISIBLE
            bdmsg.visibility = View.INVISIBLE
            bdstate_v.visibility = View.INVISIBLE

        }
        initdata()
        bm= getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        initSerialPortService()
        initMQTTservice()
        dbutil= DataUtil()
        Connect.onBrodacastReceiver();
        initSocketService()
//        App.serverInt = Intent(App.context, SocketService::class.java)
//        SocketService.onmsg=onmsg
//        App.startServer()
        phone.setOnClickListener {
//            Integer.parseInt("sss")
           startActivity(Intent(this@MainActivity,PhoneActiviy::class.java))
//            unbindService(connMQTT)
//            initMQTTservice()
        }
//        message.setOnClickListener {
//            Logger.i("----------------------message")
//            startActivity(Intent(this@MainActivity,MsgActivity::class.java))
//        }
        message.setOnTouchListener { view, motionEvent ->

            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------message1")
                startActivity(Intent(this@MainActivity,MsgActivity::class.java))
            }
           true
        }
        setting.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------setting1")
               // startActivityForResult(Intent(this@MainActivity,SettingsTabActivity::class.java),50)
                var intent =Intent(this@MainActivity,SettingsTabActivity::class.java)
                intent.putExtra("lat",lat)
                intent.putExtra("lng",lng)
                startActivity(intent)
            }
            true
        }
        bdmsg.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------bdmsg1")
                startActivity(Intent(this@MainActivity,BDMsgActivity::class.java))
            }
            true
        }
        apps.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------apps1")
                startActivity(Intent(this@MainActivity,AppListActivity::class.java))
            }
            true
        }
        bdstate_v.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------bdstate_v")
                showPoupmenu(main_root,bdStates)
            }
            true

        }
        pic_audio.setOnTouchListener { view, motionEvent ->
            if (motionEvent.action==MotionEvent.ACTION_UP){
                Logger.i("----------------------pic_audio")
                startActivityForResult(Intent(this@MainActivity,UploadActivity::class.java),100)
                var  byte_data = ByteArray(3)
                byte_data[0]=0x01
                byte_data[1]=0x02
                byte_data[2]=0x09
                sendDataCommandByUDP(byte_data)
                //BDONOFF=0
                Logger.i("切换mic 录音")
            }
            true

        }
//        setting.setOnClickListener {
//            startActivityForResult(Intent(this@MainActivity,SettingsActivity::class.java),50)
//        }
//        bdmsg.setOnClickListener {
//            startActivityForResult(Intent(this@MainActivity,BDMsgActivity::class.java),50)
//        }
//        apps.setOnClickListener {
//            startActivityForResult(Intent(this@MainActivity,AppListActivity::class.java),50)
//        }
        timmerToSend()
        timmerToSendS0()
        initUDP()
        //信号浮窗
        initfloatView()
//        initfloatViewBD()
    }



    private fun  initdata(){
        pushtopic = pm.getPackage("MQTT_TOPIC")
        if(pushtopic.equals("null")){
            pushtopic=Constant.pushtopic
            pm.putString("MQTT_TOPIC",pushtopic)
        }
        mqtt_flag =pm.getPackage("MQTT_FLAG")
        if(mqtt_flag.equals("null")){
            mqtt_flag="0"
            pm.putString("MQTT_FLAG",mqtt_flag)
            blockSize ="1"
            pm.putString("blockSize",blockSize)
        }
        JINGMO = pm.getInt("JINGMO")
        LTEPW = pm.getInt("LTEPW")
        BDPW = pm.getInt("BDPW")
        WIFIPW=pm.getInt("WIFIPW2")
        LTESERVER=pm.getPackage("LTESERVER")
        if(LTESERVER.equals("null")){
            LTESERVER = "59.110.125.231"
            pm.putString("LTESERVER",LTESERVER)
        }
        LTESERVER_PORT = pm.getInt("LTESERVER_PORT")

        WIFISERVER = pm.getPackage("WIFISERVER")
        if(WIFISERVER.equals("null")){
            WIFISERVER = "59.110.125.231"
            pm.putString("WIFISERVER",WIFISERVER)
        }
        WIFISERVER_PORT = pm.getPackage("WIFISERVER_PORT")
        if(WIFISERVER_PORT.equals("null")){
            WIFISERVER_PORT = "1883"
            pm.putString("WIFISERVER_PORT",WIFISERVER_PORT)
        }
        QUYU = pm.getInt("QUYU")
        if(QUYU==10){
            QUYU=2
            pm.putInt("QUYU",QUYU)
        }
        AUTO = pm.getInt("AUTO")
        BDID =  pm.getInt("BDID")
        CLIENTID = pm.getInt("CLIENTID")
        MIYAO = pm.getIntMIYAO("MIYAO")
        MIYAOTYPE = pm.getIntMIYAO("MIYAOTYPE")
        if(MIYAOTYPE>App.MIYAOINDEX.size-1){
            MIYAOTYPE=0
        }
        //报文号
        App.BDPACKINDEX =pm.getIntBDPACKINDEX("BDPACKINDEX")
        App.MQTTPACKINDEX =pm.getIntBDPACKINDEX("MQTTPACKINDEX")
        Logger.i("MIYAOTYPE=="+MIYAOTYPE)
        LTEMODEL=pm.getInt("LTEMODEL")
        LTEDATA = pm.getInt("LTEDATA")
        BDONOFF=pm.getInt("BDONOFF")
    }
    private fun checkOnOff(){
        if(LTEMODEL==1){//打开4G
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x03
            sendDataCommandByUDP(byte_data)
            LTEMODEL=1
            pm.putInt("LTEMODEL",LTEMODEL)
            Logger.i("打开4G")
        }
       else{//关闭4G
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x04
            sendDataCommandByUDP(byte_data)
            LTEMODEL=0
            pm.putInt("LTEMODEL",LTEMODEL)
            Logger.i("关闭4G")
        }
        if(LTEDATA==1){//打开数据
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x05
            sendDataCommandByUDP(byte_data)
            var command ="AT+QNETDEVCTL=1,1,1;\r\n"
            App.commandSerialPort.add(command)
            LTEDATA=1
            pm.putInt("LTEDATA",LTEDATA)
            Logger.i("打开数据")
        }
        else{//关闭数据
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x06
            sendDataCommandByUDP(byte_data)
            var command ="AT+QNETDEVCTL=0,1,1;\r\n"
            App.commandSerialPort.add(command)
            LTEDATA=0
            pm.putInt("LTEDATA",LTEDATA)
            Logger.i("关闭数据")
        }
       if(BDONOFF==1){//打开北斗
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x07
            sendDataCommandByUDP(byte_data)
            BDONOFF=1
           pm.putInt("BDONOFF",BDONOFF)
            Logger.i("打开北斗")
        }
        else{//关闭北斗
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x08
            sendDataCommandByUDP(byte_data)
            BDONOFF=0
           pm.putInt("BDONOFF",BDONOFF)
            Logger.i("关闭北斗")
        }
    }
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {

        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == 50) {
           //设置完成
            Logger.i("----------------------设置完成")
            initdata()
            checkOnOff()
            stopPool()
            initUDP()
        }else if (resultCode == Activity.RESULT_OK && requestCode == 100) {
                //设置完成
            Logger.i("切换mic 系统")
            var  byte_data = ByteArray(3)
            byte_data[0]=0x01
            byte_data[1]=0x02
            byte_data[2]=0x0A
            sendDataCommandByUDP(byte_data)
            }

    }
    lateinit var rissIm:ImageView
    lateinit var rissBd:ImageView
    lateinit var rissBdW:ImageView
    lateinit var batt:BattaryView
    private fun initfloatView() {
        EasyFloat.with(App.context)
            .setShowPattern(ShowPattern.FOREGROUND)
            .setSidePattern(SidePattern.RESULT_SIDE)
            .setDragEnable(false)
            .setGravity(Gravity.END or Gravity.TOP,-30,10)
            .setTag("MAIN")
            .registerCallback {  }
            .setLayout(R.layout.float_switch, OnInvokeView {
                rissIm =it.findViewById<ImageView>(R.id.main_switch)
                rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                rissBd =it.findViewById<ImageView>(R.id.main_switch_bd)
                rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                rissBdW =it.findViewById<ImageView>(R.id.main_switch_bdW)
                rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                batt = it.findViewById<BattaryView>(R.id.main_switch_br)
            })
            .show()
    }
//    private fun initfloatViewBD() {
//        EasyFloat.with(App.context)
//            .setShowPattern(ShowPattern.FOREGROUND)
//            .setSidePattern(SidePattern.RESULT_SIDE)
//            .setGravity(Gravity.END or Gravity.TOP,-160,10)
//            .setTag("MAINBD")
//            .setDragEnable(false)
//            .registerCallback {  }
//            .setLayout(R.layout.float_switch_bd, OnInvokeView {
//                rissBd =it.findViewById<ImageView>(R.id.main_switch_bd)
//                rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
//            })
//            .show()
//    }
    /***********MQTT****************/
    private fun initMQTTservice() {
        var intent = Intent(this@MainActivity, MQTTService::class.java)
        bindService(intent, connMQTT, Context.BIND_AUTO_CREATE)
    }

    var mqttcall: AllInterface.MqttCallBack = object : AllInterface.MqttCallBack {
        override fun onMqttMsgBytes(msg: ByteArray) {
            var msghex = HexFormatUtils.hexStringToBytes(String(msg))
            Log.i("onMqttMsgBytes",HexFormatUtils.encodeHexStr(msghex))
            if(msghex.size<10){
                return
            }
            var jiami = msghex[3].toInt()
            var miyaoindex = msghex[7].toInt()-1
            var decdata = ByteArray(msghex.size-8)
            System.arraycopy(msghex, 8, decdata, 0, decdata.size)
            if(jiami==1){
                //解密
                var rand_dat = "/data/zxy/rand_outtest1.dat"
                Log.i("jiemisource", HexFormatUtils.encodeHexStr(decdata))
                decdata = JniUtils.dec_data(rand_dat, decdata, decdata.size, String(App.MIYAOINDEX.get(miyaoindex)))
                Log.i("jiemi", HexFormatUtils.encodeHexStr(decdata))
            }

            if(msghex[0]==0xA4.toByte()&&msghex[1]==0x00.toByte()){
                if(msghex[2]==0xAC.toByte()){
                    //自毁设置
                    Logger.i("0xAC自毁设置")

                    if(String(decdata).equals("\$CCZHS,0*5D")){
                        Logger.i("执行0xAC自毁设置")
                        Log.i("A4A400A6", "自毁设置")
                        var intent = Intent("android.intent.action.FACTORY_RESET")
                        intent.setPackage("android")
                        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                        intent.putExtra("android.intent.extra.REASON", "MasterClearConfirm")
                        intent.putExtra("android.intent.extra.WIPE_EXTERNAL_STORAGE", true)
                        intent.putExtra("com.android.internal.intent.extra.WIPE_ESIMS", false)
                        sendBroadcast(intent)
                    }
                }else if(msghex[2]==0xAD.toByte()){
                    //设置上报频度
                    Logger.i("0xAD设置上报频度")

                    BDPW = decdata[0].toInt();
                    LTEPW=decdata[1].toInt();
                    pm.putInt("BDPW",decdata[0].toInt())
                    pm.putInt("LTEPW",decdata[1].toInt())
                    mqtt_flag =decdata[2].toInt().toString()
                    pm.putString("MQTT_FLAG",mqtt_flag)
                    //blockSize
                    blockSize = decdata[3].toInt().toString()
                    pm.putString("blockSize",blockSize)
                    Log.i("onMqttMsgBytes","0xAD设置上报频度 BDPW="+BDPW+"/LTEPW="+LTEPW+"/MQTT_FLAG="+mqtt_flag+"/blockSize="+blockSize)
                    //重启4G 服务
                    stopPool()
                    initUDP()
                }else if(msghex[2].toInt()==0xAB) {//文件

                }
            }

        }

        override fun onMqttMsgString(msg: String?) {
            Logger.i("----------------------onMqttMsgString="+msg)
        }


    }
    private val connMQTT = object : ServiceConnection {

        override fun onServiceDisconnected(name: ComponentName) {
            //断开服务处理
            Logger.i("----------------------onMQTTServiceDisconnected")
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val binder = service as MQTTService.MyBinder
            mqttService = binder.get()
            mqttService!!.setCallBack(mqttcall)
            mqttService!!.connect(this@MainActivity)

            Logger.i("----------------------onMQTTServiceConnected")
        }
    }
    /***********socket****************/
    private val connsocket = object : ServiceConnection {

        override fun onServiceDisconnected(name: ComponentName) {
            //断开服务处理
            Logger.i("----------------------onServiceDisconnected")
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val binder = service as SocketService.MyBinder
            socketService = binder.get()
            socketService!!.setCallBack(onmsg)
            socketService!!.initServerSocket()
            Logger.i("----------------------onServiceConnected")
        }
    }
    private fun initSocketService(){
        var intent = Intent(this@MainActivity, SocketService::class.java)
        bindService(intent, connsocket, Context.BIND_AUTO_CREATE)
    }
    /***********串口****************/
    private fun initSerialPortService() {
        var intent = Intent(this@MainActivity, SerialPortService::class.java)
        bindService(intent, conn, Context.BIND_AUTO_CREATE)
        intent = Intent(this@MainActivity, SerialPortServiceTTYS2::class.java)
        bindService(intent, connTTYS2, Context.BIND_AUTO_CREATE)
        intent = Intent(this@MainActivity, SerialPortServiceTTYS0::class.java)
        bindService(intent, connTTYS0, Context.BIND_AUTO_CREATE)
    }
    private val conn = object : ServiceConnection {

        override fun onServiceDisconnected(name: ComponentName) {
            //断开服务处理
            Logger.i("----------------------onServiceDisconnected")
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val binder = service as SerialPortService.MyBinder
            serialPortService = binder.get()
            serialPortService!!.setCallBack(call)
            serialPortService!!.initSerialPort()
           init4G()
            Logger.i("----------------------onServiceConnected")
        }
    }
    private val connTTYS0 = object : ServiceConnection {

        override fun onServiceDisconnected(name: ComponentName) {
            //断开服务处理
            Logger.i("----------------------onServiceTTYS0Disconnected")
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val binder = service as SerialPortServiceTTYS0.MyBinder
            serialPortServiceTTYS0 = binder.get()
            serialPortServiceTTYS0!!.setCallBack(callTTYS0)
            serialPortServiceTTYS0!!.initSerialPort()

            Logger.i("----------------------onServiceTTYS0Connected")

        }
    }

    private val connTTYS2 = object : ServiceConnection {

        override fun onServiceDisconnected(name: ComponentName) {
            //断开服务处理
            Logger.i("----------------------onServiceTTYS2Disconnected")
        }

        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val binder = service as SerialPortServiceTTYS2.MyBinder
            serialPortServiceTTYS2 = binder.get()
            serialPortServiceTTYS2!!.setCallBack(callTTYS2)
            serialPortServiceTTYS2!!.initSerialPort()

            Logger.i("----------------------onServiceTTYS2Connected")
        }
    }
    var UDPData:MutableList<String> = ArrayList()
    fun setUdpData(s:String){
        //$GNRMC,080758.00,A,2306.01961,N,11318.98277,E,0.143,,150824,,,A,V*1B
        //$GNGGA,080758.00,2306.01961,N,11318.98277,E,1,11,2.29,34.1,M,-5.3,M,,*65
        var datas = s.split(",")
//        Log.i("callTTYS2","纬度："+datas[3])
//        Log.i("callTTYS2","纬度1："+datas[4])
//        Log.i("callTTYS2","经度："+datas[5])
//        Log.i("callTTYS2","经度1："+datas[6])
//        Log.i("callTTYS2","地面速度："+datas[7])
//        Log.i("callTTYS2","航向："+datas[8])
        if(datas.size<7){
            return
        }
        if(datas[3].length>1&&datas[4].length==1&&datas[5].length>1&&datas[6].length==1&&datas[7].length>1) {
            UDPData.clear()
            UDPData.add(datas[3])//纬度
            UDPData.add(datas[4])
            UDPData.add(datas[5])//经度
            UDPData.add(datas[6])
            UDPData.add(datas[7])//地面速度
            Logger.i("速度============" + datas[7])
            UDPData.add(datas[8])//航向

            if (UDPData[5].length < 1) {
                UDPData[5] = "0.0"
            }
            Logger.i("----" + UDPData[5])
            UDPData.add("34.1")//高度
        }
    }
    var rssi =0//4G信号
    var bdp = "00"
    var bdpWORLD = "00"
    private  fun setBdRssi(){
        if (!TextUtils.isDigitsOnly(bdp)){
            return
        }
        var rssi = bdp.toInt()
                Logger.i("bdrssi"+rssi)
        if (rssi==0){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
        }
        else if (rssi>0&&rssi<2){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_0_ex))
        }else if (rssi>=2&&rssi<3){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_1_ex))
        }else if (rssi>=3&&rssi<4){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_2_ex))
        }else if (rssi>=4&&rssi<5){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_3_ex))
        }else if (rssi>=5){
            rissBd.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_4_ex))
        }
    }
    //全球信号
    private  fun setBdWORLDRssi(){
        if (!TextUtils.isDigitsOnly(bdpWORLD)){
            return
        }
        var rssi = bdpWORLD.toInt()
        Logger.i("bdrssi"+rssi)
        if (rssi==0){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
        }
        else if (rssi>0&&rssi<2){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_0_ex))
        }else if (rssi>=2&&rssi<3){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_1_ex))
        }else if (rssi>=3&&rssi<4){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_2_ex))
        }else if (rssi>=4&&rssi<5){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_3_ex))
        }else if (rssi>=5){
            rissBdW.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_4_ex))
        }
    }
//    private var dataMsg = ByteArray(4096)//数据
    private var currentIndex = 0
    private var bdStates=BDStates()

    private var currentSum = 0 //当前数据总包
    private var currentID =""//当前长报文phone
    private var getTime =""//时间
    private var getCode =""//编码方式
    private var CPWD=0x00.toByte()//加密与否 1加密 0 不加密
    private var CPWDINDEX=0//加密密钥
    private var getBDMSGNUM =0.toByte()//报文序号
    var dataMap = HashMap<Int, ByteArray>()


    var callTTYS0: AllInterface.SerialPortCallBack = object : AllInterface.SerialPortCallBack {
        override fun onSerialPortMsgString(msg: String) {
            Logger.i("TTYS0-data="+msg)
            if(msg.startsWith("'$'BDPWI")||msg.contains("BDPWI")){//波束
                var arrgs = msg.split(",")
                if(arrgs.size>=5) {
                    if (!bdp.equals(arrgs[3])){
                        bdp = arrgs[3]
                        handler.sendEmptyMessage(130)
                    }
                }else{
                    bdp = "0"
                    handler.sendEmptyMessage(130)
                }
                if (bdStates!=null&&bdStates.par1!=null&&bdStates.par1.length>0){

                }else{
                    handler.sendEmptyMessage(119)
                }
            }
            if(msg.startsWith("'$'BDCOV")||msg.contains("BDCOV")){//全球波束
                var arrgs = msg.split(",")
                if(arrgs.size>=5) {
                    if (!bdpWORLD.equals(arrgs[3])){
                        bdpWORLD = arrgs[3]
                        handler.sendEmptyMessage(133)
                    }
                }else{
                    bdpWORLD = "0"
                    handler.sendEmptyMessage(133)
                }
                if (bdStates!=null&&bdStates.par1!=null&&bdStates.par1.length>0){

                }else{
                    handler.sendEmptyMessage(119)
                }
            }
            else if(msg.startsWith("'$'BDICP")||msg.contains("BDICP")){//状态
                //$BDICP,15880534,15880534,1,3,0,E,3,Y,1,0,0,3,1,60,2,0,0,0,0,1,0,0,0*6B
                var args = msg.split(",")
                 bdStates = BDStates(args[1],args[2],args[3],args[4],args[5],args[6],args[7],args[8],args[9],args[10],args[11],args[12],args[13],args[14],args[15],args[16],args[17],args[18],args[19],args[20],args[21])
                handler.sendEmptyMessageDelayed(120,2000)
                when(bdStates.getPar15()){
                    "1"->App.BDDATAPACKLENGTH=86
                    "2"->App.BDDATAPACKLENGTH=229
                    "3"->App.BDDATAPACKLENGTH=485
                    "4"->App.BDDATAPACKLENGTH=997
                    "5"->App.BDDATAPACKLENGTH=1750
                }
                if(!bdStates.par19.equals("0")){
                    App.ISSUPPORT=true
                }

            }
            else if(msg.startsWith("'$'BDFKI")||msg.contains("BDFKI")){//发送返回
                if(msg.contains(",N,")){
                    handler.sendEmptyMessage(121)
                    //Toast.makeText(this@MainActivity,"发送失败",Toast.LENGTH_SHORT).show()
                }else if (msg.contains(",Y,")){
                    handler.sendEmptyMessage(122)
                    //短信发送成功
                    var intentmsg = Intent(Constant.ACTION_BDMSG)
                    intentmsg.putExtra(Constant.ACTION_BDMSG_EXT,0)//已发送
                    sendBroadcast(intentmsg)
                    //Toast.makeText(this@MainActivity,"已发送",Toast.LENGTH_SHORT).show()
                }
            }
            else if(msg.startsWith("'$'BDTCI")||msg.contains("BDTCI")) {//接收

                var argsmsg = msg.split(",")
                Logger.i("BDTCI="+HexFormatUtils.formatHexString(msg.encodeToByteArray()))


                if(argsmsg.size==8) {
                    var phone = argsmsg[1]
                    var time = argsmsg[4]
                    var txt = argsmsg[7]//内容
                    var code = argsmsg[5]
                    if(txt.startsWith("A400A2")){//接收长报文分包
                        Logger.i("BDTCIHEXTXT="+txt)
                        var hextxt = HexFormatUtils.hexStringToBytes(txt)
                        var isPWD = hextxt[3]//是否加密
                        var count = hextxt[10]//总包数
                        getBDMSGNUM =hextxt[9]//报文序号
                        CPWDINDEX = hextxt[7].toInt()-1
                        var currnetPack = hextxt[11]//当前包序
                        var packLength = HexFormatUtils.Bytetoint(hextxt[13],hextxt[14])//数据长度
                        Logger.i("isPWD="+isPWD+"/count="+count+"/currnetPack="+currnetPack+"/packLength="+packLength)
                        if((packLength+21)>hextxt.size){
                            //数据长度问题
                            Logger.i("lengthcheck error 数据长度大于包长 跳过此包!!!,总包长："+hextxt.size+"/当前内容包长:"+(packLength+21))
                            return
                        }
                        if(currentID.equals("")){//标记当前包
                            currentID = phone
                            currentSum= count.toInt()
                            getTime = time
                            getCode = code
                            CPWD= isPWD
                        }
                        if(currentID.equals(phone)) {
                            handler.removeCallbacks(runnableLost)
                            checkSount=0
                            var cdata = ByteArray(packLength)
                            if(currnetPack.toInt()==1){
                                System.arraycopy(hextxt, 21, cdata, 0, packLength)//copy data
                            }else{
                                System.arraycopy(hextxt, 20, cdata, 0, packLength)//copy data
                            }

                            dataMap.put(currnetPack.toInt(), cdata)
                            Logger.i("BDTCIdataMap保存包序="+currnetPack.toInt())

                            if(dataMap.size==count.toInt()){
                                //最后一包,判断整包是否完整
                                Logger.i("最后一包，开始组包")
                                handler.post(runnableLost)
                            }else{//两周期未收到数据，判断丢包
                                Logger.i("定时2周期检测丢包")
                                runCheck()
                            }
                        }
                    }else if(txt.startsWith("A400B2")){
                        handler.removeCallbacks(runnableLostSend)
                        //接收报文发送反馈
                        var hextxt = HexFormatUtils.hexStringToBytes(txt)
                        Logger.e("A4A400B2="+txt)
                        Logger.e("A4A400B2HEX="+hextxt)
                        var decdata = ByteArray(hextxt.size-8)
                        System.arraycopy(hextxt, 8, decdata, 0, decdata.size)
                        if(hextxt[3].toInt()==1) {
                            //解密
                            var rand_dat = "/data/zxy/rand_outtest1.dat"
                            Log.i("jiemisource", HexFormatUtils.encodeHexStr(decdata))
                            decdata = JniUtils.dec_data(rand_dat, decdata, decdata.size, String(App.MIYAOINDEX.get(hextxt[7].toInt()-1)))
                            Log.i("jiemi", HexFormatUtils.encodeHexStr(hextxt))
                        }
                        if(decdata[1].toInt()==0x00){
                            //上次发送完成，清除缓存
                            App.commandSerialPortS0Back.clear()
                            Logger.i("A4A400B2=收到未丢包回复，清空缓存!!")
                            handler.sendEmptyMessage(132)
                        }else{
                            //发送丢包数据
                            var sumLost = decdata[1].toInt()
                            Logger.i("A4A400B2=收到丢包回复，总丢包:"+sumLost+"!!!!!执行重新发送")
                            handler.sendEmptyMessage(131)
                            for (i in 0 until sumLost){
                                var lostIndex = decdata[1+i].toInt() //添加到发送
                                if(App.commandSerialPortS0Back!=null&&App.commandSerialPortS0Back.size>lostIndex) {
                                    App.commandSerialPortS0.add(App.commandSerialPortS0Back[lostIndex])
                                }
                            }
                        }
                    }
                    else if(txt.startsWith("A400A3")){
                        //设置静默
                        var hextxt = HexFormatUtils.hexStringToBytes(txt)
                        var decdata = ByteArray(hextxt.size-8)
                        System.arraycopy(hextxt, 8, decdata, 0, decdata.size)
                        if(hextxt[3].toInt()==1) {
                            //解密
                            var rand_dat = "/data/zxy/rand_outtest1.dat"
                            Log.i("jiemisource", HexFormatUtils.encodeHexStr(decdata))
                            decdata = JniUtils.dec_data(rand_dat, decdata, decdata.size, String(App.MIYAOINDEX.get(hextxt[7].toInt()-1)))
                            Log.i("jiemi", HexFormatUtils.encodeHexStr(hextxt))
                        }

                        //区域
                        if (bdStates.getPar17().equals("0")&&decdata[0].toInt()==0){
                                //静默
                            pm.putInt("JINGMO",decdata[0].toInt())
                        }
                        if (!bdStates.getPar17().equals("0")&&decdata[0].toInt()==1){
                            //静默
                            pm.putInt("JINGMO",decdata[0].toInt())
                        }
                    }
                    else if(txt.startsWith("A400A5")){
                        //设置上报频度
                        var hextxt = HexFormatUtils.hexStringToBytes(txt)
                        var decdata = ByteArray(hextxt.size-8)
                        System.arraycopy(hextxt, 8, decdata, 0, decdata.size)
                        if(hextxt[3].toInt()==1) {
                            //解密
                            var rand_dat = "/data/zxy/rand_outtest1.dat"
                            Log.i("jiemisource", HexFormatUtils.encodeHexStr(decdata))
                            decdata = JniUtils.dec_data(rand_dat, decdata, decdata.size, String(App.MIYAOINDEX.get(hextxt[7].toInt()-1)))
                            Log.i("jiemi", HexFormatUtils.encodeHexStr(decdata))
                        }
                        BDPW = decdata[0].toInt();
                        LTEPW=decdata[1].toInt();
                        pm.putInt("BDPW",decdata[0].toInt())
                        pm.putInt("LTEPW",decdata[1].toInt())
                        mqtt_flag =decdata[2].toInt().toString()
                        pm.putString("MQTT_FLAG",mqtt_flag)
                        //blockSize
                        blockSize = decdata[3].toInt().toString()
                        pm.putString("blockSize",blockSize)
                        //重启4G 服务
                        stopPool()
                        initUDP()
                        //回复
                        var packdataLong = ByteArray(10)
                        packdataLong[0]=0xA4.toByte()
                        packdataLong[1]=0x00
                        packdataLong[2]=0xB2.toByte()
                        //加密
                        packdataLong[4]=MIYAO.toByte()
                        //密钥
                        packdataLong[5]=0x00
                        packdataLong[6]=0x00
                        packdataLong[7]=0x00
                        packdataLong[8]=(MIYAOTYPE+1).toByte()
                        //内容
                        var packdata= ByteArray(1)
                        packdata[0] = 0x01//res
                        //加密
                        if (MIYAO==1){
                            val rand_dat = "/data/zxy/rand_outtest1.dat"
                            packdata = JniUtils.enc_data(rand_dat, packdata, packdata.size, String(App.MIYAOINDEX.get(MIYAOTYPE)))
                        }
                        System.arraycopy(packdata, 0, packdataLong, 9, packdata.size)
                        //组合包
                        var headstr = HexFormatUtils.encodeHexStr(packdataLong,false)//包头
                        var cmd = ("\$"+"CCTCQ,"+currentID+",2,1,3,")+headstr+ ",0"
                        var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                        var checkar = ByteArray(1)
                        checkar[0]=checksum
                        var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
                        App.commandSerialPortS0.add(cmdcheck)
                    }
                    else if(txt.startsWith("A400A6")){
                        Logger.i("BDTCI=A400A6")
                        Logger.i("BDTCI="+txt)
                        //自毁设置
                        var hextxt = HexFormatUtils.hexStringToBytes(txt)
                        Logger.i("BDTCI=hextxt="+HexFormatUtils.formatHexString(hextxt))
                        var decdata = ByteArray(hextxt.size-8-2)
                        System.arraycopy(hextxt, 8, decdata, 0, decdata.size)
                        Logger.i("BDTCI=decdata="+HexFormatUtils.formatHexString(decdata))
                        if(hextxt[3].toInt()==1) {
                            //解密
                            var rand_dat = "/data/zxy/rand_outtest1.dat"
                            Log.i("jiemisource", HexFormatUtils.encodeHexStr(decdata))
                            decdata = JniUtils.dec_data(rand_dat, decdata, decdata.size, String(App.MIYAOINDEX.get(hextxt[7].toInt()-1)))
                            Log.i("jiemi", HexFormatUtils.encodeHexStr(decdata))
                        }

                      var cmd = String(decdata)
                        Logger.i("BDTCI="+"cmd="+cmd)
                        if(cmd.equals("\$CCZHS,0*5D")){
                            //recovery
                            Log.i("A400A6", "自毁设置")
                            var intent = Intent("android.intent.action.FACTORY_RESET")
                            intent.setPackage("android")
                            intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                            intent.putExtra("android.intent.extra.REASON", "MasterClearConfirm")
                            intent.putExtra("android.intent.extra.WIPE_EXTERNAL_STORAGE", true)
                            intent.putExtra("com.android.internal.intent.extra.WIPE_ESIMS", false)
                            sendBroadcast(intent)
                        }
                    }

                }
            }

        }

        override fun onSerialPortMsg(msg: ByteArray) {
            //BDTCI 收到消息

        }
    }

    private var checkSount = 0
    private fun runCheck(){
        checkSount++
        if(checkSount>2){
            checkSount=0
            handler.removeCallbacks(runnableLost)
            //组合错误包
            lostPack.clear()
            SendRes()
        }else {
            handler.postDelayed(runnableLost, SENDS0_FW * 2 * 1000L)
        }
    }
    private var lostPack:MutableList<Int> = ArrayList()
    //判断北斗长包是否完整
    private fun CheckLongMsg(){
        lostPack.clear()
        for (i in 1 .. currentSum){
            var dataItem = dataMap.get(i)
            if (dataItem!=null&&dataItem.size>0){
            }else{
                lostPack.add(i)
            }
        }
    }
    private fun SendRes(){

        if(lostPack.size>0){
            Logger.e("丢包SendRes="+lostPack.size)
            //丢包
            var packdataLong = ByteArray(10+lostPack.size+5)
            if(MIYAO==1){
                packdataLong = ByteArray(10+lostPack.size+5+4)
            }
            packdataLong[0]=0xA4.toByte()
            packdataLong[1]=0x00
            packdataLong[2]=0xB2.toByte()
            //加密
            packdataLong[3]=MIYAO.toByte()
            //密钥
            packdataLong[4]=0x00
            packdataLong[5]=0x00
            packdataLong[6]=0x00
            packdataLong[7]=(MIYAOTYPE+1).toByte()
            //内容
            var packdata= ByteArray(2+lostPack.size+5)
            packdata[0] = getBDMSGNUM//序号
            packdata[1] = lostPack.size.toByte() //缺包数
            for (i in 0 until lostPack.size){
                packdata[2+i] = lostPack[i].toByte()//缺少的包序
            }
            //加密
            if (MIYAO==1){
                val rand_dat = "/data/zxy/rand_outtest1.dat"
                 packdata = JniUtils.enc_data(rand_dat, packdata, packdata.size, String(App.MIYAOINDEX.get(MIYAOTYPE)))
            }
            Logger.e("bdmsglost = "+HexFormatUtils.formatHexString(packdata))
            System.arraycopy(packdata, 0, packdataLong, 8, packdata.size)
            //组合包
            var headstr = HexFormatUtils.encodeHexStr(packdataLong,false)//包头
            var cmd = ("\$"+"CCTCQ,"+currentID+",2,1,3,")+headstr+ ",0"
            var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
            var checkar = ByteArray(1)
            checkar[0]=checksum
            var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
            App.commandSerialPortS0.add(cmdcheck)

            runCheck()
        }
        else{
            //完整包
            Logger.e("完整包="+dataMap.size)
            var packdataLong = ByteArray(10+5)
            if(MIYAO==1){
                packdataLong = ByteArray(10+5+4)
            }
            packdataLong[0]=0xA4.toByte()
            packdataLong[1]=0x00
            packdataLong[2]=0xB2.toByte()

            //加密
            packdataLong[3]=MIYAO.toByte()
            //密钥
            packdataLong[4]=0x00
            packdataLong[5]=0x00
            packdataLong[6]=0x00
            packdataLong[7]=(MIYAOTYPE+1).toByte()
            //内容
            var packdata= ByteArray(2+lostPack.size+5)
            packdata[0] = getBDMSGNUM//序号
            packdata[1] = lostPack.size.toByte() //缺包数
            //加密
            if (MIYAO==1){
                val rand_dat = "/data/zxy/rand_outtest1.dat"
               // if(File(rand_dat).exists()) {
                    packdata = JniUtils.enc_data(rand_dat, packdata, packdata.size, String(App.MIYAOINDEX.get(MIYAOTYPE)))
               // }
            }
            Logger.e("bdmsgfull = "+HexFormatUtils.formatHexString(packdata))
            System.arraycopy(packdata, 0, packdataLong, 8, packdata.size)

            //组合包
            var headstr = HexFormatUtils.encodeHexStr(packdataLong,false)//包头
            var cmd = ("\$"+"CCTCQ,"+currentID+",2,1,3,")+headstr+ ",0"
            var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
            var checkar = ByteArray(1)
            checkar[0]=checksum
            var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
            //延时10s发送
            handler.postDelayed(Runnable {
                App.commandSerialPortS0.add(cmdcheck)
            },10000)


            //组合
            var bdmsg_txt = ""
            for (i in 1 .. currentSum) {
                if (dataMap.containsKey(i)) {
                    var barr = dataMap.get(i)!!
                    Log.i("源数据",HexFormatUtils.encodeHexStr(barr))
                    if (CPWD.toInt() == 0x01) {
                        //解密
                        var rand_dat = "/data/zxy/rand_outtest1.dat"
                        barr = JniUtils.dec_data(rand_dat, barr, barr.size, String(App.MIYAOINDEX.get(CPWDINDEX)))
                        Log.i("jiemi", HexFormatUtils.encodeHexStr(barr))
                    }
//                System.arraycopy(barr, 0, dataMsg, currentIndex, barr.size)//copy data
//                Logger.i("dataMsg="+HexFormatUtils.encodeHexStr(dataMsg))
//                currentIndex+=barr.size
                    when (getCode) {
                        "1" -> {//汉字
                            bdmsg_txt += HexFormatUtils.BytesToChinese(barr)
                        }
                        "2" -> {//代码
                            bdmsg_txt += String(barr)
                        }
                        "3" -> {//混合
                            bdmsg_txt += HexFormatUtils.BytesToChinese(barr)
                        }
                    }
                }
            }
            Logger.e("bdmsg_txt="+bdmsg_txt)
            getFullMsg(bdmsg_txt,currentID/*,getTime*/)
        }
    }
    var runnableLost = object :Runnable{
        override fun run() {
            CheckLongMsg()
            SendRes()
        }

    }

    private fun getFullMsg(msg_txt:String,phone:String/*,time:String*/){
//            var msgData = ByteArray(currentIndex)
//            System.arraycopy(dataMsg, 0, msgData, 0, currentIndex)
//            Logger.i("msgData="+HexFormatUtils.encodeHexStr(msgData))
//             var msg_txt=""
//
//            when(code){
//                "1" ->{//汉字
//                    msg_txt =HexFormatUtils.BytesToChinese(msgData)
//                }
//                "2"->{//代码
//                    msg_txt =String(msgData)
//                }
//                "3"->{//混合
//                    msg_txt = HexFormatUtils.BytesToChinese2(msgData)
//                }
//            }
            Logger.e("msg_txt="+msg_txt)
            var msgHis = dbutil.searchBDMsg(phone)
            var msg = BDMsg(phone,"&&"+msg_txt,  DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()/*DateFormat.format("yy-MM-dd",System.currentTimeMillis()).toString()+" "+time.substring(0,2)+":"+time.substring(2,4)+":"+time.substring(4,6)*/,true)
            Logger.e("msg="+msg.toString())
            if (msgHis!=null&&msgHis.size>0){
                msgHis.get(0).isIsnew=true
                var lastTime = msgHis.get(0).time.split("##")
                Logger.i("time="+msg.time+"/"+lastTime.get(lastTime.size-1))
                if(msg.time.equals(lastTime.get(lastTime.size-1))){
                    //分段消息
                    msgHis.get(0).msg = msgHis.get(0).msg + msg.msg
                }else {
                    msgHis.get(0).msg = msgHis.get(0).msg + "##" + msg.msg
                    msgHis.get(0).time = msgHis.get(0).time + "##" + msg.time
                }
                dbutil.updateData_BDMsg(msgHis.get(0))
                Logger.i("update BD msg")
                var intentmsg = Intent(Constant.ACTION_BDMSG)
                intentmsg.putExtra(Constant.ACTION_BDMSG_EXT,1)//收到新消息
                intentmsg.putExtra(Constant.ACTION_CALL_EXT_NUM,msg.phone)
                sendBroadcast(intentmsg)
            }else{
                dbutil.insertData_BDMsg(msg)
                Logger.i("save BD msg")
                var intentmsg = Intent(Constant.ACTION_BDMSG)
                intentmsg.putExtra(Constant.ACTION_BDMSG_EXT,2)//收到新消息
                intentmsg.putExtra(Constant.ACTION_CALL_EXT_NUM,msg.phone)
                sendBroadcast(intentmsg)
            }
            //清空buffer 数据
            currentIndex = 0
            currentSum = 0 //当前数据总包
            currentID =""//当前长报文phone
            getTime =""//时间
            getCode =""//编码方式
            CPWD=0x00.toByte()//加密与否 1加密 0 不加密
            CPWDINDEX = 0
            dataMap.clear()

    }
    private var lastGNRMC=""
    private var lastGNGGA=""
    var callTTYS2: AllInterface.SerialPortCallBack = object : AllInterface.SerialPortCallBack {
        override fun onSerialPortMsgString(msg: String) {
            Logger.i("TTYS2-data="+msg)
            if(msg.startsWith("'$'GNRMC")||msg.contains("GNRMC")){
                //$GNRMC,080758.00,A,2306.01961,N,11318.98277,E,0.143,,150824,,,A,V*1B
                //$GNGGA,080758.00,2306.01961,N,11318.98277,E,1,11,2.29,34.1,M,-5.3,M,,*65
//                Log.i("callTTYS2",msg)
                lastGNRMC = msg
               setUdpData(msg)
            }
            if(msg.startsWith("'$'GNGGA")||msg.contains("GNGGA")){
                lastGNGGA = msg
                var datas = msg.split(",")
                if(datas.size>9) {
                    if (datas[9].length >= 1) {
                        UDPData[6] = datas[9]//高度
                        Log.i("callTTYS2", "高度：" + datas[9])
                    }
                }
            }
        }

        override fun onSerialPortMsg(msg: ByteArray) {
        }

    }
    var MSGOK=1;
    var call: AllInterface.SerialPortCallBack = object : AllInterface.SerialPortCallBack {
        override fun onSerialPortMsgString(msg: String) {
            Logger.i("TTYUSB1:"+msg)
            if (msg.contains("^DSCI:")) {
                var state = msg[11]
              //7呼叫提醒  2发起呼叫  3 对方接听 4 来电  6 主动挂断   char to int +48
                var num = msg.substring(15,msg.lastIndexOf(","))
                //电话号码
                Logger.i("电话="+state.toInt()+"号码="+num)
                var intent = Intent(Constant.ACTION_CALL)
                intent.putExtra(Constant.ACTION_CALL_EXT,state.toInt())//对方已接听
                intent.putExtra(Constant.ACTION_CALL_EXT_NUM,num)
                sendBroadcast(intent)
                if(state.toInt()==52) {
                    var intentcall = Intent(this@MainActivity, PhoneActiviy::class.java)
                    intentcall.putExtra(Constant.ACTION_CALL_EXT, state.toInt())
                    intentcall.putExtra(Constant.ACTION_CALL_EXT_NUM,num)
                    startActivity(intentcall)
                    //切换mic 4G
                    var  byte_data = ByteArray(3)
                    byte_data[0]=0x01
                    byte_data[1]=0x02
                    byte_data[2]=0x0B
                    sendDataCommandByUDP(byte_data)
                }
                if(state.toInt()==54){
                    //切换mic 系统
                    var  byte_data = ByteArray(3)
                    byte_data[0]=0x01
                    byte_data[1]=0x02
                    byte_data[2]=0x0C
                    sendDataCommandByUDP(byte_data)
                }
            }else
            if(msg.contains("NO CARRIER")){//对方挂断
//                var intent = Intent(Constant.ACTION_CALL)
//                intent.putExtra(Constant.ACTION_CALL_EXT,1)//对方已挂断
//                sendBroadcast(intent)
            }
            if(msg.contains("+CMGS:")){
                //短信发送成功
                var intentmsg = Intent(Constant.ACTION_MSG)
                intentmsg.putExtra(Constant.ACTION_MSG_EXT,0)//已发送
                sendBroadcast(intentmsg)
            }
            if(msg.contains("+CMT:")){
              var msg = PinyinUtils.sub(msg)
                Logger.i("phone="+msg.phone+"//"+msg.msg+"///"+msg.time)
               // var msg = Msg()
               var msgdata = dbutil.searchMsg(msg.phone)
                if (msgdata!=null&&msgdata.size>0){
                    msgdata.get(0).isIsnew=true
                    var lastTime = msgdata.get(0).time.split("##")
                    Logger.i("time="+msg.time+"/"+lastTime.get(lastTime.size-1))
                    Log.i("CMTMSG","MSGOK="+MSGOK)
                    Log.i("CMTMSG","msg.msg="+msg.msg)
                    if (msg.msg.contains("^")){
                        //分段消息
                        if(MSGOK==1){//new
                            msgdata.get(0).msg = msgdata.get(0).msg + "##" + msg.msg.substring(0,msg.msg.lastIndexOf("^"))
                            msgdata.get(0).time = msgdata.get(0).time + "##" + msg.time
                            MSGOK=0
                            Log.i("CMTMSG","split msg 1:"+msgdata.get(0).msg)
                        }else{
                            msgdata.get(0).msg = msgdata.get(0).msg + msg.msg.substring(0,msg.msg.lastIndexOf("^"))
                            Log.i("CMTMSG","split msg:"+msgdata.get(0).msg)
                            var totalmsg = msg.msg.substring(msg.msg.lastIndexOf("^")+1,msg.msg.length)
                            if((totalmsg.toInt()+1)%11==0){
                                //all msg
                                MSGOK=1
                            }
                        }
                    }else{
                        MSGOK=1
                        msgdata.get(0).msg = msgdata.get(0).msg + "##" + msg.msg
                        msgdata.get(0).time = msgdata.get(0).time + "##" + msg.time
                        Log.i("CMTMSG","msg:"+msgdata.get(0).msg)
                    }
                    /*
                    if(msg.time.equals(lastTime.get(lastTime.size-1))){
                        //分段消息
                        msgdata.get(0).msg = msgdata.get(0).msg + msg.msg
                    }else {
                        msgdata.get(0).msg = msgdata.get(0).msg + "##" + msg.msg
                        msgdata.get(0).time = msgdata.get(0).time + "##" + msg.time
                    }*/
                    dbutil.updateData_Msg(msgdata.get(0))
                    Logger.i("update. msg")
                    var intentmsg = Intent(Constant.ACTION_MSG)
                    intentmsg.putExtra(Constant.ACTION_MSG_EXT,1)//收到新消息
                    intentmsg.putExtra(Constant.ACTION_CALL_EXT_NUM,msg.phone)
                    sendBroadcast(intentmsg)
                }else{//新建消息保存
                    if (msg.msg.contains("^")){
                        //分段消息

                        msg.msg= msg.msg.substring(0,msg.msg.lastIndexOf("^"))
                        Log.i("CMTMSG","new split msg:"+msg.msg)
                        MSGOK=0
                    }else{
                        Log.i("CMTMSG","new msg")
                        MSGOK=1
                    }
                    dbutil.insertData_Msg(msg)
                    Logger.i("save msg")
                    var intentmsg = Intent(Constant.ACTION_MSG)
                    intentmsg.putExtra(Constant.ACTION_MSG_EXT,2)//收到新消息
                    intentmsg.putExtra(Constant.ACTION_CALL_EXT_NUM,msg.phone)
                    sendBroadcast(intentmsg)
                }
            }
            if(msg.contains("+CSQ:")){
                 rssi = msg.substring(msg.indexOf("+CSQ:")+6,msg.lastIndexOf(",")).toInt()
//                Logger.i("rssi"+rssi)
                if (rssi==0||rssi==99){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_null_ex))
                }
                else if (rssi>0&&rssi<6){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_0_ex))
                }else if (rssi>=6&&rssi<12){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_1_ex))
                }else if (rssi>=12&&rssi<18){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_2_ex))
                }else if (rssi>=16&&rssi<24){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_3_ex))
                }else if (rssi>=24){
                    rissIm.setImageDrawable(resources.getDrawable(R.drawable.stat_sys_signal_4_ex))
                }
            }
        }

        override fun onSerialPortMsg(msg: ByteArray?) {
            //处理数据
            Logger.i("string-msg="+ String(msg!!))
            var data = String(msg!!)

        }
    }
    //serialPort Send

    fun serialPortServiceSend(s:String) {
        var command: ByteArray = s.encodeToByteArray()
//        Logger.i("-command="+ HexFormatUtils.formatHexString(command))
            if (command.size > 0 && serialPortService != null) {
                serialPortService!!.onDataSend(command)
            }
    }

    fun serialPortServiceSendS0(s1:String) {
       var s = "\$"+"CCTCQ,15950062,2,1,3,1234567890,0"
        Logger.d("s="+s)

        //汉字
       /* var datas = s.split(",")
        var cont = datas[5]
        var head1 = s.substring(0,s.lastIndexOf(","))
        var head = head1.subSequence(0,head1.lastIndexOf(",")+1).toString()
        var end = s.substring(s.lastIndexOf(","),s.length).toString()
        var bcdcont = HexFormatUtils.ChineseToBytes(cont)
        Logger.d("bcdcont="+HexFormatUtils.formatHexString(bcdcont))
        var headbytes =head.encodeToByteArray()
        Logger.d("head="+HexFormatUtils.formatHexString(headbytes))
        var endbytes =end.encodeToByteArray()
        Logger.d("end="+HexFormatUtils.formatHexString(endbytes))
        var  byte_data = ByteArray(headbytes.size+endbytes.size+bcdcont.size)
        System.arraycopy(headbytes, 0, byte_data, 0, headbytes.size);
        System.arraycopy(bcdcont, 0, byte_data, headbytes.size, bcdcont.size);
        System.arraycopy(endbytes, 0, byte_data, headbytes.size + bcdcont.size, endbytes.size);
*/
        //数字
    //    var byte_data: ByteArray = s.encodeToByteArray()

        //混合
        var datas = s.split(",")
        var cont = datas[5]
        var head1 = s.substring(0,s.lastIndexOf(","))
        var head = head1.subSequence(0,head1.lastIndexOf(",")+1).toString()
        var end = s.substring(s.lastIndexOf(","),s.length).toString()
        var bcdcont = HexFormatUtils.ChineseToBytes2(cont)
        Logger.d("bcdcont="+HexFormatUtils.encodeHexStr(bcdcont))
        var data = head+HexFormatUtils.encodeHexStr(bcdcont).toUpperCase()+end
        Logger.d("data="+data)
        var byte_data: ByteArray = data.encodeToByteArray()
        var checksum = HexFormatUtils.generateChecksum(byte_data)
        var checksums = ByteArray(1)
        checksums[0] = checksum
        var dataString = data+"*"+HexFormatUtils.encodeHexStr(checksums,false)+"\r\n"
        Logger.d("dataString="+dataString)
         byte_data = dataString.encodeToByteArray()
        Logger.d("byte_data="+HexFormatUtils.encodeHexStr(byte_data))
        if (byte_data.size > 0 && serialPortServiceTTYS0 != null) {
            serialPortServiceTTYS0!!.onDataSend(byte_data)
        }
    }
    fun serialPortServiceSendS0B(command: ByteArray) {
        Logger.d("zxycutbyte_data="+HexFormatUtils.encodeHexStr(command))
        if (command.size > 0 && serialPortServiceTTYS0 != null) {
            serialPortServiceTTYS0!!.onDataSend(command)
        }
    }

    //socket send
//    private fun sendData(s: ByteArray){
//        var  byte_data = ByteArray(s.size+4)
//        byte_data[0]=0x7F
//        byte_data[1]=0x7F
//        byte_data[byte_data.size-1]=0x7E
//        byte_data[byte_data.size-2]=0x7E
//        System.arraycopy(s, 0, byte_data, 2, s.size);
//        Log.i("SocketService",HexFormatUtils.encodeHexStr(byte_data))
//        Thread(Runnable {
//            try {
//                var out = SocketService.socket.getOutputStream()
//                out.write(byte_data)
//                out.flush()
//            }catch (e:Exception){
//                e.printStackTrace()
//            }
//        }).start()
//    }

    //4G串口命令
    var timer = Timer()
    var i = 0;
    private fun timmerToSend(){
        timer.schedule(task, 0, 500)
    }
    var task =object:TimerTask() {
        override fun run() {
            if (App.commandSerialPort.size > 0) {
                var command = App.commandSerialPort.get(0)
                Logger.i("commd="+command)
                serialPortServiceSend(command)
                App.commandSerialPort.removeAt(0)

                if(command.startsWith("ATD")){
                    //切换mic 4G通话
                    var  byte_data = ByteArray(3)
                    byte_data[0]=0x01
                    byte_data[1]=0x02
                    byte_data[2]=0x0B
                    sendDataCommandByUDP(byte_data)
                }else  if(command.startsWith("ATH")){
                    //切换mic 系统
                    var  byte_data = ByteArray(3)
                    byte_data[0]=0x01
                    byte_data[1]=0x02
                    byte_data[2]=0x0C
                    sendDataCommandByUDP(byte_data)
                }
//                if(command.startsWith("AT+CMGS")){
//                    //短信
//                    serialPortServiceSend(command)
//                    serialPortServiceSend(App.msg)
//                    App.commandSerialPort.removeAt(0)
//                    Logger.i("发送短信")
//
//                }else{
//                    serialPortServiceSend(command)
//                    App.commandSerialPort.removeAt(0)
//                }

            }else{
                i++
                if(i==10) {
                    //查信号
                    var command = "AT+CSQ;\r\n"
                    serialPortServiceSend(command)
                    i=0
                }
            }

        }
    }
    //
    //
    fun MQTTLocationData():ByteArray{
        var countSum = 36
        var ggadata = (lastGNRMC+lastGNGGA).toByteArray()
        if (mqtt_flag.equals("1")) {
            countSum=8+28+ggadata.size
        }
        var  byte_data = ByteArray(countSum)
        if(MIYAO==1){
            byte_data = ByteArray(countSum+4)
        }
        byte_data[0]=0xA4.toByte()
        byte_data[1]=0x00
        byte_data[2]=0xAF.toByte()

        //加密
        byte_data[3]= MIYAO.toByte()
        //密钥
        byte_data[4]=0x00
        byte_data[5]=0x00
        byte_data[6]=0x00
        byte_data[7]= (MIYAOTYPE+1).toByte()
        //数据
        var cur_data = ByteArray(28)

        var id=   pm.getPackage("MQTT_CLIENTID")
        Log.i("MQTT_CLIENTID",id)
        if (mqtt_flag.equals("0")) {
            cur_data[0] = id[0].toByte()
            cur_data[1] = id[1].toByte()
            cur_data[2]= Integer.parseInt(id.substring(2,id.length)).toByte()
                    // cur_data[0] = 'B'.toByte()
          // cur_data[1] = 'T'.toByte()
          // cur_data[2] = 0xFF.toByte()
            cur_data[3] = 0x00//flag
            //时间戳
            var sjc =HexFormatUtils.longToBytes(System.currentTimeMillis()/1000)
            cur_data[4]=sjc[0]
            cur_data[5]=sjc[1]
            cur_data[6]=sjc[2]
            cur_data[7]=sjc[3]
            //高度
            var gaodu = HexFormatUtils.floattobyteMQTT(UDPData[6])
            cur_data[8]=gaodu[0]
            cur_data[9]=gaodu[1]
            cur_data[10]=gaodu[2]
            cur_data[11]=gaodu[3]
            //经度
            var ew =  UDPData[2]
//             dufen = ew.split(".")[0]
//             du = dufen.subSequence(0,dufen.length-2).toString()
//             fen = dufen.subSequence(dufen.length-2,dufen.length).toString()
//             miao = ew.split(".")[1]
//             dd = Integer.parseInt(du)+(Integer.parseInt(fen).toFloat())/60+(Integer.parseInt(miao).toFloat())/360000
           var du = ew.subSequence(0,ew.lastIndexOf(".")-2).toString()
           var fen =ew.subSequence(ew.lastIndexOf(".")-2,ew.length).toString()
            lng = Integer.parseInt(du)+fen.toDouble()/60
            if(Integer.parseInt(du)>180){
                lng=0.00
            }
//            Logger.i("经度=="+ew+"---转换="+dd)
//            Log.i("callTTYS2","经度转换："+dd)
            var buffer: ByteBuffer = ByteBuffer.allocate(8)
            buffer.order(ByteOrder.LITTLE_ENDIAN)
            buffer.putDouble(lng)
            var ddl: ByteArray = buffer.array()
            cur_data[12]=ddl[0]
            cur_data[13]=ddl[1]
            cur_data[14]=ddl[2]
            cur_data[15]=ddl[3]
            cur_data[16]=ddl[4]
            cur_data[17]=ddl[5]
            cur_data[18]=ddl[6]
            cur_data[19]=ddl[7]

            //纬度
            var ns =  UDPData[0]
             du = ns.subSequence(0,ns.lastIndexOf(".")-2).toString()
             fen =ns.subSequence(ns.lastIndexOf(".")-2,ns.length).toString()
            lat = Integer.parseInt(du)+fen.toDouble()/60
            if((Integer.parseInt(du)>90)||lng==0.00){
                lat=0.00
            }
//            var dufen = ns.split(".")[0]
//            var du = dufen.subSequence(0,dufen.length-2).toString()
//            var fen = dufen.subSequence(dufen.length-2,dufen.length).toString()
//            var miao = ns.split(".")[1]
//            var dd = Integer.parseInt(du)+(Integer.parseInt(fen).toFloat())/60+(Integer.parseInt(miao).toFloat())/360000
//            Logger.i("纬度=="+ns+"---转换="+dd)
//            Log.i("callTTYS2","纬度转换："+dd)
             buffer = ByteBuffer.allocate(8)
            buffer.order(ByteOrder.LITTLE_ENDIAN)
            buffer.putDouble(lat)
            ddl = buffer.array()
            cur_data[20]=ddl[0]
            cur_data[21]=ddl[1]
            cur_data[22]=ddl[2]
            cur_data[23]=ddl[3]
            cur_data[24]=ddl[4]
            cur_data[25]=ddl[5]
            cur_data[26]=ddl[6]
            cur_data[27]=ddl[7]
            /* ddl = HexFormatUtils.longToBytes((lat*1000000).toLong())
            cur_data[20]=ddl[3]
            cur_data[21]=ddl[2]
            cur_data[22]=ddl[1]
            cur_data[23]=ddl[0]
            cur_data[24]=0x00
            cur_data[25]=0x00
            cur_data[26]=0x00
            cur_data[27]=0x00

             */
        }else{
            cur_data = ByteArray(28+ggadata.size)
            cur_data[0] = id[0].toByte()
            cur_data[1] = id[1].toByte()
            cur_data[2]= Integer.parseInt(id.substring(2,id.length)).toByte()
//            cur_data[0] = 'B'.toByte()
//            cur_data[1] = 'T'.toByte()
//            cur_data[2] = 0xFF.toByte()
            cur_data[3] = 0x01//flag
            //时间戳
            var sjc =HexFormatUtils.longToBytes(System.currentTimeMillis()/1000)
            cur_data[4]=sjc[0]
            cur_data[5]=sjc[1]
            cur_data[6]=sjc[2]
            cur_data[7]=sjc[3]
            cur_data[8] = 0x02//数据类型
            cur_data[9]=0x00
            cur_data[10]=0x00
            cur_data[11]=0x00
            cur_data[12]=ggadata.size.toByte()//数据长度
            cur_data[13]=0x00
            cur_data[14]=0x00
            cur_data[15]=0x00
            cur_data[16]=0x00
            cur_data[17]=0x00
            cur_data[18]=0x00
            cur_data[19]=0x00
            cur_data[20]=0x00//数据IMU
            cur_data[21]=0x00
            cur_data[22]=0x00
            cur_data[23]=0x00
            cur_data[24]=0x00
            cur_data[25]=0x00
            cur_data[26]=0x00
            cur_data[27]=0x00
            System.arraycopy(ggadata, 0, cur_data, 28, ggadata.size)
        }
        if(MIYAO==1){
//                Log.i("callTTYS2","加密：")
            var rand_dat = "/data/zxy/rand_outtest1.dat"
            Log.i("MQTTService","源数据"+HexFormatUtils.encodeHexStr(cur_data))
             cur_data = JniUtils.enc_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            Log.i("MQTTService","加密"+HexFormatUtils.encodeHexStr(cur_data))
            var ix2 =  JniUtils.dec_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            Log.i("MQTTService","解密"+HexFormatUtils.encodeHexStr(ix2))
        }
        System.arraycopy(cur_data, 0, byte_data, 8, cur_data.size)

    return byte_data
    }
    var timerLocation = Timer()
    private fun timmerToSendLocation(){

        //定时发送位置
        //$GNRMC,080758.00,A,2306.01961,N,11318.98277,E,0.143,,150824,,,A,V*1B
        //$GNGGA,080758.00,2306.01961,N,11318.98277,E,1,11,2.29,34.1,M,-5.3,M,,*65
        var taskLocation: TimerTask = object : TimerTask() {
            @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
            override fun run() {
                var  byte_data = ByteArray(31)
                if(MIYAO==1){
                    byte_data = ByteArray(31+4)
                }
                byte_data[0]=0xA4.toByte()
                byte_data[1]=0x00
                byte_data[2]=0xAE.toByte()

                //加密
                byte_data[3]= MIYAO.toByte()
                //密钥
                byte_data[4]=0x00
                byte_data[5]=0x00
                byte_data[6]=0x00
                byte_data[7]= (MIYAOTYPE+1).toByte()
                //数据

                var cur_data = ByteArray(23)
                //电量
                var bat = bm!!.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                cur_data[0] = bat.toByte()
                //4G 通道
                if (rssi==0||rssi==99) {
                    cur_data[1] = 0x00
                } else {
                    cur_data[1] = 0x01
                }
                //北斗通道
                if((bdp.equals("00")||bdp.equals("0"))&&(bdpWORLD.equals("00")||bdpWORLD.equals("0"))){
                    cur_data[2] = 0x00
                } else {
                    cur_data[2] = 0x01
                }
                if(MIYAO==1){
//                Log.i("callTTYS2","加密：")
                    var rand_dat = "/data/zxy/rand_outtest1.dat"
                      Log.i("MQTTService","源数据"+HexFormatUtils.encodeHexStr(cur_data))
               //     Log.i("MQTTService","密钥index="+HexFormatUtils.encodeHexStr(App.MIYAOINDEX.get(MIYAOTYPE))+"==========="+String(App.MIYAOINDEX.get(MIYAOTYPE)))
                 //   var mimm = "2656569556abcdef"

                     cur_data = JniUtils.enc_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
                    Log.i("MQTTService","加密"+HexFormatUtils.encodeHexStr(cur_data))
                    var ix2 =  JniUtils.dec_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
                    Log.i("MQTTService","解密"+HexFormatUtils.encodeHexStr(ix2))
                }
                System.arraycopy(cur_data, 0, byte_data, 8, cur_data.size)

                Logger.i("MQTT-START")
                mqttService!!.publish(pushtopic,byte_data)
                //上报定位
               var datasendMqtt =  MQTTLocationData()
                if (rssi==0||rssi==99){
                    //缓存
                    var path = Environment.getExternalStorageDirectory().absolutePath
                    var file = File(path+"/zxycash.txt")
                    if(!file.exists()){
                        file.createNewFile()
                    }
                    Thread(Runnable {
                        Log.i("zxywrite",HexFormatUtils.formatHexString(datasendMqtt))
                        FileUtils().writeFile(file.absolutePath,datasendMqtt)
                    }).start()
                }else {
                    mqttService!!.publish(pushtopic, datasendMqtt)
                    //检查缓存文件
                    var path = Environment.getExternalStorageDirectory().absolutePath
                    var file = File(path+"/zxycash.txt")
                    if(file.exists()){
                        Thread(Runnable {
                            //文件存在 发送缓存
                            var size = 8+file.length().toInt()
                            var  byte_data = ByteArray(size)
                            byte_data[0]=0xA4.toByte()
                            byte_data[1]=0x00
                            byte_data[2]=0xAA.toByte()
                            //加密
                            byte_data[3]= 0x00
                            //密钥
                            byte_data[4]=0x00
                            byte_data[5]=0x00
                            byte_data[6]=0x00
                            byte_data[7]= 0x00
                            //数据
                            var cur_data = FileUtils().readFile(file)
                            System.arraycopy(cur_data, 0, byte_data, 8, cur_data.size)
                            mqttService!!.publish(pushtopic, byte_data)
                            //删除缓存文件
                            file.delete()
                        }).start()


                    }
                }

            }
        }
        timerLocation.schedule(taskLocation, LTEPW*1000.toLong(), LTEPW*1000.toLong())
    }
    //TTYS0串口命令
    var timerS0 = Timer()
    private fun timmerToSendS0(){
        timerS0.schedule(taskS0, 10000, 1000)
    }
    var last = 0L
    var currenttimmerBD=0
    var runnableLostSend = object :Runnable{
        override fun run() {
            //重新发送
                 Log.i("RESENDBDMSG","未收到A400B2回复 重新发送")
                for (i in 0..App.commandSerialPortS0Back.size - 1) {
                    App.commandSerialPortS0.add(App.commandSerialPortS0Back.get(i))
                }
            //清空缓存
            App.commandSerialPortS0Back.clear()
        }
    }
    var taskS0 =object:TimerTask() {
        @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
        override fun run() {
            var current = System.currentTimeMillis()
            if (App.commandSerialPortS0.size > 0) {
                if((current-last)>SENDS0_FW*1000) {
                    var command = App.commandSerialPortS0.get(0)
                    Logger.i("commd=" + command)
                    // serialPortServiceSendS0(command)
                    serialPortServiceSendS0B(command)
                    App.commandSerialPortS0.removeAt(0)
                    last = current
                    if(App.commandSerialPortS0Back.size>0&&Arrays.equals(command,App.commandSerialPortS0Back.get(0))){
                        //发送短信,计时判断发送成功
                        Log.i("RESENDBDMSG","延时"+(App.commandSerialPortS0Back.size+2)+"周期检测是否发送成功")
                        handler.removeCallbacks(runnableLostSend)
                        handler.postDelayed(runnableLostSend,(App.commandSerialPortS0Back.size+2)*SENDS0_FW*1000L)
                    }
                }else{
                    var command = App.commandSerialPortS0.get(0)
                    Logger.i("commd="+HexFormatUtils.formatHexString(command))
                    var time =(SENDS0_FW-(current-last)/1000).toInt()
                    var msg = Message()
                    msg.what=101
                    msg.arg1 = time
                    handler.sendMessage(msg)
                }
            }else{
                if(AUTO==0&&(current-last)>BDPW*1000&&JINGMO!=0) {
                    //发送北斗定位
                    var commcut=checkLocationData()
                    if(currenttimmerBD<=Constant.BDSTATETIMMER){
                        currenttimmerBD++
                    }else{
                        currenttimmerBD=0
                        //发送状态A7
                        commcut=checkBDstateDta()
                    }
                    //组合包
                    var headstr = HexFormatUtils.encodeHexStr(commcut,false)
                    var cmd = ("\$"+"CCTCQ,$BDID,$QUYU,1,3,")+headstr+ ",0"
                    var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                    var checkar = ByteArray(1)
                    checkar[0]=checksum
                    var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
                    //添加到发送队列
                    App.commandSerialPortS0.add(cmdcheck)
                    Logger.i("commd============"+HexFormatUtils.formatHexString(cmdcheck))
                }

            }

        }
    }

private fun checkBDstateDta():ByteArray{
    var  byte_data = ByteArray(31)
    if(MIYAO==1){
        byte_data = ByteArray(31+4)
    }
    byte_data[0]=0xA4.toByte()
    byte_data[1]=0x00
    byte_data[2]=0xA7.toByte()

    //加密
    byte_data[3]= MIYAO.toByte()
    //密钥
    byte_data[4]=0x00
    byte_data[5]=0x00
    byte_data[6]=0x00
    byte_data[7]= (MIYAOTYPE+1).toByte()

    var  cur_data = ByteArray(23)
    //电量
    var bat = bm!!.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY )
    batt.setBattaryPercent(bat)
    cur_data[0]= bat.toByte()
//            Log.i("callTTYS2","电量："+byte_data[12])
    //4G 通道
    if(rssi==0||rssi==99) {
        cur_data[1] = 0x00
    }else{
        cur_data[1] = 0x01
    }
    //北斗通道
    if((bdp.equals("00")||bdp.equals("0"))&&(bdpWORLD.equals("00")||bdpWORLD.equals("0"))){
        cur_data[2] = 0x00
    }else{
        cur_data[2] = 0x01
    }
    if(MIYAO==1){
//                Log.i("callTTYS2","加密：")
        var rand_dat = "/data/zxy/rand_outtest1.dat"
        //  Log.i("源数据",HexFormatUtils.encodeHexStr(byte_data))
        cur_data = JniUtils.enc_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
        Log.i("jiami",HexFormatUtils.encodeHexStr(cur_data))
        var ix2 =  JniUtils.dec_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
        Log.i("jiemi",HexFormatUtils.encodeHexStr(ix2))
    }
    System.arraycopy(cur_data, 0, byte_data, 8, cur_data.size)
    return byte_data
}
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    private fun checkLocationData():ByteArray{
        var  byte_data = ByteArray(27)
        if(MIYAO==1){
            byte_data = ByteArray(27+4)
        }
        byte_data[0]=0xA4.toByte()
        byte_data[1]=0x00
        byte_data[2]=0xA1.toByte()

        //加密
        byte_data[3]= MIYAO.toByte()
        //密钥
        byte_data[4]=0x00
        byte_data[5]=0x00
        byte_data[6]=0x00
        byte_data[7]= (MIYAOTYPE+1).toByte()

        var  cur_data = ByteArray(19)
        //数据
        cur_data[0]= BDPW.toByte()
        //时间戳
        var sjc =HexFormatUtils.longToBytes(System.currentTimeMillis()/1000)
        cur_data[1]=sjc[0]
        cur_data[2]=sjc[1]
        cur_data[3]=sjc[2]
        cur_data[4]=sjc[3]
        //纬度
        var ns =  UDPData[0]
        var du = ns.subSequence(0,ns.lastIndexOf(".")-2).toString()
        var fen =ns.subSequence(ns.lastIndexOf(".")-2,ns.length).toString()
        lat = Integer.parseInt(du)+fen.toDouble()/60
        if(Integer.parseInt(du)>90){
            lat=0.00
        }
//            var dufen = ns.split(".")[0]
//            var du = dufen.subSequence(0,dufen.length-2).toString()
//            var fen = dufen.subSequence(dufen.length-2,dufen.length).toString()
//            var miao = ns.split(".")[1]
//            var dd = Integer.parseInt(du)+(Integer.parseInt(fen).toFloat())/60+(Integer.parseInt(miao).toFloat())/360000
//            Logger.i("纬度=="+ns+"---转换="+dd)
//            Log.i("callTTYS2","纬度转换："+dd)
        var ddl = HexFormatUtils.longToBytes((lat*1000000).toLong())
        cur_data[5]=ddl[0]
        cur_data[6]=ddl[1]
        cur_data[7]=ddl[2]
        cur_data[8]=ddl[3]
        //经度
        var ew =  UDPData[2]
//             dufen = ew.split(".")[0]
//             du = dufen.subSequence(0,dufen.length-2).toString()
//             fen = dufen.subSequence(dufen.length-2,dufen.length).toString()
//             miao = ew.split(".")[1]
//             dd = Integer.parseInt(du)+(Integer.parseInt(fen).toFloat())/60+(Integer.parseInt(miao).toFloat())/360000
        du = ew.subSequence(0,ew.lastIndexOf(".")-2).toString()
        fen =ew.subSequence(ew.lastIndexOf(".")-2,ew.length).toString()
        lng = Integer.parseInt(du)+fen.toDouble()/60
        if(Integer.parseInt(du)>180||  lat==0.00){
            lng=0.00
        }
//            Logger.i("经度=="+ew+"---转换="+dd)
//            Log.i("callTTYS2","经度转换："+dd)
        ddl = HexFormatUtils.longToBytes((lng*1000000).toLong())
        cur_data[9]=ddl[0]
        cur_data[10]=ddl[1]
        cur_data[11]=ddl[2]
        cur_data[12]=ddl[3]
        Log.i("callTTYS22","高度："+UDPData[6])
        //高度
        // UDPData[6]="56.6"
        var gaodu = HexFormatUtils.floattobyte(UDPData[6])
        cur_data[13]=gaodu[0]
        cur_data[14]=gaodu[1]
        // Log.i("callTTYS2","高度："+ HexFormatUtils.encodeHexStr(byte_data))
        // Log.i("callTTYS2","高度1："+ HexFormatUtils.encodeHexStr(byte_data))
        //速度
        // UDPData[4]="0.381"
        var sudo = HexFormatUtils.floatTo2Byte(UDPData[4])
        cur_data[15]=sudo[0]
        cur_data[16]=sudo[1]
        //Log.i("callTTYS2","速度："+ HexFormatUtils.encodeHexStr(byte_data))
        // Log.i("callTTYS2","速度1："+ HexFormatUtils.encodeHexStr(byte_data))
        //半径航向
        var x = 0
        var y =0
        if(UDPData[3].equals("E"))
        {
            x=0
        }else{
            x=1
            lng = -lng
        }
        if(UDPData[1].equals("N"))
        {
            y=0
        }else{
            y=1
            lat=-lat
        }
        var hangxing = HexFormatUtils.floattobyte2 (UDPData[5],x,y)
        cur_data[17]=hangxing[0]
        cur_data[18]=hangxing[1]
//            Log.i("callTTYS2","航向：")

        Logger.i("===============")
//            Log.i("callTTYS2",HexFormatUtils.encodeHexStr(byte_data))
        if(MIYAO==1){
//                Log.i("callTTYS2","加密：")
            var rand_dat = "/data/zxy/rand_outtest1.dat"
            //  Log.i("源数据",HexFormatUtils.encodeHexStr(byte_data))
             cur_data = JniUtils.enc_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            Log.i("jiami",HexFormatUtils.encodeHexStr(cur_data))
            var ix2 =  JniUtils.dec_data(rand_dat, cur_data,cur_data.size,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            Log.i("jiemi",HexFormatUtils.encodeHexStr(ix2))
        }
        System.arraycopy(cur_data, 0, byte_data, 8, cur_data.size)
        return byte_data
    }
    //


    private lateinit var mUdpMessageTool: UdpMessageTool
    private fun initUDP(){
        mUdpMessageTool = UdpMessageTool.getInstance()
        var mDatagramSocket = DatagramSocket()
        mDatagramSocket.setSoTimeout(5000)
        mUdpMessageTool!!.setmDatagramSocket(mDatagramSocket)
       // timerS0.schedule(taskS0, 10000, 1000)
        timmerToSendLocation()
//        pool = Executors.newScheduledThreadPool(10)
//        Logger.i("taskLocation="+LTEPW.toLong())
//        pool.scheduleAtFixedRate(taskLocation, 0, LTEPW.toLong(), TimeUnit.SECONDS);
    }
private fun stopPool(){
//    taskLocation.cancel()
//    pool.shutdown()
//    timerLocation.cancel()
    timerLocation.cancel()
    timerLocation= Timer()
    mUdpMessageTool.close()
}
//    private fun snedDataByMqtt(){
//        var locationData = LocationData(lng,lat,UDPData[6],UDPData[4],UDPData[5])
//        var mqData = MQTTdata("402",Constant.clientID,MIYAO,"000"+MIYAOTYPE,"000",6, locationData,System.currentTimeMillis())
//        var jsonString = Gson().toJson(mqData)
//        Logger.i("MQTTSEND LOcation="+jsonString)
//        mqttService!!.publish(Constant.pushtopic,jsonString)
//    }
//
    private fun sendDataByUDP(CONTENT:ByteArray) {
        //json
        try {
            // 向服务器发数据
            mUdpMessageTool!!.send(Constant.BASE_UDP_HOST, Constant.BASE_UDP_PORT,CONTENT)
            Logger.i("--------data="+HexFormatUtils.formatHexString(CONTENT))
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
      //  mUdpMessageTool!!.close()
    }
    private fun sendDataCommandByUDP(CONTENT:ByteArray) {
        Thread(Runnable {
            try {
                // 向服务器发数据
                mUdpMessageTool!!.send(Constant.BASE_UDP_LOCAL_HOST, Constant.BASE_UDP_LOCAL_PORT,CONTENT)
                Logger.i("--------data="+HexFormatUtils.formatHexString(CONTENT))
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }).start()
    }

    var popmenu: BDStatesWindow?=null
    private fun showPoupmenu(v: View?,bdStates: BDStates) {
        if(hidbd){

        }else {
            if (popmenu == null) {
                popmenu = BDStatesWindow(
                    this@MainActivity,
                    bdStates
                )
            }
            popmenu!!.showAsDropDown(v, 40, 0)
        }
    }

    override fun onDestroy() {
        unregisterReceiver(mUsbReceiver)
        unregisterReceiver(mSettingsReceiver)
        unregisterReceiver(mSendFileReceiver)
        task.cancel()
        taskS0.cancel()
//        taskLocation.cancel()
        timer.cancel()
        timerLocation.cancel()
        timerS0.cancel()
//        pool.shutdown()
        mUdpMessageTool.close()
      //  App.stopService()
        unbindService(conn)
        unbindService(connTTYS0)
        unbindService(connTTYS2)
        unbindService(connsocket)
        mqttService!!.unsubscribe(pm.getPackage("MQTT_SUBSCRIBE"))
        mqttService!!.disconnect()
        unbindService(connMQTT)
        super.onDestroy()
    }

//计算经纬度距离
    var earchRadius = 6371.009;
// 方法二：使用半正矢量公式
    fun getDistance(point1lat:Double,point1lng:Double, point2lat:Double,point2lng:Double):Double{
        var lat1 = point1lat*(Math.PI / 180)
        var lat2 = point2lat*(Math.PI / 180)
        var latDiffer = (point1lat - point2lat)*(Math.PI / 180)
        var lngDiffer = (point1lng - point2lng)*(Math.PI / 180)
        var rad = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(latDiffer / 2), 2.toDouble()) + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(lngDiffer / 2), 2.toDouble())));
        return rad * earchRadius;
    }
}
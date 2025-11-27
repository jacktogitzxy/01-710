package com.zxy.client710.setting

import android.app.Activity
import android.app.AlertDialog
import android.content.*
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import com.flyco.tablayout.listener.OnTabSelectListener
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.phone.fragment.BaseFragment
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PreferenceManager
import kotlinx.android.synthetic.main.activity_sliding_tab.*
import kotlinx.android.synthetic.main.fr_lte_card.*
import kotlinx.android.synthetic.main.fr_simple_card.*
import java.io.File


class SettingsTabActivity : AppCompatActivity() ,OnTabSelectListener{
    private var mBDFragment: BDSetFragment? = null
    private var mLTEFragment: LTESetFragment? = null
    private var mWIFIFragment: WIFISetFragment? = null
    private var mAdapter: MyPagerAdapter? = null
    private val mTitles = arrayOf(
        "北斗", "4G", "THURAYA"
    )
    private lateinit var pm: PreferenceManager
    private var LTEPW =0
    private var BDPW =0
//    private var WIFIPW =0
//    private var LTESERVER =""
//    private var LTESERVER_PORT =0
//    private var WIFISERVER =""
//    private var WIFISERVER_PORT =""
    private var QUYUAUTO = -1
    private var QUYU = -1
    private var AUTO =-1
    private var BDID =10000
    private var CLIENTID =10000000
    private var MIYAO =-1
    private var MIYAOTYPE =-1
    private var LTEMODEL =1//1开启 0关闭
    private var LTEDATA =1
    private var BDONOFF =1
    private var serverURI = ""
    private var port = ""
    private var clientID =  ""
    private var username = ""
    private var pwd= ""
    private var subscribe = ""
    private var pushtopic = ""
    private var mqtt_flag=""
    private var lat = 0.00
    private var lng = 0.00
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(R.layout.activity_sliding_tab)
        lat = intent.getDoubleExtra("lat",0.0)
        lng = intent.getDoubleExtra("lng",0.0)
        mBDFragment = BDSetFragment.getInstance(mTitles[0])
        mLTEFragment = LTESetFragment.getInstance(mTitles[1])
        mWIFIFragment = WIFISetFragment.getInstance(mTitles[2])
        mAdapter = MyPagerAdapter(supportFragmentManager)
        vp.adapter = mAdapter
        tab_layout.setViewPager(vp)
        initdata()
        registreServer()

    }

    private fun registreServer(){
       var filter =  IntentFilter()
        filter.addAction(Constant.ACTION_SETTING_MSG_REFRESH)
        registerReceiver(mSettingsReceiver, filter)
    }
    var mSettingsReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context?, p1: Intent?) {
            Log.i("LoadData","0")
            initdata()
            refreshData()
        }


    }

    override fun onDestroy() {
        unregisterReceiver(mSettingsReceiver)
        super.onDestroy()
    }
    private fun initdata() {
        pm = PreferenceManager.getInstance(this@SettingsTabActivity)
        LTEPW = pm.getInt("LTEPW")
        BDPW = pm.getInt("BDPW")
//        WIFIPW=pm.getInt("WIFIPW2")
//        LTESERVER=pm.getPackage("LTESERVER")
//        LTESERVER_PORT = pm.getInt("LTESERVER_PORT")
//        WIFISERVER = pm.getPackage("WIFISERVER")
//        WIFISERVER_PORT = pm.getPackage("WIFISERVER_PORT")
        QUYU = pm.getInt("QUYU")
        AUTO = pm.getInt("AUTO")
        BDID =  pm.getInt("BDID")
        CLIENTID = pm.getInt("CLIENTID")
        MIYAO = pm.getIntMIYAO("MIYAO")
        MIYAOTYPE = pm.getInt("MIYAOTYPE")
        LTEMODEL = pm.getInt("LTEMODEL")
        LTEDATA = pm.getInt("LTEDATA")
        BDONOFF = pm.getInt("BDONOFF")
         serverURI = pm.getPackage("WIFISERVER")
         port = pm.getPackage("WIFISERVER_PORT")
         clientID =  pm.getPackage("MQTT_CLIENTID")
         username = pm.getPackage("MQTT_USERNAME")
         pwd= pm.getPackage("MQTT_PWD")
         subscribe = pm.getPackage("MQTT_SUBSCRIBE")
        pushtopic = pm.getPackage("MQTT_TOPIC")
        mqtt_flag = pm.getPackage("MQTT_FLAG")
        QUYUAUTO = pm.getInt("QUYUAUTO")

    }
    private fun setBDPW(){
        var pw = et_beidou.text.toString().trim()
        if(pw.length>=1) {
            var isNumeric = TextUtils.isDigitsOnly(pw)
            if(isNumeric){
                var  byte_data = ByteArray(8)
                byte_data[0]=0x80.toByte()
                byte_data[1]=0x02
                byte_data[2]=0x04
                var datas = HexFormatUtils.IntToByte(Integer.parseInt(pw))
                byte_data[3]=datas[0]
                byte_data[4]=datas[1]
                byte_data[5]=datas[2]
                byte_data[6]=datas[3]
                byte_data[7]=(byte_data[0]+byte_data[1]+byte_data[2]+byte_data[3]+byte_data[4]+byte_data[5]+byte_data[6]).toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
            }
        }
    }
    private fun setQUYU(){
        var byte_data = ByteArray(5)
        byte_data[0] = 0x80.toByte()
        byte_data[1] = 0x06
        byte_data[2] = QUYUAUTO.toByte()
        if(QUYUAUTO==10){
            byte_data[3] = 0x02
        }else {
            if (radioGroup2.checkedRadioButtonId == R.id.radioGroupButton3) {
                byte_data[3] = 0x02
            } else {
                byte_data[3] = 0x04
            }
        }
        byte_data[4] =
                (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        pm.putInt("QUYUAUTO",QUYUAUTO)
        sendBroadcast(intent)
    }
    private fun  setModel(){
        var byte_data = ByteArray(5)
        byte_data[0] = 0x80.toByte()
        byte_data[1] = 0x07
        byte_data[2] = 0x01
        if(radioGroup1.checkedRadioButtonId==R.id.radioGroupButton0){
            byte_data[3] = 0x01
        }else{
            byte_data[3] = 0x00
        }
        byte_data[4] =
                (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }

    private fun setBDID(){
        var pw = et_beidou_id.text.toString().trim()
        if(pw.length>=1) {
            var isNumeric = TextUtils.isDigitsOnly(pw)
            if(isNumeric) {
                var byte_data = ByteArray(8)
                byte_data[0] = 0x80.toByte()
                byte_data[1] = 0x08
                byte_data[2] = 0x04
                var datas = HexFormatUtils.IntToByte(Integer.parseInt(pw))
                byte_data[3]=datas[0]
                byte_data[4]=datas[1]
                byte_data[5]=datas[2]
                byte_data[6]=datas[3]
                byte_data[7] =
                        (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3] + byte_data[4] + byte_data[5] + byte_data[6]).toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
            }
        }
    }
    private fun setCLIENTID(){
        var pw = et_clent_id.text.toString().trim()
        if(pw.length>=1) {
            var isNumeric = TextUtils.isDigitsOnly(pw)
            if(isNumeric) {
                var byte_data = ByteArray(8)
                byte_data[0] = 0x80.toByte()
                byte_data[1] = 0x0C
                byte_data[2] = 0x04
                var datas = HexFormatUtils.IntToByte(Integer.parseInt(pw))
                byte_data[3]=datas[0]
                byte_data[4]=datas[1]
                byte_data[5]=datas[2]
                byte_data[6]=datas[3]
                byte_data[7] =
                        (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3] + byte_data[4] + byte_data[5] + byte_data[6]).toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
            }
        }
    }
    private fun setJIAMI(){
        var byte_data = ByteArray(9)
        byte_data[0] = 0x80.toByte()
        byte_data[1] = 0x0E
        byte_data[2] = 0x05
        if(radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5){
            byte_data[3] = 0x00
        }else{
            byte_data[3] = 0x01
        }
        byte_data[4] = 0x00
        byte_data[5] = 0x00
        byte_data[6] = 0x00
        when(wifi_client.text.toString()){
            "密钥0"->byte_data[7] = 0x00
            "密钥1"->byte_data[7] = 0x01
            "密钥2"->byte_data[7] = 0x02
            "密钥3"->byte_data[7] = 0x03
            "密钥4"->byte_data[7] = 0x04
            "密钥5"->byte_data[7] = 0x05
        }
        byte_data[8] =
                (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3] + byte_data[4] + byte_data[5] + byte_data[6]+ byte_data[7]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }
    private fun  setBDOnOff(){
        var byte_data = ByteArray(4)
        byte_data[0] = 0x80.toByte()
        if(radioGroup5.checkedRadioButtonId==R.id.radioGroupButton9){
            byte_data[1] = 0x14
        }else{
            byte_data[1] = 0x15
        }
        byte_data[2] = 0x00
        byte_data[3] =
                (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }
    private fun setMQTT_USERNAME(){
        var pw = et_lte_server_username.text.toString().trim().toByteArray()
        if(pw.size>=1) {
            var checksum = 0
                var byte_data = ByteArray( pw.size+4)
                byte_data[0] = 0x80.toByte()
                byte_data[1] = 0x16
                byte_data[2] = pw.size.toByte()
                System.arraycopy(pw, 0, byte_data, 3, pw.size)
                for (i in 0..byte_data.size-2){
                    checksum+=byte_data[i]
                }
                byte_data[byte_data.size-1] = checksum.toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
        }
    }
    private fun setMQTT_PWD(){
        var pw = et_lte_server_pwd.text.toString().trim().toByteArray()
        if(pw.size>=1) {
            var checksum = 0
            var byte_data = ByteArray( pw.size+4)
            byte_data[0] = 0x80.toByte()
            byte_data[1] = 0x17
            byte_data[2] = pw.size.toByte()
            System.arraycopy(pw, 0, byte_data, 3, pw.size)
            for (i in 0..byte_data.size-2){
                checksum+=byte_data[i]
            }
            byte_data[byte_data.size-1] = checksum.toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
    }
    private fun setMQTT_CLIENTID(){
        var pw = et_lte_server_clientID.text.toString().trim().toByteArray()
        if(pw.size>=1) {
            var checksum = 0
            var byte_data = ByteArray( pw.size+4)
            byte_data[0] = 0x80.toByte()
            byte_data[1] = 0x18
            byte_data[2] = pw.size.toByte()
            System.arraycopy(pw, 0, byte_data, 3, pw.size)
            for (i in 0..byte_data.size-2){
                checksum+=byte_data[i]
            }
            byte_data[byte_data.size-1] = checksum.toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
    }
    private fun setMQTT_SUBSCRIBE(){
        var pw = et_lte_server_subscribe.text.toString().trim().toByteArray()
        if(pw.size>=1) {
            var checksum = 0
            var byte_data = ByteArray( pw.size+4)
            byte_data[0] = 0x80.toByte()
            byte_data[1] = 0x19
            byte_data[2] = pw.size.toByte()
            System.arraycopy(pw, 0, byte_data, 3, pw.size)
            for (i in 0..byte_data.size-2){
                checksum+=byte_data[i]
            }
            byte_data[byte_data.size-1] = checksum.toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
    }
    private fun setMQTT_TOPIC(){
        var pw = et_lte_server_pushtopic.text.toString().trim().toByteArray()
        if(pw.size>=1) {
            var checksum = 0
            var byte_data = ByteArray( pw.size+4)
            byte_data[0] = 0x80.toByte()
            byte_data[1] = 0x1A
            byte_data[2] = pw.size.toByte()
            System.arraycopy(pw, 0, byte_data, 3, pw.size)
            for (i in 0..byte_data.size-2){
                checksum+=byte_data[i]
            }
            byte_data[byte_data.size-1] = checksum.toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
    }
    private fun  setMQTT_FLAG(){
        var byte_data = ByteArray(4)
        byte_data[0] = 0x80.toByte()
        if(radioGroupflag.checkedRadioButtonId==R.id.radioGroupButton15){
            byte_data[1] = 0x1B
        }else{
            byte_data[1] = 0x1C
        }
        byte_data[2] = 0x00
        byte_data[3] =
                (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }

    fun BDinit(){
        bdlat.setText("longitude:"+lng+" latitude:"+lat)
        if(QUYUAUTO==10){//自动
            radioGroupButton1test.isChecked=true
            quyull.visibility = View.GONE
        }else{//手动
            radioGroupButton0test.isChecked=true
            quyull.visibility = View.VISIBLE
        }
        radioGroup1test.setOnCheckedChangeListener { radioGroup, i ->
            if (radioGroup1test.checkedRadioButtonId==R.id.radioGroupButton1test)
            {
                quyull.visibility = View.GONE
                radioGroupButton3.isChecked=true
                QUYUAUTO=10
            }else{
                quyull.visibility = View.VISIBLE
                QUYUAUTO=9
            }
        }
        radioGroup1.setOnCheckedChangeListener { radioGroup, i ->
            if (radioGroup1.checkedRadioButtonId==R.id.radioGroupButton0) {
                bdsendll.visibility=View.GONE
                bdsendll2.visibility=View.GONE
                bdsendll3.visibility=View.GONE
            }else{
                bdsendll.visibility=View.VISIBLE
                bdsendll2.visibility=View.VISIBLE
                bdsendll3.visibility=View.VISIBLE
            }
        }
        power_off.setOnClickListener {
            //关机
//            var intent = Intent("android.intent.action.ACTION_REQUEST_SHUTDOWN")
//            intent.putExtra("android.intent.extra.KEY_CONFIRM",false)
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//            sendBroadcast(intent)
            var byte_data = ByteArray(4)
            byte_data[0] = 0x80.toByte()
            byte_data[1] = 0x1D
            byte_data[2] = 0x00
            byte_data[3] =
                    (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
        delete_miyao.setOnClickListener {
            // 创建AlertDialog.Builder对象
            // 创建AlertDialog.Builder对象
            val builder: AlertDialog.Builder = AlertDialog.Builder(this@SettingsTabActivity)
// 设置Dialog的标题
            builder.setTitle("警告！！！")
// 设置Dialog的消息
            builder.setMessage("您确定要删除密钥？")
// 设置确定按钮，并添加点击事件监听器
            builder.setPositiveButton("确定", DialogInterface.OnClickListener { dialog, which ->
                // 用户点击了确定按钮后的操作
                App.MIYAOINDEX.clear()
                var file = File("/data/zxy/rand_outtest1.dat")
                if(file.exists()){
                    file.delete()
                }
            })
// 设置取消按钮，并添加点击事件监听器
            builder.setNegativeButton("取消", DialogInterface.OnClickListener { dialog, which ->
                // 用户点击了取消按钮后的操作
                dialog.dismiss() // 关闭Dialog
            })
// 创建AlertDialog对象并显示
            var dialog: AlertDialog = builder.create()
            dialog.show()

        }
        resetData.setOnClickListener {
// 创建AlertDialog.Builder对象
            // 创建AlertDialog.Builder对象
            val builder: AlertDialog.Builder = AlertDialog.Builder(this@SettingsTabActivity)
// 设置Dialog的标题
            builder.setTitle("警告！！！")
// 设置Dialog的消息
            builder.setMessage("您确定要恢复出厂设置？")
// 设置确定按钮，并添加点击事件监听器
            builder.setPositiveButton("确定", DialogInterface.OnClickListener { dialog, which ->
                // 用户点击了确定按钮后的操作
                var intent = Intent("android.intent.action.FACTORY_RESET")
                intent.setPackage("android")
                intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                intent.putExtra("android.intent.extra.REASON", "MasterClearConfirm")
                intent.putExtra("android.intent.extra.WIPE_EXTERNAL_STORAGE", true)
                intent.putExtra("com.android.internal.intent.extra.WIPE_ESIMS", false)
                sendBroadcast(intent)
            })
// 设置取消按钮，并添加点击事件监听器
            builder.setNegativeButton("取消", DialogInterface.OnClickListener { dialog, which ->
                // 用户点击了取消按钮后的操作
                dialog.dismiss() // 关闭Dialog
            })
// 创建AlertDialog对象并显示
            var dialog: AlertDialog = builder.create()
            dialog.show()


        }
        et_beidou.setText(BDPW.toString())
        if(QUYU==2){
            radioGroupButton3.isChecked=true
        }else{
            radioGroupButton4.isChecked=true
        }
        //自动
        if(AUTO==0){
            radioGroupButton1.isChecked=true
        }else{
            radioGroupButton0.isChecked=true
        }
        et_beidou_id.setText(BDID.toString())
        et_clent_id.setText(CLIENTID.toString())

        //BDONOFF
        if(BDONOFF==0){
            radioGroupButton10.isChecked=true
        }else{
            radioGroupButton9.isChecked=true
        }
        if(MIYAO==0){
            radioGroupButton5.isChecked=true
        }else{
            radioGroupButton6.isChecked=true
            miyao_ll.visibility= View.VISIBLE
            wifi_client.text= "密钥"+MIYAOTYPE
        }
        //set
        set2.setOnClickListener {
//            var pw = et_beidou.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric){
//                    BDPW=Integer.parseInt(pw)
//                    pm.putInt("BDPW",BDPW)
//                }
//            }
            setBDPW()
        }
        set8.setOnClickListener {
//            if(radioGroup2.checkedRadioButtonId==R.id.radioGroupButton3){
//                QUYU = 0x00
//                pm.putInt("QUYU",QUYU)
//            }else{
//                QUYU = 0x01
//                pm.putInt("QUYU",QUYU)
//            }
            setQUYU()
        }
        set9.setOnClickListener {

//            if(radioGroup1.checkedRadioButtonId==R.id.radioGroupButton1){
//                AUTO = 0x00
//                pm.putInt("AUTO",AUTO)
//            }else{
//                AUTO = 0x01
//                pm.putInt("AUTO",AUTO)
//            }
//            Logger.i("AUTO=="+AUTO)
            setModel()
        }

        set10.setOnClickListener {
//            var pw = et_beidou_id.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric) {
//                    BDID = Integer.parseInt(pw)
//                    pm.putInt("BDID",BDID)
//                }
//            }
            setBDID()
        }
        set11.setOnClickListener {
//            var pw = et_clent_id.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric) {
//                    CLIENTID =  Integer.parseInt(pw)
//                    pm.putInt("CLIENTID",CLIENTID)
//                }
//            }
            setCLIENTID()
        }

        set12.setOnClickListener {

//            if(radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5){
//                MIYAO = 0x00
//                pm.putInt("MIYAO",MIYAO)
//            }else{
//                MIYAO = 0x01
//                pm.putInt("MIYAO",MIYAO)
//            }
            setJIAMI()
        }
        radioGroup3.setOnCheckedChangeListener { radioGroup, i ->
            if (radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5)
            {
                miyao_ll.visibility= View.GONE
                Log.i("radioGroup3","00")
            }else{
                Log.i("radioGroup3","11")
                miyao_ll.visibility= View.VISIBLE
            }
        }

        img_left0.setOnClickListener {
            when(wifi_client.text.toString()){
                "密钥0" ->{
                    wifi_client.text= "密钥5"
                }
                "密钥1" ->{
                    wifi_client.text= "密钥0"
                }
                "密钥2" ->{
                    wifi_client.text= "密钥1"
                }
                "密钥3" ->{
                    wifi_client.text= "密钥2"
                }
                "密钥4" ->{
                    wifi_client.text= "密钥3"
                }
                "密钥5" ->{
                    wifi_client.text= "密钥4"
                }
            }
        }

        img_right0.setOnClickListener {
            when(wifi_client.text.toString()){
                "密钥0" ->{
                    wifi_client.text= "密钥1"
                }
                "密钥1" ->{
                    wifi_client.text= "密钥2"
                }
                "密钥2" ->{
                    wifi_client.text= "密钥3"
                }
                "密钥3" ->{
                    wifi_client.text= "密钥4"
                }
                "密钥4" ->{
                    wifi_client.text= "密钥5"
                }
                "密钥5" ->{
                    wifi_client.text= "密钥0"
                }
            }
        }
        set14.setOnClickListener {
//            if(radioGroup5.checkedRadioButtonId==R.id.radioGroupButton9){
//                BDONOFF = 1
//                pm.putInt("BDONOFF",BDONOFF)
//            }else{
//                BDONOFF = 0
//                pm.putInt("BDONOFF",BDONOFF)
//            }
            setBDOnOff()
        }

        enterBD.setOnClickListener {
//            var  pw = et_beidou.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric){
//                    BDPW=Integer.parseInt(pw)
//                    pm.putInt("BDPW",BDPW)
//                }
//            }
            setBDPW()
//            if(radioGroup2.checkedRadioButtonId==R.id.radioGroupButton3){
//                QUYU = 0x00
//                pm.putInt("QUYU",QUYU)
//            }else{
//                QUYU = 0x01
//                pm.putInt("QUYU",QUYU)
//            }
            setQUYU()
//            if(radioGroup1.checkedRadioButtonId==R.id.radioGroupButton1){
//                AUTO = 0x00
//                pm.putInt("AUTO",AUTO)
//            }else{
//                AUTO = 0x01
//                pm.putInt("AUTO",AUTO)
//            }
            setModel()
//            pw = et_beidou_id.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric) {
//                    BDID = Integer.parseInt(pw)
//                    pm.putInt("BDID",BDID)
//                }
//            }
            setBDID()

//            pw = et_clent_id.text.toString().trim()
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric) {
//                    CLIENTID =  Integer.parseInt(pw)
//                    pm.putInt("CLIENTID",CLIENTID)
//                }
//            }
            setCLIENTID()
//            if(radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5){
//                MIYAO = 0x00
//                pm.putInt("MIYAO",MIYAO)
//            }else{
//                MIYAO = 0x01
//                pm.putInt("MIYAO",MIYAO)
//            }
            setJIAMI()
//            if(radioGroup5.checkedRadioButtonId==R.id.radioGroupButton9){
//                BDONOFF = 1
//                pm.putInt("BDONOFF",BDONOFF)
//            }else{
//                BDONOFF = 0
//                pm.putInt("BDONOFF",BDONOFF)
//            }
            setBDOnOff()


        }
    }
    private fun setLTEPW(){
        var pw = et_lte.text.toString().trim()
        if(pw.length>=1) {
            var isNumeric = TextUtils.isDigitsOnly(pw)
            if(isNumeric){
                var  byte_data = ByteArray(8)
                byte_data[0]=0x80.toByte()
                byte_data[1]=0x01
                byte_data[2]=0x04
                var datas = HexFormatUtils.IntToByte(Integer.parseInt(pw))
                byte_data[3]=datas[0]
                byte_data[4]=datas[1]
                byte_data[5]=datas[2]
                byte_data[6]=datas[3]
                byte_data[7]=(byte_data[0]+byte_data[1]+byte_data[2]+byte_data[3]+byte_data[4]+byte_data[5]+byte_data[6]).toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
            }
        }
    }
    private fun setLTEserver(){
        var pw = et_lte_server.text.toString().trim()
        if(pw.length>1) {
            var ips = pw.split(".")
            var  byte_data = ByteArray(8)
            byte_data[0]=0x80.toByte()
            byte_data[1]=0x04
            byte_data[2]=0x04
            byte_data[3]=Integer.parseInt(ips[0]).toByte()
            byte_data[4]=Integer.parseInt(ips[1]).toByte()
            byte_data[5]=Integer.parseInt(ips[2]).toByte()
            byte_data[6]=Integer.parseInt(ips[3]).toByte()
            byte_data[7]=(byte_data[0]+byte_data[1]+byte_data[2]+byte_data[3]+byte_data[4]+byte_data[5]+byte_data[6]).toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
    }
    private fun setLTEport(){
        var pw = et_lte_server_port.text.toString().trim()
        if(pw.length>1) {
            var isNumeric = TextUtils.isDigitsOnly(pw)
            if(isNumeric) {
                var byte_data = ByteArray(8)
                byte_data[0] = 0x80.toByte()
                byte_data[1] = 0x05
                byte_data[2] = 0x04
                var datas = HexFormatUtils.IntToByte(Integer.parseInt(pw))
                byte_data[3]=datas[0]
                byte_data[4]=datas[1]
                byte_data[5]=datas[2]
                byte_data[6]=datas[3]
                byte_data[7] =
                        (byte_data[0] + byte_data[1] + byte_data[2] + byte_data[3] + byte_data[4] + byte_data[5] + byte_data[6]).toByte()
                var intent = Intent(Constant.ACTION_SETTING_MSG)
                intent.putExtra("command",byte_data)
                sendBroadcast(intent)
            }
        }
    }
    private fun  set4GOnOff(){
        var byte_data = ByteArray(4)
        byte_data[0] = 0x80.toByte()
        if(radioGroup4.checkedRadioButtonId==R.id.radioGroupButton7){
            byte_data[1] = 0x10
        }else{
            byte_data[1] = 0x11
        }
        byte_data[2] = 0x00
        byte_data[3] =
                (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }
    private fun  set4GLTEOnOff(){
        var byte_data = ByteArray(4)
        byte_data[0] = 0x80.toByte()
        if(radioGroup6.checkedRadioButtonId==R.id.radioGroupButton11){
            byte_data[1] = 0x12
        }else{
            byte_data[1] = 0x13
        }
        byte_data[2] = 0x00
        byte_data[3] =
                (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
        var intent = Intent(Constant.ACTION_SETTING_MSG)
        intent.putExtra("command",byte_data)
        sendBroadcast(intent)
    }
    fun LTEinit(){
        et_lte.setText(LTEPW.toString())
        et_lte_server.setText(serverURI)
        et_lte_server_port.setText(port)
        et_lte_server_username.setText(username)
        et_lte_server_pwd.setText(pwd)
        et_lte_server_clientID.setText(clientID)
        et_lte_server_subscribe.setText(subscribe)
        et_lte_server_pushtopic.setText(pushtopic)
        MQTT_STATE.setText("MQTT服务器连接："+App.MQTT_STATE)
        if (mqtt_flag.equals("0")){
           radioGroupButton15.isChecked=true
        }else{
            radioGroupButton16.isChecked=true
        }
        //4GONOFF
        if(LTEMODEL==0){
            radioGroupButton8.isChecked=true
        }else{
            radioGroupButton7.isChecked=true
        }
        //4G数据ONOFF
        if(LTEDATA==0){
            radioGroupButton12.isChecked=true
        }else{
            radioGroupButton11.isChecked=true
        }
        //设置
        //4G频率
        set1.setOnClickListener {
            setLTEPW()
        }
        set4.setOnClickListener {
            setLTEserver()
        }

        set5.setOnClickListener {
            setLTEport()
        }

        set13.setOnClickListener {
            set4GOnOff()
        }

        set15.setOnClickListener {
            set4GLTEOnOff()
        }
        set_username.setOnClickListener {
            setMQTT_USERNAME()
        }
        set_pwd.setOnClickListener {
            setMQTT_PWD()
        }
        set_clientID.setOnClickListener {
            setMQTT_CLIENTID()
        }
        set_subscribe.setOnClickListener {
            setMQTT_SUBSCRIBE()
        }
        set_pushtopic.setOnClickListener {
            setMQTT_TOPIC()
        }
        set_flag.setOnClickListener {
            setMQTT_FLAG()
        }
        restartMQTT.setOnClickListener {
            var byte_data = ByteArray(4)
            byte_data[0] = 0x80.toByte()

            byte_data[1] = 0x20

            byte_data[2] = 0x00
            byte_data[3] =
                    (byte_data[0] + byte_data[1] + byte_data[2]).toByte()
            var intent = Intent(Constant.ACTION_SETTING_MSG)
            intent.putExtra("command",byte_data)
            sendBroadcast(intent)
        }
        enterwifi.setOnClickListener {
//            var pw = et_lte.text.toString().trim()
//            Logger.i("4G频率1"+pw)
//            if(pw.length>=1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric){
//                    LTEPW = Integer.parseInt(pw)
//                    pm.putInt("LTEPW",LTEPW)
//                    Logger.i("4G频率"+LTEPW)
//                }
//            }
            setLTEPW()
//            pw = et_lte_server.text.toString().trim()
//            if(pw.length>1) {
//                LTESERVER=pw
//                pm.putString("LTESERVER",LTESERVER)
//            }
            setLTEserver()
//            pw = et_lte_server_port.text.toString().trim()
//            if(pw.length>1) {
//                var isNumeric = TextUtils.isDigitsOnly(pw)
//                if(isNumeric) {
//                    LTESERVER_PORT=Integer.parseInt(pw)
//                    pm.putInt("LTESERVER_PORT",LTESERVER_PORT)
//                }
//            }
            setLTEport()

//            if(radioGroup4.checkedRadioButtonId==R.id.radioGroupButton7){
//                LTEMODEL =1
//                pm.putInt("LTEMODEL",LTEMODEL)
//            }else{
//                LTEMODEL =0
//                pm.putInt("LTEMODEL",LTEMODEL)
//            }

            set4GOnOff()
//            if(radioGroup6.checkedRadioButtonId==R.id.radioGroupButton11){
//                LTEDATA=1
//                pm.putInt("LTEDATA",LTEDATA)
//            }else{
//                LTEDATA=0
//                pm.putInt("LTEDATA",LTEDATA)
//            }
            set4GLTEOnOff()

            setMQTT_USERNAME()
            setMQTT_PWD()
            setMQTT_CLIENTID()
            setMQTT_SUBSCRIBE()
            setMQTT_TOPIC()
            setMQTT_FLAG()
        }
    }
    override fun onTabSelect(position: Int) {
        Logger.i("position=="+position)
    }

    override fun onTabReselect(position: Int) {
        Logger.i("position2=="+position)
    }

    inner class MyPagerAdapter(fm: FragmentManager) : FragmentPagerAdapter(fm) {
        override fun getCount(): Int {
            return 3
        }

        override fun getPageTitle(position: Int): CharSequence? {
            return mTitles.get(position)
        }

        override fun getItem(position: Int): Fragment {
            when(position){
                0->return mBDFragment!!
                1->return mLTEFragment!!
                2->return mWIFIFragment!!
            }
            return mBDFragment!!
        }
    }
    override fun onBackPressed() {
        this@SettingsTabActivity.setResult(Activity.RESULT_OK)
        this@SettingsTabActivity.finish()
      //  super.onBackPressed()
    }
    //手机热点设置后实时更新
    private fun  refreshData(){
        ( mAdapter!!.getItem(vp.currentItem) as BaseFragment).lazyLoad()
    }
}
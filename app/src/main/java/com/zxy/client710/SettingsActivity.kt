package com.zxy.client710

import android.app.Activity
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PreferenceManager
import kotlinx.android.synthetic.main.activity_settings.*

class SettingsActivity : AppCompatActivity() {
    private lateinit var pm: PreferenceManager
    private var LTEPW =0
    private var BDPW =0
    private var WIFIPW =0
    private var LTESERVER =""
    private var LTESERVER_PORT =0
    private var WIFISERVER =""
    private var WIFISERVER_PORT =0
    private var QUYU = -1
    private var AUTO =-1
    private var BDID =10000
    private var CLIENTID =10000000
    private var MIYAO =-1
    private var MIYAOTYPE =-1
    private var LTEMODEL =1//1开启 0关闭
    private var LTEDATA =1
    private var BDONOFF =1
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
        setContentView(R.layout.activity_settings)
        initView()
    }

    private fun initView() {
        pm = PreferenceManager.getInstance(this@SettingsActivity)
        LTEPW = pm.getInt("LTEPW")
        BDPW = pm.getInt("BDPW")
        WIFIPW=pm.getInt("WIFIPW2")
        LTESERVER=pm.getPackage("LTESERVER")
        LTESERVER_PORT = pm.getInt("LTESERVER_PORT")
        WIFISERVER = pm.getPackage("WIFISERVER")
        WIFISERVER_PORT = pm.getInt("WIFISERVER_PORT")
        QUYU = pm.getInt("QUYU")
        AUTO = pm.getInt("AUTO")
        BDID =  pm.getInt("BDID")
        CLIENTID = pm.getInt("CLIENTID")
        MIYAO = pm.getInt("MIYAO")
        MIYAOTYPE = pm.getInt("MIYAOTYPE")
        LTEMODEL = pm.getInt("LTEMODEL")
        LTEDATA = pm.getInt("LTEDATA")
        BDONOFF = pm.getInt("BDONOFF")
        et_lte.setText(LTEPW.toString())
        et_beidou.setText(BDPW.toString())
        et_wifi.setText(WIFIPW.toString())
        et_lte_server.setText(LTESERVER)
        et_lte_server_port.setText(LTESERVER_PORT.toString())
        et_wifi_server.setText(WIFISERVER)
        et_wifi_server_port.setText(WIFISERVER_PORT.toString())
        if(QUYU==0){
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
        if(MIYAO==0){
            radioGroupButton5.isChecked=true
        }else{
            radioGroupButton6.isChecked=true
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
        //BDONOFF
        if(BDONOFF==0){
            radioGroupButton10.isChecked=true
        }else{
            radioGroupButton9.isChecked=true
        }
//设置
        //4G频率
        set1.setOnClickListener {
            var pw = et_lte.text.toString().trim()
            Logger.i("4G频率1"+pw)
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    LTEPW = Integer.parseInt(pw)
                    pm.putInt("LTEPW",LTEPW)
                    Logger.i("4G频率"+LTEPW)
                }
            }
        }
        set2.setOnClickListener {
            var pw = et_beidou.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    BDPW=Integer.parseInt(pw)
                    pm.putInt("BDPW",BDPW)
                }
            }
        }
        set3.setOnClickListener {
            var pw = et_wifi.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    WIFIPW = Integer.parseInt(pw)
                    pm.putInt("WIFIPW2",WIFIPW)
                }
            }
        }
        set4.setOnClickListener {
            var pw = et_lte_server.text.toString().trim()
            if(pw.length>1) {
                LTESERVER=pw
                pm.putString("LTESERVER",LTESERVER)
            }
        }

        set5.setOnClickListener {
            var pw = et_lte_server_port.text.toString().trim()
            if(pw.length>1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    LTESERVER_PORT=Integer.parseInt(pw)
                    pm.putInt("LTESERVER_PORT",LTESERVER_PORT)
                }
            }
        }

        set6.setOnClickListener {
            var pw = et_wifi_server.text.toString().trim()
            if(pw.length>1) {
                WIFISERVER=pw
                pm.putString("WIFISERVER",WIFISERVER)
            }
        }

        set7.setOnClickListener {
            var pw = et_wifi_server_port.text.toString().trim()
            if(pw.length>1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    WIFISERVER_PORT=Integer.parseInt(pw)
                    pm.putInt("WIFISERVER_PORT",WIFISERVER_PORT)
                }
            }
        }
        set8.setOnClickListener {
            if(radioGroup2.checkedRadioButtonId==R.id.radioGroupButton3){
               QUYU = 0x00
                pm.putInt("QUYU",QUYU)
            }else{
                QUYU = 0x01
                pm.putInt("QUYU",QUYU)
            }

        }
        set9.setOnClickListener {

            if(radioGroup1.checkedRadioButtonId==R.id.radioGroupButton0){
                AUTO = 0x00
                pm.putInt("AUTO",AUTO)
            }else{
                AUTO = 0x01
                pm.putInt("AUTO",AUTO)
            }

        }
        set10.setOnClickListener {
            var pw = et_beidou_id.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    BDID = Integer.parseInt(pw)
                    pm.putInt("BDID",BDID)
                }
            }
        }
        set11.setOnClickListener {
            var pw = et_clent_id.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                 CLIENTID =  Integer.parseInt(pw)
                    pm.putInt("CLIENTID",CLIENTID)
                }
            }
        }

        set12.setOnClickListener {

            if(radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5){
                MIYAO = 0x00
                pm.putInt("MIYAO",MIYAO)
            }else{
                MIYAO = 0x01
                pm.putInt("MIYAO",MIYAO)
            }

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
                "密钥1" ->{
                    wifi_client.text= "密钥5"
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
                    wifi_client.text= "密钥1"
                }
            }
        }
        set13.setOnClickListener {
            if(radioGroup4.checkedRadioButtonId==R.id.radioGroupButton7){
               LTEMODEL =1
                pm.putInt("LTEMODEL",LTEMODEL)
            }else{
               LTEMODEL =0
                pm.putInt("LTEMODEL",LTEMODEL)
            }
        }
        set14.setOnClickListener {
            if(radioGroup5.checkedRadioButtonId==R.id.radioGroupButton9){
                BDONOFF = 1
                pm.putInt("BDONOFF",BDONOFF)
            }else{
                pm.putInt("BDONOFF",BDONOFF)
            }
        }
        set15.setOnClickListener {
            if(radioGroup6.checkedRadioButtonId==R.id.radioGroupButton11){
               LTEDATA=1
                pm.putInt("LTEDATA",LTEDATA)
            }else{
                LTEDATA=0
                pm.putInt("LTEDATA",LTEDATA)
            }
        }
        enterwifi.setOnClickListener {
            //确定
            var pw = et_lte.text.toString().trim()
            Logger.i("4G频率1"+pw)
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    LTEPW = Integer.parseInt(pw)
                    pm.putInt("LTEPW",LTEPW)
                    Logger.i("4G频率"+LTEPW)
                }
            }
             pw = et_beidou.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    BDPW=Integer.parseInt(pw)
                    pm.putInt("BDPW",BDPW)
                }
            }
             pw = et_wifi.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric){
                    WIFIPW = Integer.parseInt(pw)
                    pm.putInt("WIFIPW2",WIFIPW)
                }
            }
             pw = et_lte_server.text.toString().trim()
            if(pw.length>1) {
                LTESERVER=pw
                pm.putString("LTESERVER",LTESERVER)
            }

             pw = et_lte_server_port.text.toString().trim()
            if(pw.length>1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    LTESERVER_PORT=Integer.parseInt(pw)
                    pm.putInt("LTESERVER_PORT",LTESERVER_PORT)
                }
            }
             pw = et_wifi_server.text.toString().trim()
            if(pw.length>1) {
                WIFISERVER=pw
                pm.putString("WIFISERVER",WIFISERVER)
            }
             pw = et_wifi_server_port.text.toString().trim()
            if(pw.length>1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    WIFISERVER_PORT=Integer.parseInt(pw)
                    pm.putInt("WIFISERVER_PORT",WIFISERVER_PORT)
                }
            }
            if(radioGroup2.checkedRadioButtonId==R.id.radioGroupButton3){
                QUYU = 0x00
                pm.putInt("QUYU",QUYU)
            }else{
                QUYU = 0x01
                pm.putInt("QUYU",QUYU)
            }

            if(radioGroup1.checkedRadioButtonId==R.id.radioGroupButton0){
                AUTO = 0x00
                pm.putInt("AUTO",AUTO)
            }else{
                AUTO = 0x01
                pm.putInt("AUTO",AUTO)
            }
             pw = et_beidou_id.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    BDID = Integer.parseInt(pw)
                    pm.putInt("BDID",BDID)
                }
            }

             pw = et_clent_id.text.toString().trim()
            if(pw.length>=1) {
                var isNumeric = TextUtils.isDigitsOnly(pw)
                if(isNumeric) {
                    CLIENTID =  Integer.parseInt(pw)
                    pm.putInt("CLIENTID",CLIENTID)
                }
            }
            if(radioGroup3.checkedRadioButtonId==R.id.radioGroupButton5){
                MIYAO = 0x00
                pm.putInt("MIYAO",MIYAO)
            }else{
                MIYAO = 0x01
                pm.putInt("MIYAO",MIYAO)
            }

            if(radioGroup4.checkedRadioButtonId==R.id.radioGroupButton7){
                LTEMODEL =1
                pm.putInt("LTEMODEL",LTEMODEL)
            }else{
                LTEMODEL =0
                pm.putInt("LTEMODEL",LTEMODEL)
            }

            if(radioGroup5.checkedRadioButtonId==R.id.radioGroupButton9){
                BDONOFF = 1
                pm.putInt("BDONOFF",BDONOFF)
            }else{
                pm.putInt("BDONOFF",BDONOFF)
            }

            if(radioGroup6.checkedRadioButtonId==R.id.radioGroupButton11){
                LTEDATA=1
                pm.putInt("LTEDATA",LTEDATA)
            }else{
                LTEDATA=0
                pm.putInt("LTEDATA",LTEDATA)
            }

            this@SettingsActivity.setResult(Activity.RESULT_OK)
            this@SettingsActivity.finish()
        }
        canclewifi.setOnClickListener {
            //取消
            this@SettingsActivity.setResult(Activity.RESULT_OK)
            this@SettingsActivity.finish()
        }
    }

}
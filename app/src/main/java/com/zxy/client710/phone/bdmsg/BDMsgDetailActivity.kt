package com.zxy.client710.phone.bdmsg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.zxy.ase_model.JniUtils
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.phone.adapter.ChatsAdapter
import com.zxy.client710.phone.bean.BDMsg
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinUtils
import com.zxy.client710.utils.PreferenceManager
import kotlinx.android.synthetic.main.activity_msg_detail.*
import kotlinx.android.synthetic.main.cityselect_view_search.*
import kotlinx.android.synthetic.main.msg_edit2.*
import kotlinx.android.synthetic.main.msg_editbd.*

@ExperimentalStdlibApi
class BDMsgDetailActivity : AppCompatActivity() {
    lateinit var msg: BDMsg
    lateinit var adapter:ChatsAdapter
    private lateinit var  dbutil: DataUtil
    private var pd = "2"
    private var rz = "1"
    private var code = "3"
    private var bdpw =60//频度
    private lateinit var pm: PreferenceManager
    private var MIYAO =-1
    private var MIYAOTYPE =-1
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
        setContentView(R.layout.activity_bdmsg_detail)
        msg = intent.getSerializableExtra(Constant.ACTION_MSG_DETAIL) as BDMsg
        pm = PreferenceManager.getInstance(this@BDMsgDetailActivity)
        MIYAO = pm.getIntMIYAO("MIYAO")
        MIYAOTYPE = pm.getIntMIYAO("MIYAOTYPE")
        if(MIYAOTYPE>App.MIYAOINDEX.size-1){
            MIYAOTYPE=0
        }
        pd =pm.getPackage("BDPD")
        if(pd==null||pd.equals("null")){
            pd = "2"
        }
        Logger.i("msg="+msg.phone)
        registerReceivers()
        initView()
    }

    private fun initView() {
        dbutil = DataUtil()
        initSpt()
        var datas = msg.msg.split("##")
        var times = msg.time.split("##")
        main_title_num.setText(msg.phone)
        adapter = ChatsAdapter(this@BDMsgDetailActivity,datas,times)
        var layoutManager =  LinearLayoutManager(this@BDMsgDetailActivity);
        recycler_msgdetail.layoutManager = layoutManager
        recycler_msgdetail.adapter = adapter

        //文字框输入监听
        et_search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence,
                start: Int,
                before: Int,
                count: Int
            ) {
            }

            override fun afterTextChanged(s: Editable) {
                val keyword = s.toString()
                edt_num.setText("输入长度:"+keyword.length)
                if (TextUtils.isEmpty(keyword)) {
                    iv_search_clear.setVisibility(View.GONE)

                } else {
                    iv_search_clear.setVisibility(View.VISIBLE)
                }
            }
        })
        iv_search_clear.setOnClickListener {

            iv_search_clear.setVisibility(View.GONE)
            var cont= et_search.text.toString()
            et_search.setText("");
            //发送
            var bytecont =ByteArray(1)
            //
            if(code.equals("1")){
                //汉字
                bytecont =  HexFormatUtils.ChineseToBytes(cont)
            }else if(code.equals("2")){
                //数字
                bytecont = cont.toByteArray()
            }else{
                //混合
                bytecont = HexFormatUtils.ChineseToBytes(cont)
            }
            var cutLength = 32//分包固定字节长度
            if(MIYAO==1){
//                Log.i("callTTYS2","加密：")
//                var rand_dat = "/data/zxy/rand_outtest1.dat"
//                  Log.i("源数据",HexFormatUtils.encodeHexStr(bytecont))
//               bytecont = JniUtils.enc_data(rand_dat, bytecont,bytecont.size,"1234567890abcedf")
//                Log.i("jiami",HexFormatUtils.encodeHexStr(bytecont))
//                var ix2 =  JniUtils.dec_data(rand_dat, bytecont,bytecont.size,"1234567890abcedf")
//                Log.i("jiemi",HexFormatUtils.encodeHexStr(ix2))
                cutLength = 32+4//加密多4byte
            }
            var datascut = HexFormatUtils.cutData(bytecont,(App.BDDATAPACKLENGTH-cutLength*2)/2,MIYAO,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            if(datascut.size>50){
                Toast.makeText(this@BDMsgDetailActivity,"数据太大,不允许发送", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            App.commandSerialPortS0Back.clear()
            //组合包
          //  var head: ByteArray = ("\$"+"CCTCQ,"+msg.phone+",$pd,$rz,$code,").encodeToByteArray()
           // var end: ByteArray = ",0".encodeToByteArray()
            for(i in 0..datascut.size-1) {
                //长报文组装
                var packdataLong = ByteArray(32)
                if (i==0){
                    App.BDPACKINDEX++
                    if(App.BDPACKINDEX>255){
                        App.BDPACKINDEX=1
                    }
                    pm.putInt("BDPACKINDEX", App.BDPACKINDEX)
                    packdataLong = BDpackUtils.CalculatePack(MIYAO,MIYAOTYPE,bdpw,datascut.size,datascut[i].size,".txt",false)

                }else{
                    packdataLong = BDpackUtils.CalculatePackSecond(MIYAO,MIYAOTYPE,bdpw,datascut.size,datascut[i].size,i+1)
                }

                var headstr = /*"A4"+*/HexFormatUtils.encodeHexStr(packdataLong,false)+HexFormatUtils.encodeHexStr( datascut[i],false)//包头
                var cmd = ("\$"+"CCTCQ,"+msg.phone+",$pd,$rz,$code,")+headstr+ ",0"
                var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                var checkar = ByteArray(1)
                checkar[0]=checksum
                var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
                //添加到发送队列
                App.commandSerialPortS0.add(cmdcheck)
                //备份
                App.commandSerialPortS0Back.add(cmdcheck)
                //内容
              // var commcut = ByteArray(datascut[i].size+24)

              // System.arraycopy(packdataLong, 0, commcut, 0, packdataLong.size)
              // System.arraycopy(datascut[i], 0, commcut, packdataLong.size, datascut[i].size)

              // Log.i("zxycutbm", HexFormatUtils.encodeHexStr(commcut))

              // var packdata = ByteArray(head.size + end.size + commcut.size)
              // System.arraycopy(head, 0, packdata, 0, head.size)
              // System.arraycopy(commcut, 0, packdata, head.size, commcut.size)
              // System.arraycopy(end, 0, packdata, head.size + commcut.size, end.size)
              // Log.i("zxycutbb", HexFormatUtils.encodeHexStr(packdata))
              // var checksum = HexFormatUtils.generateChecksum(packdata)
              // Log.i("zxycutbc", "checksum="+checksum)
              // //*checksum
              // var checkbytes = ("*" + HexFormatUtils.hexStringtoString(checksum.toInt()) + "\r\n").encodeToByteArray()
              // Log.i("zxycutbd", HexFormatUtils.encodeHexStr(checkbytes))

              // var packdatacheck = ByteArray(packdata.size + 5)
              // System.arraycopy(packdata, 0, packdatacheck, 0, packdata.size)
              // System.arraycopy(checkbytes, 0, packdatacheck, packdata.size, checkbytes.size)
              // Log.i("zxycutbe", HexFormatUtils.encodeHexStr(packdatacheck))
              // //添加到发送队列
              // App.commandSerialPortS0.add(packdatacheck)
              // //备份
              // App.commandSerialPortS0Back.add(packdatacheck)
            }

            msg.msg =msg.msg+"##**"+cont
            msg.time=msg.time+"##"+ DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()

        }

    }
    fun initSpt(){
        var adapter = ArrayAdapter.createFromResource(
            this,
            R.array.spt1_options, android.R.layout.simple_spinner_item
        )
        // 设置下拉菜单样式
        // 设置下拉菜单样式
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // 将适配器与Spinner绑定
        // 将适配器与Spinner绑定
        spinner1.setAdapter(adapter)
        if(pm.getInt("SPT1")==10){
            spinner1.setSelection(0)
        }else {
            spinner1.setSelection(pm.getInt("SPT1"))
        }
        spinner1.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                if(position==0){
                    rz = "1"
                }else{
                    rz = "2"
                }
            }

        }
        adapter = ArrayAdapter.createFromResource(
            this,
            R.array.spt2_options, android.R.layout.simple_spinner_item
        )
        // 设置下拉菜单样式
        // 设置下拉菜单样式
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // 将适配器与Spinner绑定
        // 将适配器与Spinner绑定
        spinner2.setAdapter(adapter)
        if(pm.getInt("SPT2")==10){
            spinner2.setSelection(0)
        }else {
            spinner2.setSelection(pm.getInt("SPT2"))
        }
        spinner2.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                if(position==0){
                    pd = "2"
                    pm.putString("BDPD",pd)
                }else if(position==1){
                    pd = "3"
                    pm.putString("BDPD",pd)
                }else{
                    pd = "4"
                    pm.putString("BDPD",pd)
                }
            }

        }

        adapter = ArrayAdapter.createFromResource(
            this,
            R.array.spt3_options, android.R.layout.simple_spinner_item
        )
        // 设置下拉菜单样式
        // 设置下拉菜单样式
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // 将适配器与Spinner绑定
        // 将适配器与Spinner绑定
        spinner3.setAdapter(adapter)
        if(pm.getInt("SPT3")==10){
            spinner3.setSelection(2)
        }else {
            spinner3.setSelection(pm.getInt("SPT3"))
        }
        spinner3.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                if(position==0){
                    code = "1"
                }else if(position==1){
                    code = "2"
                }else{
                    code = "3"
                }
            }

        }
    }
    private fun registerReceivers() {
        var filter =  IntentFilter()
        filter.addAction(Constant.ACTION_BDMSG)//
        registerReceiver(msgReceiver, filter)
    }
    //brocast
    var msgReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context, intent: Intent) {
            var state = intent.getIntExtra(Constant.ACTION_BDMSG_EXT,-1)
            if(state==0){
                //发送成功，保存数据
                dbutil.updateData_BDMsg(msg)
                var datas = msg.msg.split("##")
                var times = msg.time.split("##")
                adapter.updateData(datas,times,true)
                Logger.i("保存msg")
            }
            else if (state==1){
                //收到新消息
                var phone = intent.getStringExtra(Constant.ACTION_CALL_EXT_NUM)
                if (phone.equals(msg.phone)){
                    //更新当前消息
                    msg= dbutil.searchBDMsg(phone!!)[0]
                    var datas = msg.msg.split("##")
                    var times = msg.time.split("##")
                    adapter.updateData(datas,times,true)
                    Logger.i("更新msg")
                }
            }
        }
    }

    override fun onDestroy() {
        unregisterReceiver(msgReceiver)
        super.onDestroy()
    }
}
package com.zxy.client710.phone.bdmsg

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.zxy.ase_model.JniUtils
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.phone.adapter.ContactsListAdapter
import com.zxy.client710.phone.bean.BDMsg
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.ConstactWindow
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PreferenceManager
import kotlinx.android.synthetic.main.activity_edit_msg.*
import kotlinx.android.synthetic.main.msg_edit.*
import kotlinx.android.synthetic.main.msg_edit2.*
import kotlinx.android.synthetic.main.msg_editbd.*


@ExperimentalStdlibApi
class BDEditMsgActivity : AppCompatActivity() {
    private lateinit var  mAllCities: List<Contacts>
    private lateinit var  dbutil: DataUtil
    lateinit var   msgList:MutableList<BDMsg>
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
                //    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                //    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(R.layout.activity_edit_bdmsg)
        openKeyBord(et_msg,this@BDEditMsgActivity)
        pm = PreferenceManager.getInstance(this@BDEditMsgActivity)
        MIYAO = pm.getIntMIYAO("MIYAO")
        MIYAOTYPE = pm.getIntMIYAO("MIYAOTYPE")
        if(MIYAOTYPE>App.MIYAOINDEX.size-1){
            MIYAOTYPE=0
        }
        pd =pm.getPackage("BDPD")
        if(pd==null||pd.equals("null")){
            pd = "2"
        }
        init()
    }

    private fun init() {
        initSpt()
        //文字框输入监听
        et_msg.addTextChangedListener(object : TextWatcher {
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
                    iv_search_send.setVisibility(View.GONE)

                } else {
                    iv_search_send.setVisibility(View.VISIBLE)

                }
            }
        })
        Handler().postDelayed(Runnable {
            et_msg.requestFocus()
        },500)
        iv_search_add.setOnClickListener {
            //打开联系人
            closeKeyBord(et_msg,this@BDEditMsgActivity)
            showPoupmenu(it,mAllCities)
        }
        //adapter
        dbutil= DataUtil()
        mAllCities = dbutil.queryData_ContactsByISBD("true")
        msgList = dbutil.queryData_BDMsg().toMutableList()
        iv_search_send.setOnClickListener {
            //发送
            var cont= et_msg.text.toString()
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
//return@setOnClickListener
            var datascut = HexFormatUtils.cutData(bytecont,(App.BDDATAPACKLENGTH-cutLength*2)/2,MIYAO,String(App.MIYAOINDEX.get(MIYAOTYPE)))
            if(datascut.size>50){
                Toast.makeText(this@BDEditMsgActivity,"数据太大,不允许发送",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            App.commandSerialPortS0Back.clear()
        if(select.size>0){
            for (i in 0..select.size-1){
                var cons = select.get(i)
                //组合包
              //  var head: ByteArray = ("\$"+"CCTCQ,$cons,$pd,$rz,$code,").encodeToByteArray()
             //   var end: ByteArray = ",0".encodeToByteArray()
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

                    Log.i("TESTBDpack","packdataLong="+HexFormatUtils.formatHexString(packdataLong))
                    var headstr = /*"A4"+*/HexFormatUtils.encodeHexStr(packdataLong,false)+HexFormatUtils.encodeHexStr( datascut[i],false)//包头
                    Log.i("TESTBDpack","headstr="+headstr)
                    var cmd = ("\$"+"CCTCQ,$cons,$pd,$rz,$code,")+headstr+ ",0"
                    var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                    var checkar = ByteArray(1)
                    checkar[0]=checksum
                    var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
                     //添加到发送队列
                     App.commandSerialPortS0.add(cmdcheck)
                     //备份
                     App.commandSerialPortS0Back.add(cmdcheck)
                }
//2024/7/25 14:40:15 发送【通信申请】:$CCTCQ,15950062,2,1,2,1234567890,0*4A
//反馈信息:$BDFKI,080146,TCQ,N,1,13*5E
//发射失败：频率未到!请等待13秒。
//2024/7/25 14:40:58 发送【通信申请】:$CCTCQ,15950062,2,1,2,1234567890,0*4A
//反馈信息:$BDFKI,080229,TCQ,Y,,60*76
//发射成功！
//请等待60秒。
                //保存消息
               var  msgs= dbutil.searchBDMsg(cons.phone)
                if(msgs!=null&&msgs.size>0){
                    var msg = msgs[0]
                    if(msg!=null){
                        //追加数据
                        msg.msg =msg.msg+"##**"+cont
                        msg.time=msg.time+"##"+ DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                        dbutil.updateData_BDMsg(msg)
                    }else{//新建
                        var msg = BDMsg(cons.phone,"**"+cont, DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString(),true)
                        dbutil.insertData_BDMsg(msg)
                    }
                }else{
                    //新建
                    var msg = BDMsg(cons.phone,"**"+cont, DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString(),true)
                    dbutil.insertData_BDMsg(msg)
                }
            }
            select.clear()
            Toast.makeText(this,"已发送",Toast.LENGTH_SHORT).show()

            Handler().postDelayed(Runnable {
                closeKeyBord(et_msg,this@BDEditMsgActivity)
                this.finish()
            },1000)
        }else{
            var num = et_search.text.toString().trim()
            if (num.length>0){
                //组合包
              //  var head: ByteArray = ("\$"+"CCTCQ,$num,$pd,$rz,$code,").encodeToByteArray()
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
                    Log.i("TESTBDpack","packdataLong="+HexFormatUtils.formatHexString(packdataLong))
                    var headstr = /*"A4"+*/HexFormatUtils.encodeHexStr(packdataLong,false)+HexFormatUtils.encodeHexStr( datascut[i],false)//包头
                    Log.i("TESTBDpack","headstr="+headstr)
                    var cmd = ("\$"+"CCTCQ,$num,$pd,$rz,$code,")+headstr+ ",0"
                    var checksum = HexFormatUtils.generateChecksum(cmd.encodeToByteArray())
                    var checkar = ByteArray(1)
                    checkar[0]=checksum
                    var cmdcheck = (cmd+"*"+HexFormatUtils.encodeHexStr(checkar,false)+"\r\n").encodeToByteArray()
                    //添加到发送队列
                    App.commandSerialPortS0.add(cmdcheck)
                    //备份
                    App.commandSerialPortS0Back.add(cmdcheck)

                }
                //保存消息
                var  msgs= dbutil.searchBDMsg(num)
                if(msgs!=null&&msgs.size>0){
                    var msg = msgs[0]
                    if(msg!=null){
                        //追加数据
                        msg.msg =msg.msg+"##**"+cont
                        msg.time=msg.time+"##"+ DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                        dbutil.updateData_BDMsg(msg)
                    }else{//新建
                        var msg = BDMsg(num,"**"+cont, DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString(),true)
                        dbutil.insertData_BDMsg(msg)
                    }
                }else{
                    //新建
                    var msg = BDMsg(num,"**"+cont, DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString(),true)
                    dbutil.insertData_BDMsg(msg)
                }
             //   Toast.makeText(this,"已发送",Toast.LENGTH_SHORT).show()
                Handler().postDelayed(Runnable {
                    closeKeyBord(et_msg,this@BDEditMsgActivity)
                    this.finish()
                },1000)
            }else {
                Toast.makeText(this, "请选择联系人", Toast.LENGTH_SHORT).show()
            }
        }
        }
        stop_msg.setOnClickListener {
            select.clear()
            this@BDEditMsgActivity.finish()
        }
    }

    var select = ArrayList<Contacts>()
    var popmenu: ConstactWindow?=null
    private fun showPoupmenu(v: View?, mAllCities: List<Contacts>) {
        if (popmenu==null) {
            popmenu = ConstactWindow(
                this@BDEditMsgActivity,
                mAllCities,
                object : ContactsListAdapter.OnCityClickListener {
                    override fun onLocateClick(view: View?, contacts: Contacts?) {
                    }

                    override fun onCityClick(contacts: Contacts?) {
                        Logger.i("onCityClick" + contacts!!.name)
                        select.add(contacts)
                        et_search.setText(et_search.text.toString()+contacts.name+";")
                        popmenu!!.dismiss()

                    }

                })
        }
        popmenu!!.showAsDropDown(v,40,30)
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
        spinner1.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                var selectedItem: String = parent.getItemAtPosition(position).toString()
                Logger.i("selectedItem="+selectedItem+"---"+position)
                pm.putInt("SPT1",position)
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
        spinner2.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                var selectedItem: String = parent.getItemAtPosition(position).toString()
                Logger.i("selectedItem="+selectedItem+"---"+position)
                pm.putInt("SPT2",position)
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
        spinner3.onItemSelectedListener = object :AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(p0: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>, p1: View?, position: Int, p3: Long) {
                var selectedItem: String = parent.getItemAtPosition(position).toString()
                Logger.i("selectedItem="+selectedItem+"---"+position)
                pm.putInt("SPT3",position)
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
    /**
     * 打卡软键盘
     */
    fun openKeyBord(mEditText: EditText, mContext: Context) {
        val imm = mContext.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(mEditText, InputMethodManager.RESULT_SHOWN)
        imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY)
    }

    /**
     * 关闭软键盘
     */
    fun closeKeyBord(mEditText: EditText, mContext: Context) {
        val imm = mContext.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(mEditText.windowToken, 0)
        Log.i("TAG","close1")
    }


}
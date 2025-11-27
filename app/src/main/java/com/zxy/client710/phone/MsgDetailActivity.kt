package com.zxy.client710.phone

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
import android.view.View
import android.view.WindowManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.phone.adapter.ChatsAdapter
import com.zxy.client710.phone.bean.Msg
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinUtils
import kotlinx.android.synthetic.main.activity_msg_detail.*
import kotlinx.android.synthetic.main.cityselect_view_search.*
import kotlinx.android.synthetic.main.msg_edit2.*

class MsgDetailActivity : AppCompatActivity() {
    lateinit var msg:Msg
    lateinit var adapter:ChatsAdapter
    private lateinit var  dbutil: DataUtil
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
        setContentView(R.layout.activity_msg_detail)
        msg = intent.getSerializableExtra(Constant.ACTION_MSG_DETAIL) as Msg
        Logger.i("msg="+msg.phone)
        registerReceivers()
        initView()
    }

    private fun initView() {
        dbutil = DataUtil()
        var datas = msg.msg.split("##")
        var times = msg.time.split("##")
        main_title_num.setText(msg.phone)
        adapter = ChatsAdapter(this@MsgDetailActivity,datas,times)
        var layoutManager =  LinearLayoutManager(this@MsgDetailActivity);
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
           // var cont= et_search.text.toString()
            var cont=HexFormatUtils. encodeHexStrsplit(et_msg.text.toString())
            for (i in 0..cont.size-1){
                var data = PinyinUtils.stringToUCS2(cont[i])
                et_search.setText("");
                var sdata= HexFormatUtils.encodeHexStr(data).toUpperCase()
                Logger.i("sdata="+sdata+PinyinUtils.Ucs2ToString(data))
                //发送
                var command0="AT+CMGF=1"+";\r\n"
                var command1 = "AT+CSMP=17,167,0,8"+";\r\n"
                var command2="AT+CSCS=UCS2"+";\r\n"
                var command3 ="AT+CMGS="+msg.phone+";\r\n"
                var command4=sdata+"\u001A"
                App.commandSerialPort.add(command0)
                App.commandSerialPort.add(command1)
                App.commandSerialPort.add(command2)
                App.commandSerialPort.add(command3)
                App.commandSerialPort.add(command4)
                if (i==0){
                    msg.msg =msg.msg+"##**"+et_msg.text.toString()
                    msg.time=msg.time+"##"+ DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                }
            }
            /*
            var data = PinyinUtils.stringToUCS2(cont)
            et_search.setText("");
           var sdata= HexFormatUtils.encodeHexStr(data).toUpperCase()
            Logger.i("sdata="+sdata+PinyinUtils.Ucs2ToString(data))
            //发送
            var command0="AT+CMGF=1"+";\r\n"
            var command1 = "AT+CSMP=17,167,0,8"+";\r\n"
            var command2="AT+CSCS=UCS2"+";\r\n"
            var command3 ="AT+CMGS="+msg.phone+";\r\n"
            var command4=sdata+"\u001A"
            App.commandSerialPort.add(command0)
            App.commandSerialPort.add(command1)
            App.commandSerialPort.add(command2)
            App.commandSerialPort.add(command3)
            App.commandSerialPort.add(command4)
            msg.msg =msg.msg+"##**"+cont
            msg.time=msg.time+"##"+ DateFormat.format("yy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
*/
        }

    }

    private fun registerReceivers() {
        var filter =  IntentFilter()
        filter.addAction(Constant.ACTION_MSG)//监听wifi是开关变化的状态
        registerReceiver(msgReceiver, filter)
    }
    //brocast
    var msgReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context, intent: Intent) {
            var state = intent.getIntExtra(Constant.ACTION_MSG_EXT,-1)
            if(state==0){
                //发送成功，保存数据
                dbutil.updateData_Msg(msg)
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
                    msg= dbutil.searchMsg(phone!!)[0]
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
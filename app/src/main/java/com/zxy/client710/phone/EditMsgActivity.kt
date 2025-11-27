package com.zxy.client710.phone

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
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
import android.widget.EditText
import android.widget.Toast
import com.zxy.client710.App
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.phone.adapter.ContactsListAdapter
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.bean.Msg
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.ConstactWindow
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinUtils
import kotlinx.android.synthetic.main.activity_edit_msg.*
import kotlinx.android.synthetic.main.msg_edit.*
import kotlinx.android.synthetic.main.msg_edit.et_search
import kotlinx.android.synthetic.main.msg_edit2.*

class EditMsgActivity : AppCompatActivity() {
    private lateinit var  mAllCities: List<Contacts>
    private lateinit var  dbutil: DataUtil
    lateinit var   msgList:MutableList<Msg>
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
        setContentView(R.layout.activity_edit_msg)
        var nump = intent.getStringExtra("nump")
        if(nump!=null){
            et_search.setText(nump!!)
        }
        openKeyBord(et_msg,this@EditMsgActivity)
        init()
    }

    private fun init() {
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
            closeKeyBord(et_msg,this@EditMsgActivity)
            showPoupmenu(it,mAllCities)
        }
        //adapter
        dbutil= DataUtil()
        mAllCities = dbutil.queryData_ContactsByISBD("false")
        msgList = dbutil.queryData_Msg().toMutableList()
        iv_search_send.setOnClickListener {
            //发送
            var cont=HexFormatUtils. encodeHexStrsplit(et_msg.text.toString())
            for (j in 0..cont.size-1) {
                var data = PinyinUtils.stringToUCS2(cont[j])
//            et_search.setText("");
                var sdata = HexFormatUtils.encodeHexStr(data).toUpperCase()
                Logger.i("sdata=" + sdata + PinyinUtils.Ucs2ToString(data))
                if (select.size > 0) {
                    for (i in 0..select.size - 1) {
                        var cons = select.get(i)
                        var command0 = "AT+CMGF=1" + ";\r\n"
                        var command1 = "AT+CSMP=17,167,0,8" + ";\r\n"
                        var command2 = "AT+CSCS=UCS2" + ";\r\n"
                        var command3 = "AT+CMGS=" + cons.phone + ";\r\n"
                        var command4 = sdata + "\u001A"
                        App.commandSerialPort.add(command0)
                        App.commandSerialPort.add(command1)
                        App.commandSerialPort.add(command2)
                        App.commandSerialPort.add(command3)
                        App.commandSerialPort.add(command4)
                        if (j==0) {
                            //保存消息
                            var msgs = dbutil.searchMsg(cons.phone)
                            if (msgs != null && msgs.size > 0) {
                                var msg = msgs[0]
                                if (msg != null) {
                                    //追加数据
                                    msg.msg = msg.msg + "##**" + et_msg.text.toString()
                                    msg.time = msg.time + "##" + DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString()
                                    dbutil.updateData_Msg(msg)
                                } else {//新建
                                    var msg = Msg(cons.phone, "**" + et_msg.text.toString(), DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString(), true)
                                    dbutil.insertData_Msg(msg)
                                }
                            } else {
                                //新建
                                var msg = Msg(cons.phone, "**" + et_msg.text.toString(), DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString(), true)
                                dbutil.insertData_Msg(msg)
                            }
                        }
                        Toast.makeText(this, "已发送", Toast.LENGTH_SHORT).show()
                    }
                    select.clear()


                    Handler().postDelayed(Runnable {
                        closeKeyBord(et_msg, this@EditMsgActivity)
                        this.finish()
                    }, 1000)
                } else {
                    var num = et_search.text.toString().trim()
                    if (num.length > 0) {
                        var command0 = "AT+CMGF=1" + ";\r\n"
                        var command1 = "AT+CSMP=17,167,0,8" + ";\r\n"
                        var command2 = "AT+CSCS=UCS2" + ";\r\n"
                        var command3 = "AT+CMGS=" + num + ";\r\n"
                        var command4 = sdata + "\u001A"
                        App.commandSerialPort.add(command0)
                        App.commandSerialPort.add(command1)
                        App.commandSerialPort.add(command2)
                        App.commandSerialPort.add(command3)
                        App.commandSerialPort.add(command4)
                        if (j==0) {
                            //保存消息
                            var msgs = dbutil.searchMsg(num)
                            if (msgs != null && msgs.size > 0) {
                                var msg = msgs[0]
                                if (msg != null) {
                                    //追加数据
                                    msg.msg = msg.msg + "##**" + et_msg.text.toString()
                                    msg.time = msg.time + "##" + DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString()
                                    dbutil.updateData_Msg(msg)
                                } else {//新建
                                    var msg = Msg(num, "**" + et_msg.text.toString(), DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString(), true)
                                    dbutil.insertData_Msg(msg)
                                }
                            } else {
                                //新建
                                var msg = Msg(num, "**" + et_msg.text.toString(), DateFormat.format("yy-MM-dd HH:mm:ss", System.currentTimeMillis()).toString(), true)
                                dbutil.insertData_Msg(msg)
                            }
                            Toast.makeText(this, "已发送", Toast.LENGTH_SHORT).show()
                        }

                        Handler().postDelayed(Runnable {
                            closeKeyBord(et_msg, this@EditMsgActivity)
                            this.finish()
                        }, 1000)
                    } else {
                        Toast.makeText(this, "请选择联系人", Toast.LENGTH_SHORT).show()
                    }
                }
            }

        }
        stop_msg.setOnClickListener {
            select.clear()
            this@EditMsgActivity.finish()
        }
    }

    var select = ArrayList<Contacts>()
    var popmenu: ConstactWindow?=null
    private fun showPoupmenu(v: View?, mAllCities: List<Contacts>) {
        if (popmenu==null) {
            popmenu = ConstactWindow(
                this@EditMsgActivity,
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
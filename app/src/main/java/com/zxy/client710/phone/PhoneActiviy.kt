package com.zxy.client710.phone

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.os.SystemClock
import android.text.format.DateFormat
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.FragmentTransaction
import com.flyco.tablayout.listener.CustomTabEntity
import com.flyco.tablayout.listener.OnTabSelectListener
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.R
import com.zxy.client710.phone.bean.CallLog
import com.zxy.client710.phone.bean.TabEntity
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.fragment.CallFragment
import com.zxy.client710.phone.fragment.ContactsFragment
import com.zxy.client710.phone.fragment.DialerFragment
import com.zxy.client710.utils.Logger
import kotlinx.android.synthetic.main.activity_phone_activiy.*
import kotlinx.android.synthetic.main.fragment_dialer.*
import java.lang.String.format
import java.lang.ref.WeakReference
import java.util.ArrayList

class PhoneActiviy : AppCompatActivity() {
    private val mTitles = arrayOf("最近通话", "通讯录", "拨号键盘")
    // 未被选中的图标
    private val mIconUnSelectIds = intArrayOf( R.mipmap.ic_discovery_normal, R.mipmap.ic_hot_normal, R.mipmap.ic_mine_normal)
    // 被选中的图标
    private val mIconSelectIds = intArrayOf( R.mipmap.ic_discovery_selected, R.mipmap.ic_hot_selected, R.mipmap.ic_mine_selected)
    private val mTabEntities = ArrayList<CustomTabEntity>()
    private var mDialerFragment: DialerFragment? = null
    private var mCallFragment: CallFragment? = null
    var mContactsFragment: ContactsFragment? = null
    private var dataUtil=DataUtil()
    private var flag = 0
    //默认为0
    private var mIndex = 2
     var handler = MyHandler(this@PhoneActiviy)
    class MyHandler(activity: PhoneActiviy) : Handler() {
        private val mActivity: WeakReference<PhoneActiviy>
        init {
            mActivity = WeakReference<PhoneActiviy>(activity)
        }
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            val activity = mActivity.get()
            if (activity != null) {
                if(msg.what==101){

                }

            }
        }
    }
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
        setContentView(R.layout.activity_phone_activiy)
        initTab()
        tab_layout.currentTab = mIndex
        switchFragment(mIndex)
        initView()
        registerReceivers()
        var flag = intent.getIntExtra(Constant.ACTION_CALL_EXT,0)
        if(flag==52){
            //来电
            call_view.visibility=View.VISIBLE
            main_view.visibility=View.GONE
            call_phone_open.visibility = View.VISIBLE
            call_phone_cale.visibility = View.VISIBLE
            call_title.text=resources.getString(R.string.calling)
            var num=intent.getStringExtra(Constant.ACTION_CALL_EXT_NUM)
            call_num.text=num

            currentCallLog = CallLog()
            currentCallLog.call= false
            currentCallLog.phone = num
            currentCallLog.time =DateFormat.format("yyyy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
            currentCallLog.callState = false
            Logger.i("来电1"+num)
        }
    }

    private fun registerReceivers() {
        var filter =  IntentFilter()
        filter.addAction(Constant.ACTION_CALL)//监听wifi是开关变化的状态
        registerReceiver(callReceiver, filter)
    }

    private fun initView() {
        call_phone_close.setOnClickListener {

            var command2 =  "ATH;\r\n"//挂断
            App.commandSerialPort.add(command2)
            call_title.text=resources.getString(R.string.call_end)
            call_title.visibility=View.VISIBLE
            call_title.text=resources.getString(R.string.call_end)
            call_time.visibility=View.GONE

//            handler.postDelayed(Runnable {
//                call_view.visibility=View.GONE
//                main_view.visibility=View.VISIBLE
//                call_title.text= ""
//                call_num.text=""
//            },500)


        }
        call_phone_open.setOnClickListener {
            var command2 =  "ATA;\r\n"//接听
            App.commandSerialPort.add(command2)
            call_phone_open.visibility = View.GONE
            call_phone_cale.visibility = View.GONE
            currentCallLog.callState = true
        }
        call_time.setOnChronometerTickListener {
            var time = call_time.text.toString()
            Logger.i("开始时间："+time)
        }
        pop_blurr_view.blurredView(root_view)
    }

    @SuppressLint("MissingSuperCall")
    override fun onSaveInstanceState(outState: Bundle) {
        //记录fragment的位置,防止崩溃 activity被系统回收时，fragment错乱
        if (tab_layout != null) {
            outState.putInt("currTabIndex", mIndex)
        }
    }
    //初始化底部菜单
    private fun initTab() {
        (0 until mTitles.size)
            .mapTo(mTabEntities) { TabEntity(mTitles[it], mIconSelectIds[it], mIconUnSelectIds[it]) }
        //为Tab赋值
        tab_layout.setTabData(mTabEntities)
        tab_layout.setOnTabSelectListener(object : OnTabSelectListener {
            override fun onTabSelect(position: Int) {
                //切换Fragment
                switchFragment(position)
            }

            override fun onTabReselect(position: Int) {

            }
        })
    }

    /**
     * 切换Fragment
     * @param position 下标
     */
    private fun switchFragment(position: Int) {
        val transaction = supportFragmentManager.beginTransaction()
        hideFragments(transaction)
        when (position) {
            0  //最近
            -> mCallFragment?.let {
                transaction.show(it)
            } ?: CallFragment.getInstance(mTitles[position]).let {
                mCallFragment = it
                transaction.add(R.id.fl_container, it, "discovery") }

            1 //联系人
            -> mContactsFragment?.let {
                transaction.show(it)
            } ?: ContactsFragment.getInstance(mTitles[position]).let {
                mContactsFragment = it
                transaction.add(R.id.fl_container, it, "hot") }

            2 // 拨号
            -> mDialerFragment?.let {
                transaction.show(it)
            } ?: DialerFragment.getInstance(mTitles[position]).let {
                mDialerFragment = it
                transaction.add(R.id.fl_container, it, "home")
            }
            else -> {

            }
        }

        mIndex = position
        tab_layout.currentTab = mIndex
        transaction.commitAllowingStateLoss()
    }
    /**
     * 隐藏所有的Fragment
     * @param transaction transaction
     */
    private fun hideFragments(transaction: FragmentTransaction) {
        mDialerFragment?.let { transaction.hide(it) }
        mCallFragment?.let { transaction.hide(it) }
        mContactsFragment?.let { transaction.hide(it) }

    }

//模糊背景
    fun openBlur(isopen:Boolean){
    if (isopen) {
        pop_blurr_view.visibility = View.VISIBLE
        pop_blurr_view.blurredView(root_view)
    }else{
        pop_blurr_view.visibility = View.GONE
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
    fun addCommand(command:String,current:String){
        App.commandSerialPort.add(command)
        call_view.visibility=View.VISIBLE
        main_view.visibility=View.GONE
        call_phone_open.visibility = View.GONE
        call_phone_cale.visibility = View.GONE
        call_title.text=resources.getString(R.string.calling)
        call_num.text=current
        //切换mic 4g通话
    }
  lateinit var currentCallLog:CallLog
    //brocast
    var callReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context, intent: Intent) {
            var state = intent.getIntExtra(Constant.ACTION_CALL_EXT, -1)
            var num = intent.getStringExtra(Constant.ACTION_CALL_EXT_NUM)
            Logger.i("state="+state+"num="+num)
            if (main_view.visibility == View.GONE&&call_view.visibility==View.VISIBLE) {//通话界面
                when (state) {
                    55 -> {
                        //呼叫
                        call_view.visibility = View.VISIBLE
                        main_view.visibility = View.GONE
                        call_title.text = resources.getString(R.string.calling)
                        call_time.visibility = View.GONE
                        call_num.text=num

                    }
                    50 -> {//等待接听
                        currentCallLog = CallLog()
                        currentCallLog.call= true
                        currentCallLog.phone = num
                        currentCallLog.time =DateFormat.format("yyyy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                        currentCallLog.callState = false
                    }
                    51 -> {
                        //接听中
                        call_num.text=num
                        call_title.visibility = View.GONE
                        call_time.visibility = View.VISIBLE
                        call_time.base = SystemClock.elapsedRealtime()
                        call_time.start()
                        currentCallLog = CallLog()
                        currentCallLog.call= true
                        currentCallLog.phone = num
                        currentCallLog.time =DateFormat.format("yyyy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                        currentCallLog.callState = true
                    }
                    54 -> {
                        //挂断
                        call_title.visibility = View.VISIBLE
                        call_title.text = resources.getString(R.string.call_end)
                        call_time.visibility = View.GONE
                        call_time.stop()
                        dataUtil.insertData_CallLog(currentCallLog)
                        Logger.i("挂断1=")
                        if(mCallFragment!=null) {
                            mCallFragment!!.lazyLoad()
                            Logger.i("挂断=")
                        }
                        handler.postDelayed(Runnable {
                            call_view.visibility = View.GONE
                            main_view.visibility = View.VISIBLE
                            call_title.text = ""
                            call_num.text=""
                        }, 500)
                    }
                    52 -> {//来电
                        Logger.i("来电3")

                    }
                }

            }else{
                if(state==52){
                    Logger.i("来电2")
                    //来电
                    call_view.visibility=View.VISIBLE
                    main_view.visibility=View.GONE
                    call_phone_open.visibility = View.VISIBLE
                    call_phone_cale.visibility = View.VISIBLE
                    call_title.text=resources.getString(R.string.calling)
                   // var num=intent.getStringExtra(Constant.ACTION_CALL_EXT_NUM)
                    call_num.text=num
                        currentCallLog = CallLog()
                        currentCallLog.call= false
                        currentCallLog.phone = num
                        currentCallLog.time =DateFormat.format("yyyy-MM-dd HH:mm:ss",System.currentTimeMillis()).toString()
                        currentCallLog.callState = false

                }
            }

        }

    }

    override fun onPause() {
      Logger.i("onPause")
        super.onPause()
    }
    override fun onDestroy() {
        unregisterReceiver(callReceiver)
        Logger.i("onDestroy")

        super.onDestroy()
    }
}
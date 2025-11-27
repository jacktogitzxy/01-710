package com.zxy.client710.phone.fragment

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.zxy.client710.R
import com.zxy.client710.phone.EditMsgActivity
import com.zxy.client710.phone.PhoneActiviy
import com.zxy.client710.phone.adapter.HisCallAdapter
import com.zxy.client710.phone.bean.CallLog
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.MenuPopuWindow
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.OnRecyclerViewItemOnClickListener
import kotlinx.android.synthetic.main.fragment_call.*

//通话记录
class CallFragment : BaseFragment(){

    private var mTitle: String? = null
    private lateinit var  dbutil: DataUtil
    companion object {
         lateinit var adapter:HisCallAdapter
         lateinit var  mAllCallLog: List<CallLog>
        fun getInstance(title: String): CallFragment {
            val fragment = CallFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fragment_call
    override fun initView() {
        dbutil = DataUtil()
       /* var calllog = CallLog("13632744653","2024-07-09 11:12:13",true,false )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744652","2024-07-09 11:12:14",false,true )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744651","2024-07-09 11:12:15",false,false )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744654","2024-07-09 11:12:16",false,true )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744655","2024-07-09 11:12:17",true,false )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744656","2024-07-09 11:12:18",true,true )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744657","2024-07-09 11:12:19",false,false )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744658","2024-07-09 11:12:20",false,true )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744659","2024-07-09 11:12:21",true,true )
        dbutil.insertData_CallLog(calllog)
        calllog = CallLog("13632744650","2024-07-09 11:12:22",false,false )
        dbutil.insertData_CallLog(calllog)*/
        mAllCallLog = dbutil.queryData_CallLog()
        Logger.i("mAllCallLog="+mAllCallLog.size)
        adapter = HisCallAdapter(context,mAllCallLog)
      var layoutManager =  LinearLayoutManager(context);
        recycler_call.layoutManager = layoutManager
        recycler_call.adapter = adapter
        adapter.setItemClickListener(object :OnRecyclerViewItemOnClickListener{
            override fun onClick(view: View?, position: Int) {
                            //打电话
            var phone = mAllCallLog.get(mAllCallLog.size - position - 1).phone
            var command =  "ATD"+phone+";\r\n"
            (activity as PhoneActiviy).addCommand(command,phone)
            Logger.i("commad="+command)
            }

            override fun onlongClick(view: View?, position: Int) {
                var c = mAllCallLog.get(mAllCallLog.size - position - 1)
                (activity as PhoneActiviy).openBlur(true)
                showPoupmenu(view!!,c)
            }

        })

    }
    var popmenu: MenuPopuWindow?=null
    private fun showPoupmenu(v:View,c: CallLog) {
        popmenu = MenuPopuWindow(context,c.phone,2,object :View.OnTouchListener{
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                if(event.action== MotionEvent.ACTION_UP) {
                    if (view.id == R.id.ll1) {
                        Logger.i("短信")
                        popmenu!!.dismiss()
                        popmenu=null
                        //写短信
                        var intentEdit = Intent(activity, EditMsgActivity::class.java)
                        intentEdit.putExtra("nump",c.phone)
                        startActivity(intentEdit)
                    } else if (view.id == R.id.ll2) {
                        Logger.i("呼叫")
                        var command =  "ATD"+c.phone+";\r\n"
                        (activity as PhoneActiviy).addCommand(command,c.phone)
                        popmenu!!.dismiss()
                        popmenu=null
                    } else if (view.id == R.id.ll3) {
                        Logger.i("删除")
                        dbutil.deleteData_CallLog(c.id)
                        lazyLoad()
                        popmenu!!.dismiss()
                        popmenu=null
                    }
                }
                return true
            }

        })
        popmenu!!.showAsDropDown(v,40,30)
        popmenu!!.setOnDismissListener {
            (activity as PhoneActiviy).openBlur(false)
        }
    }

    override fun lazyLoad() {
        //更新
        Logger.i("更新=")
        mAllCallLog = dbutil.queryData_CallLog()
        adapter.updateData(mAllCallLog,true)
    }

    override fun onDestroy() {
        super.onDestroy()

    }

}
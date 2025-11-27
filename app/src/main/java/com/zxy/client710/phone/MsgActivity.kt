package com.zxy.client710.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.zxy.client710.App
import com.zxy.client710.Constant
import com.zxy.client710.R
import com.zxy.client710.phone.adapter.FullDelDemoAdapter
import com.zxy.client710.phone.bean.Msg
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.MenuPopuWindow
import com.zxy.client710.utils.Logger
import kotlinx.android.synthetic.main.activity_msg.*
import kotlinx.android.synthetic.main.activity_msg.pop_blurr_view

class MsgActivity : AppCompatActivity() {
    private lateinit var  dbutil: DataUtil
    lateinit var adapter: FullDelDemoAdapter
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
        setContentView(R.layout.activity_msg)
        registerReceivers()
        initView()
    }
    private fun registerReceivers() {
        var filter =  IntentFilter()
        filter.addAction(Constant.ACTION_MSG)
        registerReceiver(msgReceiver, filter)
    }
    private fun initView() {
        pop_blurr_view.blurredView(root_view)
        dbutil = DataUtil()
//        var msgList = ArrayList<Msg>()
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744652","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744651","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744650","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744655","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744656","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744657","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744658","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744659","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//        msgList.add(Msg("13632744653","&&要想实现滑动删除效果，##**考虑RecylceView适配器里面的item是个FrameLayout,滑动之前的View显示在最上面，##&&下面是删除按钮，被上面view遮住了，##**所以你看不到。当上面view向左移动时就会将删除按钮显露出来了，##&&于是实现了滑动删除效果。可以限定移动范围刚好是下面删除按钮的宽度，##**这样上面的view就不会移动出边界\n" +
//                "\n" ,"24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12##24-07-11 12:12:12",true))
//
//        for (i in 0.. msgList.size-1){
//            dbutil.insertData_Msg(msgList.get(i))
//        }
//        msgList = dbutil.queryData_Msg().toMutableList()
//        Logger.i("onRead"+msgList.size)
//        adapter = FullDelDemoAdapter(this@MsgActivity,msgList)
//        var layoutManager =  LinearLayoutManager(this@MsgActivity);
//        recycler_msg.layoutManager = layoutManager
//        recycler_msg.adapter = adapter

        start_msg.setOnClickListener {
            //写短信
            var intentEdit = Intent(this@MsgActivity, EditMsgActivity::class.java)
            startActivity(intentEdit)
        }
    }
    var popmenu: MenuPopuWindow?=null
    private fun showPoupmenu(v:View,c: Msg,pos:Int) {
        popmenu = MenuPopuWindow(this@MsgActivity,c.phone,3,object :View.OnTouchListener{
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                if(event.action== MotionEvent.ACTION_UP) {
                    if (view.id == R.id.ll1) {
                        Logger.i("短信")
                        popmenu!!.dismiss()
                        popmenu=null
                        c.isIsnew=false
                        adapter.notifyItemChanged(pos)
                        dbutil.updateData_Msg(c)
                        var intent =Intent(this@MsgActivity,MsgDetailActivity::class.java)
                        intent.putExtra(Constant.ACTION_MSG_DETAIL,c)
                        startActivity(intent)

                    } else if (view.id == R.id.ll2) {
                        Logger.i("呼叫")
                        var command =  "ATD"+c.phone+";\r\n"
                        App.commandSerialPort.add(command)
                      //  (activity as PhoneActiviy).addCommand(command,c.phone)
                        popmenu!!.dismiss()
                        popmenu=null
                        var intentcall = Intent(this@MsgActivity, PhoneActiviy::class.java)
                        intentcall.putExtra(Constant.ACTION_CALL_EXT, 52)
                        intentcall.putExtra(Constant.ACTION_CALL_EXT_NUM,c.phone)
                        startActivity(intentcall)
                    } else if (view.id == R.id.ll3) {
                        Logger.i("删除"+pos)
                        dbutil.deleteData_Msg(c.id)
                        msgList.remove(c)
                        adapter.notifyItemRemoved(pos)
                       // adapter.notifyDataSetChanged()
                        adapter.updateData(msgList,true)
                        Logger.i("长度"+msgList.size)
                        popmenu!!.dismiss()
                        popmenu=null
                    }
                }
                return true
            }

        })
        popmenu!!.showAsDropDown(v,40,30)
        popmenu!!.setOnDismissListener {
          openBlur(false)
        }
    }
    //模糊背景
    fun openBlur(isopen:Boolean) {
        if (isopen) {
            pop_blurr_view.visibility = View.VISIBLE
            pop_blurr_view.blurredView(root_view)
        } else {
            pop_blurr_view.visibility = View.GONE
        }
    }

    fun checkList(){
        msgList = dbutil.queryData_Msg().toMutableList()
        adapter = FullDelDemoAdapter(this@MsgActivity,msgList)
        var layoutManager =  LinearLayoutManager(this@MsgActivity);
        recycler_msg.layoutManager = layoutManager
        recycler_msg.adapter = adapter
//        adapter.updateData(msgList,true)
        adapter.onDelListener= object :FullDelDemoAdapter.onSwipeListener{
            override fun onRead(view: View?, msg: Msg?,pos:Int) {
                Logger.i("onRead"+msg!!.phone)
                msg.isIsnew=false
                adapter.notifyItemChanged(pos)
                dbutil.updateData_Msg(msg)
            }

            override fun onItemLongClick(view: View?, msg: Msg?,pos:Int) {
                Logger.i("onItemLongClick"+msg!!.phone)
                openBlur(true)
                showPoupmenu(view!!,msg,pos)
            }

            override fun onDel(view: View?, msg: Msg?,pos:Int) {
                Logger.i("onDel"+msg!!.phone+pos)
                msgList.remove(msg)
                adapter.notifyItemRemoved(pos) //推荐用这个
                // adapter.notifyDataSetChanged()
              //  adapter.updateData(msgList,true)
                Logger.i("长度"+msgList.size)
                dbutil.deleteData_Msg(msg!!.id)

            }

            override fun onItemClick(view: View?, msg: Msg?,pos:Int) {
                Logger.i("onItemClick"+msg!!.phone)
                msg.isIsnew=false
                adapter.notifyItemChanged(pos)
                dbutil.updateData_Msg(msg)
                var intent =Intent(this@MsgActivity,MsgDetailActivity::class.java)
                intent.putExtra(Constant.ACTION_MSG_DETAIL,msg)
                startActivity(intent)
            }

        }
    }
    override fun onResume() {
        checkList()
        Logger.i("onResume"+msgList.size)
        super.onResume()
    }

    //brocast
    var msgReceiver = object: BroadcastReceiver(){
        override fun onReceive(p0: Context, intent: Intent) {
            var state = intent.getIntExtra(Constant.ACTION_MSG_EXT,-1)
            if(state==0){

                Logger.i("保存msg")
            }
            else if (state==1||state==2){
                    //更新当前消息
                    Logger.i("2更新msg")
                runOnUiThread {
                    Handler().postDelayed(Runnable {
                        checkList()
                    },500)

                }

            }
        }
    }

    override fun onDestroy() {
        unregisterReceiver(msgReceiver)
        super.onDestroy()
    }
}
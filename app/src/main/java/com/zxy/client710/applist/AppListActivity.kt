package com.zxy.client710.applist
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.os.UserHandle
import android.util.Log
import android.view.KeyEvent
import android.view.Menu
import android.view.View
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.zxy.client710.R
import com.zxy.client710.applist.AppsAdapter
import com.zxy.client710.applist.SpaceItemDecoration
import java.net.NetworkInterface
import java.net.SocketException
import java.util.*
import kotlin.collections.ArrayList


class AppListActivity : AppCompatActivity() {
    private lateinit var  launcherApps: LauncherApps
    private lateinit var recyclerView: RecyclerView
    private lateinit var launcherActivityInfoList: MutableList<LauncherActivityInfo>
    private lateinit var appsAdapter: AppsAdapter

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
               or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        setContentView(R.layout.activity_applist)

        launcherApps = this.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        launcherActivityInfoList = launcherApps.getActivityList(null, UserHandle.getUserHandleForUid(0))
        recyclerView = findViewById(R.id.rv_app_list);
        val layoutManager: LinearLayoutManager = GridLayoutManager(this, 4)
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.addItemDecoration(SpaceItemDecoration(20))

        checkList(launcherActivityInfoList)
        appsAdapter = AppsAdapter(this, apps)
        recyclerView.adapter = appsAdapter
        val filter = IntentFilter()
        filter.addAction("android.intent.action.PACKAGE_ADDED")
        filter.addAction("android.intent.action.PACKAGE_REMOVED")
        filter.addDataScheme("package")
        this.registerReceiver(bootReceiver, filter)
    }

    override fun onStart() {
        super.onStart()

    }
    var bootReceiver=object :BroadcastReceiver(){
        override fun onReceive(p0: Context?, p1: Intent?) {
            if (p1!!.getAction().equals("android.intent.action.PACKAGE_ADDED") ||
                    p1!!.getAction().equals("android.intent.action.PACKAGE_REMOVED")) {
                updateAppList();
            }
        }

    }


    fun updateAppList() {
        val dataList = launcherApps.getActivityList(null, UserHandle.getUserHandleForUid(0))
        checkList(dataList)
        launcherActivityInfoList.clear()
        launcherActivityInfoList.addAll(apps)
        appsAdapter.update(apps)
        appsAdapter.notifyDataSetChanged()
    }

    override fun onDestroy() {
        unregisterReceiver(bootReceiver)
        super.onDestroy()
    }

    /*
    com.android.contacts/.activities.PeopleActivity
com.android.calendar/.AllInOneActivity
com.android.deskclock/.DeskClock
com.android.gallery3d/.app.GalleryActivity
com.android.gallery
com.android.music/.ArtistAlbumBrowserActivity
com.android.documentsui/.files.FilesActivity
com.android.quicksearchbox/.SearchActivity
com.hisilicon.miracast/.activity.SettingActivity
com.hisilicon.dlna.dmp/.HiDMPActivity
com.android.tv.quicksettings/.QuickSettings
org.chromium.webview_shell/.WebViewBrowserActivity
com.huawei.sinktester/.MainActivity
com.hisilicon.tvui
    */
    private  var apps: ArrayList<LauncherActivityInfo> = ArrayList<LauncherActivityInfo>()
    private fun checkList(list: MutableList<LauncherActivityInfo>){
        if(list.size<1){
            return
        }
        apps.clear()
        for (info: LauncherActivityInfo in list) {
            if (info.applicationInfo.packageName != null && info.applicationInfo.packageName.equals( "com.zxy.client710" ) ) {
           }else{
                apps.add(info)
            }
           // if(info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM > 0){
           //
           // }
        }

    }


    /**
     * android 6.0+获取wifi的mac地址
     * @return
     */
    fun getMacMoreThanM(net: String): String? {
        try {
            //获取本机器所有的网络接口
            val enumeration: Enumeration<*> =
                NetworkInterface.getNetworkInterfaces()
            while (enumeration.hasMoreElements()) {
                val networkInterface =
                    enumeration.nextElement() as NetworkInterface
                //获取硬件地址，一般是MAC
                val arrayOfByte = networkInterface.hardwareAddress
                if (arrayOfByte == null || arrayOfByte.size == 0) {
                    continue
                }
                val stringBuilder = StringBuilder()
                for (b in arrayOfByte) {
                    //格式化为：两位十六进制加冒号的格式，若是不足两位，补0
                    stringBuilder.append(
                        String.format(
                            "%02X:",
                            *arrayOf<Any>(java.lang.Byte.valueOf(b))
                        )
                    )
                }
                if (stringBuilder.length > 0) {
                    //删除后面多余的冒号
                    stringBuilder.deleteCharAt(stringBuilder.length - 1)
                }
                val str = stringBuilder.toString()
                // wlan0:无线网卡 eth0：以太网卡
                if (networkInterface.name == net) {
                    return str
                }
                if (networkInterface.name == net) {
                    return str
                }
            }
        } catch (socketException: SocketException) {
            socketException.printStackTrace()
            return null
        }
        return null
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(keyCode==KeyEvent.KEYCODE_MENU){
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        return false
    }
}
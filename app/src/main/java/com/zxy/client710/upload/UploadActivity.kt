package com.zxy.client710.upload

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import com.zxy.client710.Constant
import com.zxy.client710.HexFormatUtils
import com.zxy.client710.R
import com.zxy.client710.utils.FileHhelper
import com.zxy.client710.utils.Logger
import kotlinx.android.synthetic.main.activity_upload.*
import kotlinx.android.synthetic.main.fr_simple_card.*
import java.io.File
import java.io.FileInputStream
import java.io.IOException


class UploadActivity : AppCompatActivity() {
    private var dataLength =60//内容长度
    private lateinit var audioRecorder: AudioRecorder2
    private  var picpath=""
    private  var audiop=""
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
        setContentView(R.layout.activity_upload)
        initAudio()
        initV()
    }

    private fun initAudio() {
        audioRecorder = AudioRecorder2()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun initV() {
        take_pic.setOnClickListener {
            startActivityForResult(Intent(this@UploadActivity,CameraActivity::class.java),100)
        }
        select_pic.setOnClickListener {
            var intent = Intent(Intent.ACTION_PICK)
            intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,"image/*")
            startActivityForResult(intent,2)
        }
        select_aduio.setOnClickListener {
            var intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.setType("audio/*")
            startActivityForResult(intent,3)
        }
        upload_pic.setOnClickListener {
//            Thread(Runnable {
//                var file =File(picpath) //File(Environment.getExternalStorageDirectory().absolutePath+"/pic2.png")
//                getFileBytes(file,0xA7.toByte())
//            }).start()
            var intfiel = Intent(Constant.ACTION_SEND_FILE)
            intfiel.putExtra("PATH",picpath)
            intfiel.putExtra("TYPE",3)//图片 1mp3
            if(radioGroupPort.checkedRadioButtonId==R.id.radioGroupButtonp1){
                intfiel.putExtra("PORT",1)//beidou
            }else{
                intfiel.putExtra("PORT",2)//mqtt
            }
            sendBroadcast(intfiel)
        }
        take_audio.setOnClickListener {
            if(take_audio.text.equals("开始录音")) {
                 audiop = Environment.getExternalStorageDirectory()
                    .path + File.separator + "JCamera" + File.separator + "audio_" + System.currentTimeMillis() + ".mp3"
                url_audio.text = audiop
                var file = File(audiop)
                if (!file.exists()) {
                    file.createNewFile()
                }
                audioRecorder.startRecording(File(audiop))
                take_audio.setText("停止录音")
            }else{
                audioRecorder.stopRecording()
                take_audio.setText("开始录音")
            }
        }

        upload_audio.setOnClickListener {
            if (take_audio.text.equals("开始录音")) {
                var file = File(audiop)
                if(file.exists()) {
                    Logger.i("发送音频" + file.length())
//                    getFileBytes(file, 0xA8.toByte())
                }
                var intfiel = Intent(Constant.ACTION_SEND_FILE)
                intfiel.putExtra("PATH",audiop)
                intfiel.putExtra("TYPE",1)//3图片 1mp3
                if(radioGroupPort.checkedRadioButtonId==R.id.radioGroupButtonp1){
                    intfiel.putExtra("PORT",1)//beidou
                }else{
                    intfiel.putExtra("PORT",2)//mqtt
                }
                sendBroadcast(intfiel)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == 101) {
            picpath= data!!.getStringExtra("bpath").toString()
            var isvideo = data!!.getBooleanExtra("isvideo", false)
            url_pic.text = "图片路径："+picpath
            var imageFile = File(picpath)
            if (imageFile.exists()) {
                var bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
                iv_pre.setImageBitmap(bitmap)
            }
        }
        if(requestCode==2){
            var uri= data!!.data
        //    iv_pre.setImageURI(uri)
            picpath= FileHhelper.getFileAbsolutePath(this@UploadActivity,uri)//uri!!.path.toString()
            url_pic.text = "图片路径："+picpath
            var bitmap = BitmapFactory.decodeFile(picpath)
            iv_pre.setImageBitmap(bitmap)
        }
        if(requestCode==3){
            if(data!=null) {
                var uri = data!!.data
                audiop = FileHhelper.getFileAbsolutePath(this@UploadActivity, uri)//uri!!.path.toString()
                url_audio.text = "录音路径：" + picpath
            }
        }
    }


    private fun getFileBytes(file:File,cmd:Byte){
        if (file.isFile()) {
            var file_size = file.length()
            // 以字节流方法读取文件
            var fis: FileInputStream? = null
            try {
                fis = FileInputStream(file)
                // 设置一个，每次 装载信息的容器
                val buffer = ByteArray(1024)
                // 开始读取数据
                var len = 0 // 每次读取到的数据的长度
                var count = file_size/1024
                if(file_size%1024>0L){
                    count++
                }
                var index = 0//第几包
                while (fis.read(buffer).also { len = it } != -1) {
                    //发送
                    //长报文组装
                    var packdataLong = ByteArray(25)
                    packdataLong[0]=0xA4.toByte()
                    packdataLong[1]=0x00
                    packdataLong[2]=cmd
                    //id 100000000
                    packdataLong[3]=0x05
                    packdataLong[4]=0xF5.toByte()
                    packdataLong[5]=0xe1.toByte()
                    packdataLong[6]=0x00
                    //加密
                    packdataLong[7]=0x00
                    //密钥
                    packdataLong[8]=0x00
                    packdataLong[9]=0x00
                    packdataLong[10]=0x00
                    packdataLong[11]=0x00
                    packdataLong[12]= (dataLength+2).toByte()//间隔 频度+2
                    packdataLong[13]= 0x00 //包序号
                    var packsum = HexFormatUtils.intTo2Bytes(count.toInt())
                    packdataLong[14]=packsum[0]
                    packdataLong[15]=packsum[1] //总包数
                    var cindex = HexFormatUtils.intTo2Bytes(index)
                    packdataLong[16]=cindex[0]
                    packdataLong[17]=cindex[1] //分包号
                    var txt_length =  HexFormatUtils.intTo2Bytes(len)
                    packdataLong[18]=txt_length[0]
                    packdataLong[19]=txt_length[1] //内容长度
                    packdataLong[20] =0x00//预留5byte
                    packdataLong[21] =0x00
                    packdataLong[22] =0x00
                    packdataLong[23] =0x00
                    packdataLong[24] =0x00
                    //内容
                    var pack = ByteArray(len+25)
                    System.arraycopy(packdataLong, 0, pack, 0, packdataLong.size)
                    System.arraycopy(buffer, 0, pack, packdataLong.size,len)
                    Log.i("PICDATA",HexFormatUtils.formatHexString(pack))
                    index++
                }
                // 输出字符串
            } catch (e: IOException) {
                e.printStackTrace()
            }
            finally {
                if(fis!=null) {
                    fis.close()
                }
            }
        }

    }

    override fun onBackPressed() {
        this@UploadActivity.setResult(Activity.RESULT_OK)
        this@UploadActivity.finish()
        //  super.onBackPressed()
    }
}
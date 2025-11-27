package com.zxy.client710.test

import com.zxy.client710.HexFormatUtils
import kotlinx.android.synthetic.main.msg_edit2.*

class Test {
    object HelloWorld {
        @ExperimentalStdlibApi
        @JvmStatic
        fun main(args: Array<String>) {
//            //长报文组装
//            var packdataLong = ByteArray(24)
//            packdataLong[0]=0xA4.toByte()
//            packdataLong[1]=0x00
//            packdataLong[2]=0xA6.toByte()
//            //id 100000000
//            packdataLong[3]=0x05
//            packdataLong[4]=0xF5.toByte()
//            packdataLong[5]=0xe1.toByte()
//            packdataLong[6]=0x00
//
//            //加密
//            packdataLong[7]=0x00
//            //密钥
//            packdataLong[8]=0x00
//            packdataLong[9]=0x00
//            packdataLong[10]=0x00
//            packdataLong[11]=0x00
//
//            packdataLong[12]= (200+2).toByte()//间隔 频度+2
//            packdataLong[13]= 0x00 //包序号
//            packdataLong[14]= 0x02 //总包数
//            packdataLong[15]= 0x00//分包号
//            if(0x02>1){
//                packdataLong[16]=0x04 //长报文
//            }else {
//                packdataLong[16] = 0x00//短报文
//            }
//            //内容长度
//            var clength = HexFormatUtils.intTo2Bytes(0x02)
//            packdataLong[17] =clength[0]
//            packdataLong[18] =clength[1]
//            packdataLong[19] =0x00//预留5byte
//            packdataLong[20] =0x00
//            packdataLong[21] =0x00
//            packdataLong[22] =0x00
//            packdataLong[23] =0x00
//
//            var strhex = HexFormatUtils.encodeHexStr(packdataLong,false)
//            println("strhex="+strhex)
//            var hexstr = HexFormatUtils.hexStringToBytes(strhex)
//           for (i in 0..hexstr.size-1){
//               println("strhex="+i+hexstr[i])
//           }
//            println("hexstr="+HexFormatUtils.encodeHexStr(hexstr,false))
          //  println("0x64="+HexFormatUtils.hexStringtoString(0x64.toInt()))

//            var ddl = HexFormatUtils.longToBytes((3.14*1000000).toLong())
//            var bytes = ByteArray(4)
//            bytes[0]= ddl[0]
//            bytes[1]= ddl[1]
//            bytes[2]= ddl[2]
//            bytes[3]= ddl[3]
//            println("ddl="+HexFormatUtils.bytesToLong(bytes).toDouble()/1000000)
//            var data =" a b c  d    e     f"
//            var x = data.split(" ")
//            for (i in 0..x.size-1){
//                println("--------"+x[i])
//
//            }
//            var id = "BT201"
//            var numid= Integer.parseInt(id.substring(2,id.length))
//            println("--------"+ id[0].toByte())
//            println("--------"+ 'B'.toByte())
//            var x ="56.1"
//            var xx=HexFormatUtils.floattobyte(x);
//            println("--------"+ xx[0])
//            println("--------"+ xx[1])
//            println("--------"+ HexFormatUtils.byte2short(xx))
            var msg ="&&100字股海护航v结结巴巴你你你古古怪怪GG滚滚滚哈哈哈哈哈哈哈哈你好你好你 好还好还好哈哈哈哈哈护航v结" +
                    "结巴巴你你你古古&&怪怪GG滚滚滚哈哈哈哈哈哈哈哈你好你好你好还好还好哈哈哈哈哈还好还好哈哈哈哈 刚刚##&&100字股海护航v结结巴巴你你你古古怪怪GG滚滚滚哈哈哈哈哈哈哈哈" +
                    "你好你好你好还好还好哈哈哈哈哈护航v结结巴巴你你你古 古##&&哈哈哈哈哈哈你好你好你好还好还好哈哈哈哈哈护航v结结巴巴你你你古古怪怪GG滚滚滚哈哈哈哈哈哈哈哈你好你好你好还好还好 哈哈哈哈哈还好还好\n"
            println("--------"+ msg.length)
            var cont=HexFormatUtils. encodeHexStrsplit(msg)
            for (i in 0..cont.size-1) {
                println("--------" + cont[i])
               var msg = cont[i].substring(0,cont[i].lastIndexOf("^"))
                println("--------" + msg)
                var totalmsg = cont[i].substring(cont[i].lastIndexOf("^")+1,cont[i].length)
                println("--------" + totalmsg.toInt())
                if((totalmsg.toInt()+1)%11==0){
                    //all msg
                    println("--------sned all" )
                }
            }
        }
    }

}
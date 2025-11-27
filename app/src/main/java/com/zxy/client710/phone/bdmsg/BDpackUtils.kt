package com.zxy.client710.phone.bdmsg

import com.zxy.client710.App
import com.zxy.client710.HexFormatUtils
import java.util.*

class BDpackUtils {
    companion object {
        @ExperimentalStdlibApi
        fun CalculatePack(MIYAO: Int, MIYAOTYPE: Int, bdpw: Int, datascutSize: Int, datascutISize: Int,TYPE:String,isfile:Boolean): ByteArray {
            //长报文组装
            var packdataLong = ByteArray(32)
            if(!isfile) {
                packdataLong = ByteArray(21)
            }
            packdataLong[0] = 0xA4.toByte()
            packdataLong[1] = 0x00
            packdataLong[2] = 0xA2.toByte()
            //加密
            packdataLong[3] = MIYAO.toByte()
            //密钥
            packdataLong[4] = 0x00
            packdataLong[5] = 0x00
            packdataLong[6] = 0x00
            packdataLong[7] = (MIYAOTYPE+1).toByte()

            packdataLong[8] = (bdpw + 2).toByte()//间隔 频度+2
            packdataLong[9] = App.BDPACKINDEX.toByte() //包序号
            packdataLong[10] = datascutSize.toByte() //总包数
            packdataLong[11] = 0x01 //分包号
            packdataLong[12] = 0x00//预留byte
            //内容长度
            var clength = HexFormatUtils.intTo2Bytes(datascutISize)
            packdataLong[13] = clength[0]
            packdataLong[14] = clength[1]
            packdataLong[15] = 0x00//预留5byte
            packdataLong[16] = 0x00
            packdataLong[17] = 0x00
            packdataLong[18] = 0x00
            packdataLong[19] = 0x00
            if(isfile) {
                //名称长度
                packdataLong[20] = 0xB
                //名称****.txt
                var name =  ((1000000 + Random().nextInt(9000000)).toString()+TYPE).encodeToByteArray()//(((Math.random() * 10000000).toLong()).toString() + TYPE).encodeToByteArray()
                System.arraycopy(name, 0, packdataLong, 21, name.size)
            }
            else{
                //名称长度
              /*  packdataLong[20] = 0xB
                //名称****.txt
                var name =ByteArray(11)
                System.arraycopy(name, 0, packdataLong, 21, name.size)
               */
                packdataLong[20] = 0x00
            }
            return packdataLong
        }

        fun CalculatePackSecond(MIYAO: Int, MIYAOTYPE: Int, bdpw: Int, datascutSize: Int, datascutISize: Int,numpack:Int): ByteArray {
            //长报文组装
            var packdataLong = ByteArray(20)
            packdataLong[0] = 0xA4.toByte()
            packdataLong[1] = 0x00
            packdataLong[2] = 0xA2.toByte()
            //加密
            packdataLong[3] = MIYAO.toByte()
            //密钥
            packdataLong[4] = 0x00
            packdataLong[5] = 0x00
            packdataLong[6] = 0x00
            packdataLong[7] = (MIYAOTYPE+1).toByte()
            packdataLong[8] = (bdpw + 2).toByte()//间隔 频度+2
            packdataLong[9] = App.BDPACKINDEX.toByte() //包序号
            packdataLong[10] = datascutSize.toByte() //总包数
            packdataLong[11] = (numpack).toByte() //分包号
            packdataLong[12] = 0x00//预留byte
            //内容长度
            var clength = HexFormatUtils.intTo2Bytes(datascutISize)
            packdataLong[13] = clength[0]
            packdataLong[14] = clength[1]
            packdataLong[15] = 0x00//预留5byte
            packdataLong[16] = 0x00
            packdataLong[17] = 0x00
            packdataLong[18] = 0x00
            packdataLong[19] = 0x00
            return packdataLong
        }
    }
}
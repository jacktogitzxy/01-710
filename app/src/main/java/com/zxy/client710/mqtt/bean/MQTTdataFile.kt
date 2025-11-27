package com.zxy.client710.mqtt.bean
import com.google.gson.JsonObject
import java.io.Serializable
//type:
//文件类型对应表：
//  { label: '文本', value: 0 },
//  { label: '图片', value: 3 },
//  { label: '视频', value: 4 },
//  { label: '音频', value: 1 },
//  { label: '文件', value: 2 },
//  { label: '位置', value: 6 },
//  { label: '事件', value: 7 },
//  { label: '状态', value: 8 },
//  { label: '指令', value: 9 },
//  { label: '应答', value: 10 },
// { label: '其他', value: 11 },
//
//Code：
//如果是位置信息(type=6)，则：{"lon":111.111, "lat":24.50, "h":20.9, "speed":30, "dir":300}
//位置内容： 经、纬度，高度，速度，方向
data class MQTTdataFile(val cmd: String,//命令
                        val devid: String,//设备ID
                        val enc: Int,//加密
                        val keyidx: String,//密钥
                        val suffix: String,//文件后缀
                        val type: Int,//类型
                        val code: ByteArray,///文件内容字节串,如果是具体内容，用JSON定义
                        val timestamp: Long//时间戳
                  ) : Serializable
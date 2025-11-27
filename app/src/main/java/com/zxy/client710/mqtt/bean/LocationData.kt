package com.zxy.client710.mqtt.bean

import java.io.Serializable

data class LocationData(val lon: Double,//经度
                    val lat: Double,//纬度
                    val h: String,//高度
                    val speed: String,//速度
                    val dir: String//方向
) : Serializable
package com.zxy.client710.service

interface OnmsgListener  {
    fun onReceive(data:String)
    fun onReceiveByte(data: ByteArray)
}
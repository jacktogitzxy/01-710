package com.zxy.client710.setting

import android.os.Bundle
import com.zxy.client710.R
import com.zxy.client710.phone.fragment.BaseFragment
//北斗设置
class WIFISetFragment : BaseFragment(){

    private var mTitle: String? = null
    companion object {
        fun getInstance(title: String): WIFISetFragment {
            val fragment = WIFISetFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fr_wifi_card
    override fun initView() {
    }


    override fun lazyLoad() {
    }

    override fun onDestroy() {
        super.onDestroy()

    }

}
package com.zxy.client710.setting

import android.os.Bundle
import android.util.Log
import com.zxy.client710.R
import com.zxy.client710.phone.fragment.BaseFragment
//北斗设置
class BDSetFragment : BaseFragment(){

    private var mTitle: String? = null
    companion object {
        fun getInstance(title: String): BDSetFragment {
            val fragment = BDSetFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fr_simple_card
    override fun initView() {
    }


    override fun lazyLoad() {
        Log.i("LoadData","BDinit")
        (activity as SettingsTabActivity).BDinit()
    }

    override fun onDestroy() {
        super.onDestroy()

    }

}
package com.zxy.client710.setting

import android.os.Bundle
import android.util.Log
import com.zxy.client710.R
import com.zxy.client710.phone.fragment.BaseFragment
//北斗设置
class LTESetFragment : BaseFragment(){

    private var mTitle: String? = null
    companion object {
        fun getInstance(title: String): LTESetFragment {
            val fragment = LTESetFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fr_lte_card
    override fun initView() {
    }


    override fun lazyLoad() {
        Log.i("LoadData","LTEinit")
        (activity as SettingsTabActivity).LTEinit()
    }

    override fun onDestroy() {
        super.onDestroy()

    }

}
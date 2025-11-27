package com.zxy.client710.phone.fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.AdapterView
import com.zxy.client710.R
import com.zxy.client710.phone.EditMsgActivity
import com.zxy.client710.phone.PhoneActiviy
import com.zxy.client710.phone.adapter.ContactsListAdapter
import com.zxy.client710.phone.adapter.ResultListAdapter
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.ContactsPopuWindow
import com.zxy.client710.phone.view.MenuPopuWindow
import com.zxy.client710.phone.view.SideLetterBar.OnLetterChangedListener
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinConverter
import com.zxy.client710.utils.PinyinUtils
import kotlinx.android.synthetic.main.cityselect_common_title_bar.*
import kotlinx.android.synthetic.main.cityselect_view_no_search_result.*
import kotlinx.android.synthetic.main.cityselect_view_search.*
import kotlinx.android.synthetic.main.fragment_contacts.*
import kotlinx.android.synthetic.main.fragment_dialer.*


class ContactsFragment : BaseFragment(){
    private var mTitle: String? = null
    private lateinit var mContactsAdapter: ContactsListAdapter
    private lateinit var mResultAdapter: ResultListAdapter
    private lateinit var  mAllCities: List<Contacts>
    private lateinit var  dbutil:DataUtil
    companion object {
        fun getInstance(title: String): ContactsFragment {
            val fragment = ContactsFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fragment_contacts

    override fun initView() {
         dbutil =DataUtil()
//      var contract =  Contacts("aaaa","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("aaaa")),true)
//        dbutil.insertData_Contacts(contract)
//         contract =  Contacts("bbbb","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("bbb")),true)
//        dbutil.insertData_Contacts(contract)
//         contract =  Contacts("cccc","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("cccc")),true)
//        dbutil.insertData_Contacts(contract)
//         contract =  Contacts("dddd","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("dddd")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("eeeee","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("eeee")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("fffff","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("ffff")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("ggggg","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("gggg")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("hhhhhh","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("hhhh")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("iiiii","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("iiiii")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("jjjjj","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("jjjj")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("kkkk","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("kkkk")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("lllll","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("llllll")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("妹妹","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("妹妹")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("男女","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("男女")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("哦哦","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("哦哦")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("品牌","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("品牌")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("侵权","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("让人")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("让人","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("ffff")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("试试","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("试试")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("天他","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("天他")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("问问","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("问问")),false)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("现象","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("现象")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("应用","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("应用")),true)
//        dbutil.insertData_Contacts(contract)
//        contract =  Contacts("总之","13632744653",PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("总之")),true)
//        dbutil.insertData_Contacts(contract)


        setAdapterRef()
        mResultAdapter = ResultListAdapter(context, null)


        side_letter_bar.setOverlay(tv_letter_overlay)
        side_letter_bar.setmOnLetterChangedListener(OnLetterChangedListener { letter ->
            val position: Int = mContactsAdapter.getLetterPosition(letter) //获取到letter所在的位置
            listview_all_city.setSelection(position)
        })

        //文字框输入监听
        et_search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence,
                start: Int,
                before: Int,
                count: Int
            ) {
            }

            override fun afterTextChanged(s: Editable) {
                val keyword = s.toString()
                if (TextUtils.isEmpty(keyword)) {
                    iv_search_clear.setVisibility(View.GONE)
                    empty_view.setVisibility(View.GONE)
                    listview_search_result.setVisibility(View.GONE)
                } else {
                    iv_search_clear.setVisibility(View.VISIBLE)
                    listview_search_result.setVisibility(View.VISIBLE)
                    var result: List<Contacts> = dbutil.searchCity(keyword)
                    if (result == null || result.size == 0) {
                        var res2 = checkPinYgin(keyword)
                        if (res2 == null || res2.size == 0) {
                            empty_view.setVisibility(View.VISIBLE)
                        }else{
                            empty_view.setVisibility(View.GONE)
                            mResultAdapter.changeData(res2)
                        }
                    }
                   else {
                        empty_view.setVisibility(View.GONE)
                        mResultAdapter.changeData(result)
                    }
                }
            }
        })


        listview_search_result.setAdapter(mResultAdapter)
        listview_search_result.setOnItemClickListener(AdapterView.OnItemClickListener { parent, view, position, id ->

        })

        title_add_contacts.setOnClickListener {
            //添加
            showPoup()
            (activity as PhoneActiviy).handler.postDelayed(Runnable {
                pop!!.getEt_name().requestFocus()
                (activity as PhoneActiviy).openKeyBord(pop!!.getEt_name(),context!!)
            },50)
        }
        iv_search_clear.setOnClickListener {
            et_search.setText("");
            iv_search_clear.setVisibility(View.GONE)
            empty_view.setVisibility(View.GONE)
            listview_search_result.setVisibility(View.GONE)
        }

    }
    private fun setAdapterRef(){
        mAllCities = dbutil.queryData_ContactsByISBD("false")
        mContactsAdapter = ContactsListAdapter(context, mAllCities) //设置适配器
    if (mAllCities.size>2){
        mContactsAdapter.updateLocateState(mAllCities.get(2))
    }

        mContactsAdapter.setOnCityClickListener(object :ContactsListAdapter.OnCityClickListener{
            override fun onLocateClick(view: View?, contacts: Contacts) {
                (activity as PhoneActiviy).openBlur(true)
                showPoupmenu(view!!,contacts)
            }


            override fun onCityClick( contacts: Contacts) {
                //打电话
                var command =  "ATD"+contacts.phone+";\r\n"
                (activity as PhoneActiviy).addCommand(command,contacts.phone!!)
                Logger.i("commad="+command)
            }

        })
        listview_all_city.setAdapter(mContactsAdapter)
    }
    var popmenu: MenuPopuWindow?=null
    private fun showPoupmenu(v:View,c:Contacts) {
        popmenu = MenuPopuWindow(context,c.name,1,object :View.OnTouchListener{
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                if(event.action==MotionEvent.ACTION_UP) {
                    if (view.id == R.id.ll1) {
                        Logger.i("短信")
                        popmenu!!.dismiss()
                        popmenu=null
                        //写短信
                        var intentEdit = Intent(activity, EditMsgActivity::class.java)
                        intentEdit.putExtra("nump",c.phone)
                        startActivity(intentEdit)
                    } else if (view.id == R.id.ll2) {
                        Logger.i("呼叫")
                        var command =  "ATD"+c.phone+";\r\n"
                        (activity as PhoneActiviy).addCommand(command,c.phone)
                        popmenu!!.dismiss()
                        popmenu=null
                    } else if (view.id == R.id.ll3) {
                        Logger.i("删除")
                        dbutil.deleteData_Contacts(c.id)
                        setAdapterRef()
                        popmenu!!.dismiss()
                        popmenu=null
                    }
                }
                return true
            }

        })
        popmenu!!.showAsDropDown(v,40,30)
        popmenu!!.setOnDismissListener {
            (activity as PhoneActiviy).openBlur(false)
        }
    }
    var pop: ContactsPopuWindow?=null
    private fun showPoup() {
        pop = ContactsPopuWindow(context,object:View.OnTouchListener{
            override fun onTouch(view: View, event: MotionEvent): Boolean {

                if(view.id==R.id.btn_enter) {
                    //add
                    var name = pop!!.name
                    var num = pop!!.num
                    if (name.length >= 1 && num.length >= 1) {
                        var contact = Contacts(name, num,PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(name)),pop!!.get4G())
                        //add
                        dbutil.insertData_Contacts(contact)
                        setAdapterRef()
                    }
                    (activity as PhoneActiviy).handler.postDelayed(Runnable {
                        pop!!.getEt_name().requestFocus()
                        (activity as PhoneActiviy).closeKeyBord(pop!!.getEt_name(),context!!)
                        pop!!.dismiss()
                        pop = null
                    },50)
                    Log.i("TAG","111")
                }
                else if(view.id==R.id.btn_cancel) {
                    //cacel
                    (activity as PhoneActiviy).handler.postDelayed(Runnable {
                        pop!!.getEt_name().requestFocus()
                        (activity as PhoneActiviy).closeKeyBord(pop!!.getEt_name(),context!!)
                        pop!!.dismiss()
                        pop = null
                    },50)
                    Log.i("TAG","close")

                }
                return false
            }


        })
        pop!!.showAsDropDown(main_title,40,30)
        pop!!.setOnDismissListener {
        }
    }

    private fun checkPinYgin(key:String):ArrayList<Contacts>{
        var result =ArrayList<Contacts>()
        for (i in 0..mAllCities.size-1){
            //当前城市拼音首字母
            var currentLetter = PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(mAllCities.get(i).getName()))
            Logger.i("currentLetter="+currentLetter+"k="+key)
            if(currentLetter.equals(key)){
                Logger.i(mAllCities.get(i).getName())
                if(mAllCities.get(i).getName().equals("最近")||mAllCities.get(i).getName().equals("常用")){

                }else {
                    result.add(mAllCities.get(i))
                }
            }
        }
        return result
    }
    override fun lazyLoad() {
        setAdapterRef()
    }

}
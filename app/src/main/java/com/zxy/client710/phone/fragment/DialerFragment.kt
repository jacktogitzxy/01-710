package  com.zxy.client710.phone.fragment

import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.Toast
import com.zxy.client710.R
import com.zxy.client710.phone.PhoneActiviy
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.dbOpe.DataUtil
import com.zxy.client710.phone.view.ContactsPopuWindow
import com.zxy.client710.utils.Logger
import com.zxy.client710.utils.PinyinConverter
import com.zxy.client710.utils.PinyinUtils
import com.zxy.client710.utils.PreferenceManager
import kotlinx.android.synthetic.main.fragment_dialer.*
import java.util.ArrayList

class DialerFragment : BaseFragment(){
    private lateinit var  dbutil: DataUtil
    private var mTitle: String? = null
    private lateinit var pm: PreferenceManager
    //键盘
   lateinit var btns:ArrayList<Button>
    companion object {
        fun getInstance(title: String): DialerFragment {
            val fragment = DialerFragment()
            val bundle = Bundle()
            fragment.arguments = bundle
            fragment.mTitle = title
            return fragment
        }
    }
    override fun getLayoutId(): Int = R.layout.fragment_dialer

    override fun initView() {
       pm = PreferenceManager.getInstance(activity)
        dbutil =DataUtil()
        btns = ArrayList()
        btns.add(num1)
        btns.add(num2)
        btns.add(num3)
        btns.add(num4)
        btns.add(num5)
        btns.add(num6)
        btns.add(num7)
        btns.add(num8)
        btns.add(num9)
        btns.add(numX)
        btns.add(num0)
        btns.add(numJ)
        for (i in 0 .. btns.size-1){
            btns[i].setOnClickListener {
                del_num.visibility = View.VISIBLE
                phone_num_add.visibility = View.VISIBLE
                phone_num.text=phone_num.text.toString()+btns[i].tag.toString()
            }
        }
        call_phone.setOnClickListener {
            //call
            var num = phone_num.text.toString()

            if(num.length>=1) {
                if (num.length==6&&num.equals("159357")){
                    var hidbd = pm.getBoolean("HIDDENBD")
                    pm.putBoolean("HIDDENBD",!hidbd)
                }else {
                    var command = "ATD" + num + ";\r\n"
                    (activity as PhoneActiviy).addCommand(command, phone_num.text.toString())
                    Logger.i("commad=" + command)
                    phone_num.text = ""
                    del_num.visibility = View.INVISIBLE
                    phone_num_add.visibility = View.INVISIBLE
                }
            }else{
                Toast.makeText(context,context!!.resources.getString(R.string.call_num_tips),Toast.LENGTH_SHORT).show()
            }
        }
        del_num.setOnClickListener {
            //del
            var txt = phone_num.text.toString()
            if (txt.length==1){
                del_num.visibility=View.INVISIBLE
                phone_num_add.visibility = View.INVISIBLE
                phone_num.text=""
            }else {
                phone_num.text = txt.substring(0, txt.length - 1)
            }

        }
        phone_num_add.setOnClickListener {
            //添加联系人
            showPoup()


            (activity as PhoneActiviy).handler.postDelayed(Runnable {
                pop!!.getEt_name().requestFocus()
                pop!!.et_num.setText( phone_num.text)
                (activity as PhoneActiviy).openKeyBord(pop!!.getEt_name(),context!!)
            },50)


        }
        var currentLetter = PinyinUtils.getFirstLetter(PinyinConverter.toPinyin("c"))
        Log.i("PinyinUtils",currentLetter)
    }


    var pop:ContactsPopuWindow?=null
    private fun showPoup() {
        pop = ContactsPopuWindow(context,object:View.OnTouchListener{
            override fun onTouch(view: View, event: MotionEvent): Boolean {

                if(view.id==R.id.btn_enter) {
                        //add
                        var name = pop!!.name
                        var num = pop!!.num
                        if (name.length >= 1 && num.length >= 1) {
                            var contact = Contacts(name, num,PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(name)),false)
                            //add
                            dbutil.insertData_Contacts(contact)
                            Logger.i("'添加电话1")
                            if((activity as PhoneActiviy).mContactsFragment!=null) {
                                Logger.i("'添加电话")
                                (activity as PhoneActiviy).mContactsFragment!!.lazyLoad()
                            }
                        }
                    (activity as PhoneActiviy).handler.postDelayed(Runnable {
                        pop!!.getEt_name().requestFocus()
                        (activity as PhoneActiviy).closeKeyBord(pop!!.getEt_name(),context!!)
                        pop!!.dismiss()
                        pop = null
                    },50)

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
        pop!!.showAsDropDown(phone_num,40,30)
        pop!!.setOnDismissListener {
        }
    }
    override fun lazyLoad() {
    }

}
package com.zxy.client710.phone.dbOpe

import com.zxy.client710.App
import com.zxy.client710.phone.bean.BDMsg
import com.zxy.client710.phone.bean.CallLog
import com.zxy.client710.phone.bean.Contacts
import com.zxy.client710.phone.bean.Msg
import com.zxy.client710.phone.database.BDMsgDao
import com.zxy.client710.phone.database.ContactsDao
import com.zxy.client710.phone.database.MsgDao
import com.zxy.client710.utils.Logger


class DataUtil {
    //联系人------------------------
    // 增
     fun insertData_Contacts( user:Contacts) {
        App.context.getDaoSession().insertOrReplace(user);
    }

    // 删
     fun deleteData_Contacts( id:Long){
        App.context.getDaoSession().contactsDao.deleteByKey(id);
    }

    // 改
     fun updateData_Contacts(user:Contacts) {
        App.context.getDaoSession().contactsDao.update(user);
    }

    // 查
     fun queryData_Contacts():List<Contacts> {
        return  App.context.getDaoSession().contactsDao.loadAll(); // 查询所有数据
     //   List<Contacts> users = MyApplication.getInstances().getDaoSession().getUserBeanDao().queryBuilder().where(UserBeanDao.Properties.Name.eq("张三")).list(); // 根据姓名查找
    }
    fun queryData_ContactsByisBD(isbd:Boolean):Contacts {
        return App.context.getDaoSession().contactsDao.queryBuilder().where(ContactsDao.Properties.Id.eq(isbd))?.list()!!.get(0)
    }
    /**
     * 对数据库进行模糊查询
     * @param keyword
     * @return
     */
    fun searchCity(keyword: String): List<Contacts> {
        return App.context.getDaoSession().contactsDao.queryBuilder().where(ContactsDao.Properties.Name.like("%" +keyword+ "%")).list()

    }
    fun queryData_ContactsByISBD(keyword: String): List<Contacts> {
        return App.context.getDaoSession().contactsDao.queryBuilder().where(ContactsDao.Properties.Isbd.like(keyword)).list()

    }
    //通话记录-------------------------
    // 增
    fun insertData_CallLog(callLog: CallLog) {
        App.context.getDaoSession().insertOrReplace(callLog);
    }
    // 删
    fun deleteData_CallLog(id:Long) {
        App.context.getDaoSession().callLogDao.deleteByKey(id);
    }
    //改
    fun updateData_CallLog(callLog: CallLog) {
        App.context.getDaoSession().callLogDao.update(callLog);
    }
    //查all
    fun queryData_CallLog():List<CallLog> {
        return  App.context.getDaoSession().callLogDao.loadAll();
    }


    //短信
    // 增
    fun insertData_Msg(msg: Msg) {
        App.context.getDaoSession().insertOrReplace(msg);
    }
    // 删
    fun deleteData_Msg(id:Long) {
        App.context.getDaoSession().msgDao.deleteByKey(id);
    }
    //改
    fun updateData_Msg(msg: Msg) {
        App.context.getDaoSession().msgDao.update(msg);
    }
    //查all
    fun queryData_Msg():List<Msg> {
        return  App.context.getDaoSession().msgDao.loadAll();
    }

    /**
     * 对数据库进行模糊查询
     * @param keyword
     * @return
     */
    fun searchMsg(keyword: String): List<Msg> {
        return App.context.getDaoSession().msgDao.queryBuilder().where(MsgDao.Properties.Phone.like("%" +keyword+ "%")).list()

    }

    //BDmsg
    // 增
    fun insertData_BDMsg(msg: BDMsg) {
        App.context.getDaoSession().insertOrReplace(msg);
    }
    // 删
    fun deleteData_BDMsg(id:Long) {
        App.context.getDaoSession().bdMsgDao.deleteByKey(id);
    }
    //改
    fun updateData_BDMsg(msg: BDMsg) {
        App.context.getDaoSession().bdMsgDao.update(msg);
    }
    //查all
    fun queryData_BDMsg():List<BDMsg> {
        return  App.context.getDaoSession().bdMsgDao.loadAll();
    }

    /**
     * 对数据库进行模糊查询
     * @param keyword
     * @return
     */
    fun searchBDMsg(keyword: String): List<BDMsg> {
        return App.context.getDaoSession().bdMsgDao.queryBuilder().where(BDMsgDao.Properties.Phone.like("%" +keyword+ "%")).list()

    }
}
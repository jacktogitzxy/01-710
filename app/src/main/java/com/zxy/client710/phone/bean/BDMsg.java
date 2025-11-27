package com.zxy.client710.phone.bean;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Index;
import org.greenrobot.greendao.annotation.Keep;

import java.io.Serializable;
import org.greenrobot.greendao.annotation.Generated;

@Entity(generateConstructors = false)
public class BDMsg implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Index
    private Long id;
    private String phone;
    private String msg;//组合数据，收&&  发**  用##隔开
    private String time;//组合数据 ##隔开
    private boolean isnew;//已读未读
    @Keep
    public boolean isIsnew() {
        return isnew;
    }
    @Keep
    public void setIsnew(boolean isnew) {
        this.isnew = isnew;
    }
    @Keep
    public Long getId() {
        return id;
    }
    @Keep
    public void setId(Long id) {
        this.id = id;
    }
    @Keep
    public String getPhone() {
        return phone;
    }
    @Keep
    public void setPhone(String phone) {
        this.phone = phone;
    }
    @Keep
    public String getMsg() {
        return msg;
    }
    @Keep
    public void setMsg(String msg) {
        this.msg = msg;
    }
    @Keep
    public String getTime() {
        return time;
    }
    @Keep
    public void setTime(String time) {
        this.time = time;
    }

    public BDMsg() {
    }

    public BDMsg(Long id, String phone, String msg, String time) {
        this.id = id;
        this.phone = phone;
        this.msg = msg;
        this.time = time;
    }

    public BDMsg(String phone, String msg, String time) {
        this.phone = phone;
        this.msg = msg;
        this.time = time;
    }
    @Keep
    public BDMsg(String phone, String msg, String time, boolean isnew) {
        this.phone = phone;
        this.msg = msg;
        this.time = time;
        this.isnew = isnew;
    }

    @Override
    public String toString() {
        return "BDMsg{" +
                "id=" + id +
                ", phone='" + phone + '\'' +
                ", msg='" + msg + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
    public boolean getIsnew() {
        return this.isnew;
    }
}

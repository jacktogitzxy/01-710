package com.zxy.client710.phone.bean;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Index;
import org.greenrobot.greendao.annotation.Keep;
import org.greenrobot.greendao.annotation.Generated;

@Entity(generateConstructors = false)
public class CallLog {
    @Id
    @Index
    private Long id;
    private String phone;
    private String time;
    private boolean call;//false 呼入 true 呼出
    private boolean callState;//false 未接  true 接听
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
    public String getTime() {
        return time;
    }
    @Keep
    public void setTime(String time) {
        this.time = time;
    }
    @Keep
    public boolean isCall() {
        return call;
    }
    @Keep
    public void setCall(boolean call) {
        this.call = call;
    }
    @Keep
    public boolean isCallState() {
        return callState;
    }
    @Keep
    public void setCallState(boolean callState) {
        this.callState = callState;
    }

    public CallLog(Long id, String phone, String time, boolean call, boolean callState) {
        this.id = id;
        this.phone = phone;
        this.time = time;
        this.call = call;
        this.callState = callState;
    }
    @Keep
    public CallLog(String phone, String time, boolean call, boolean callState) {
        this.phone = phone;
        this.time = time;
        this.call = call;
        this.callState = callState;
    }

    public CallLog() {
    }

    @Override
    public String toString() {
        return "CallLog{" +
                "id=" + id +
                ", phone='" + phone + '\'' +
                ", time='" + time + '\'' +
                ", call=" + call +
                ", callState=" + callState +
                '}';
    }
    public boolean getCall() {
        return this.call;
    }
    public boolean getCallState() {
        return this.callState;
    }
}

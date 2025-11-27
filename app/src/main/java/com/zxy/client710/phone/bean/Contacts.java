package com.zxy.client710.phone.bean;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Id;
import org.greenrobot.greendao.annotation.Index;
import org.greenrobot.greendao.annotation.Keep;
import org.greenrobot.greendao.annotation.Generated;

@Entity(generateConstructors = false)
public class Contacts {
    @Id
    @Index
    private Long id;
    private String name;
    private String phone;
    private String py;
    private boolean isbd;
    @Keep
    public boolean isIsbd() {
        return isbd;
    }
    @Keep
    public void setIsbd(boolean isbd) {
        this.isbd = isbd;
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
    public String getName() {
        return name;
    }
    @Keep
    public void setName(String name) {
        this.name = name;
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
    public String getPy() {
        return py;
    }
    @Keep
    public void setPy(String py) {
        this.py = py;
    }

    public Contacts(Long id, String name, String phone,String py,boolean isbd) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.py=py;
        this.isbd=isbd;
    }
    @Keep
    public Contacts(String name, String phone,String py,boolean isbd) {
        this.name = name;
        this.phone = phone;
        this.py=py;
        this.isbd=isbd;
    }

    public Contacts(String name, String phone,String py) {
        this.name = name;
        this.phone = phone;
        this.py=py;

    }
    public Contacts() {
    }

    @Override
    public String toString() {
        return "Contacts{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", py='" + py + '\'' +
                ", isbd=" + isbd +
                '}';
    }
    public boolean getIsbd() {
        return this.isbd;
    }
}

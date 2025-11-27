package com.zxy.client710.utils;

import com.zxy.client710.phone.bean.Contacts;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

public class PinyinComaparator implements Comparator<Contacts> {
    private Collator collator;
    public PinyinComaparator(Locale locale){
        collator = Collator.getInstance(locale);
    }


    @Override
    public int compare(Contacts contacts, Contacts t1) {
        return collator.compare(contacts.getPy(),t1.getPy());
    }
}

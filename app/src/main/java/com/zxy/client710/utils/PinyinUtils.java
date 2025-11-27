package com.zxy.client710.utils;

import android.text.TextUtils;
import android.util.Log;

import com.zxy.client710.phone.bean.Msg;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.text.Collator;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Created by 吴海辉 on 2017/1/16.
 */
public class PinyinUtils {
    /**
     * 获取拼音的首字母（大写）
     * @param pinyin
     * @return
     */
    public static String getFirstLetter(final String pinyin){
        if (TextUtils.isEmpty(pinyin)) return "最近";
        String c = pinyin.substring(0, 1);
        //正则表达式，获取A-Z的字母
        Pattern pattern = Pattern.compile("^[A-Za-z]+$");
        if (pattern.matcher(c).matches()){
            return c.toUpperCase();
        } else if ("0".equals(c)){
            return "最近";
        } else if ("1".equals(c)){
            return "常用";
        }
        return "最近";
    }
    public static byte[] stringToUCS2(String str) {
        char[] chars = str.toCharArray();
        byte[] bytes = new byte[chars.length * 2];
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            bytes[i * 2+1] = (byte) (c & 0xFF);
            bytes[i * 2] = (byte) ((c >> 8) & 0xFF);

        }
        return bytes;
    }

    public static String Ucs2ToString( byte[] ucs2Bytes){
                // 使用UCS-2字符集创建Charset对象
                Charset ucs2Charset = Charset.forName("UTF-16BE");
                // 将字节解码为CharBuffer
                CharBuffer charBuffer = ucs2Charset.decode(ByteBuffer.wrap(ucs2Bytes));
                // 从CharBuffer转换为String
                String result = charBuffer.toString();
              return result;
    }

    /**
     * UCS2解码
     *
     * @param src
     *            UCS2 源串
     * @return 解码后的UTF-16BE字符串
     */
    public static String DecodeUCS2(String src) {
        byte[] bytes = new byte[src.length() / 2];

        for (int i = 0; i < src.length(); i += 2) {
            bytes[i / 2] = (byte) (Integer
                    .parseInt(src.substring(i, i + 2), 16));
        }
        String reValue = null;
        try {
            reValue = new String(bytes, "UTF-16BE");
        } catch (UnsupportedEncodingException e) {
          e.printStackTrace();
        }
        return reValue;

    }

    public static Msg sub(String src){
        Msg msg = new Msg();
        int first = src.indexOf("\"");
        msg.setPhone( DecodeUCS2(src.substring(first+1,src.indexOf("\"",first+1))));
        msg.setTime(src.substring(src.indexOf(",")+3,src.lastIndexOf("\"")-3).replace("/","-").replace(","," "));
        msg.setMsg("&&"+DecodeUCS2(src.substring(src.lastIndexOf("\"")+1)));
        msg.setIsnew(true);
        return msg;
    }

}
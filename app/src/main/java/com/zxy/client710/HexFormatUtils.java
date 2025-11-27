package com.zxy.client710;


import android.util.Log;

import com.zxy.ase_model.JniUtils;
import com.zxy.client710.utils.Logger;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HexFormatUtils {

    private static final String TAG =HexFormatUtils.class.getSimpleName();
    private static final char[] DIGITS_LOWER = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private static final char[] DIGITS_UPPER = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

    public static char[] encodeHex(byte[] data) {
        return encodeHex(data, true);
    }

    public static char[] encodeHex(byte[] data, boolean toLowerCase) {
        return encodeHex(data, toLowerCase ? DIGITS_LOWER : DIGITS_UPPER);
    }

    protected static char[] encodeHex(byte[] data, char[] toDigits) {
        if (data == null) {
            return null;
        }
        int l = data.length;
        char[] out = new char[l << 1];
        for (int i = 0, j = 0; i < l; i++) {
            out[j++] = toDigits[(0xF0 & data[i]) >>> 4];
            out[j++] = toDigits[0x0F & data[i]];
        }
        return out;
    }
    public static String[] encodeHexStrsplit(String data) {
        if(data.length()>160) {
            int length = 160;

            String[] parts = data.split("(?<=\\G.{" + length + "})");
            for (int i = 0; i < parts.length; i++) {
                parts[i]+="^"+parts.length;
                parts[i]+=i;
            }
            return parts;
        }else {
            String[] parts = new String[]{data};
            return parts;
        }
    }
    public static String encodeHexStr(byte[] data) {
        return encodeHexStr(data, true);
    }

    public static String encodeHexStr(byte[] data, boolean toLowerCase) {
        return encodeHexStr(data, toLowerCase ? DIGITS_LOWER : DIGITS_UPPER);
    }

    protected static String encodeHexStr(byte[] data, char[] toDigits) {
        return new String(encodeHex(data, toDigits));
    }

    public static String formatHexString(byte[] data) {
        return formatHexString(data, false);
    }

    public static String formatHexString(byte[] data, boolean addSpace) {
        if (data == null || data.length < 1) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length; i++) {
            String hex = Integer.toHexString(data[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            if (i == (data.length - 1)) {
                sb.append(hex + "");
            } else {
                sb.append(hex + "-");
            }

            if (addSpace) {
                sb.append(" ");
            }
        }
        return sb.toString().trim().toUpperCase();
    }

    public static byte[] decodeHex(char[] data) {

        int len = data.length;

        if ((len & 0x01) != 0) {
            throw new RuntimeException("Odd number of characters.");
        }

        byte[] out = new byte[len >> 1];

        // two characters form the hex value.
        for (int i = 0, j = 0; j < len; i++) {
            int f = toDigit(data[j], j) << 4;
            j++;
            f = f | toDigit(data[j], j);
            j++;
            out[i] = (byte) (f & 0xFF);
        }

        return out;
    }

    protected static int toDigit(char ch, int index) {
        int digit = Character.digit(ch, 16);
        if (digit == -1) {
            throw new RuntimeException("Illegal hexadecimal character " + ch + " at index " + index);
        }
        return digit;
    }

    public static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        if (hexString.contains(":")) {
            hexString = hexString.replace(":", "");
        }

        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]));
        }
        return d;
    }
    public static String hexStringtoString(int number){
        if(number<0){
            number=number+256;
        }
        return Integer.toHexString(number).toUpperCase();
    }
    public static int[] hexStringToBytes16(String hexString) {
        hexString = hexString.replace("&","").replace("NULL","").trim().toUpperCase();
        int length = hexString.length() / 2;
        int[] d = new int[20];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = Integer.valueOf(hexString.substring(pos,pos+2),16).intValue();
        }
        return d;
    }

    public static byte[] arraytoID( int[] d) {
        byte[]s = new byte[64];
        s[0] = (byte) 0xAA;
        s[1] = (byte) 0x1B;
        s[2] = (byte) 0x07;
        s[3] = (byte) 0x01;
        for(int i = 0;i<d.length/4;i++){
           s[4+i*5]= (byte) i;
            s[4+i*5+1]= (byte) d[i*4];
            s[4+i*5+2]= (byte) d[i*4+1];
            s[4+i*5+3]= (byte) d[i*4+2];
            s[4+i*5+4]= (byte) d[i*4+3];
        }

        return s;
    }


    public static byte charToByte(char c) {
      //  Log.w(TAG,(byte) "0123456789ABCDEF".indexOf(c)+"");
        return (byte) "0123456789ABCDEF".indexOf(c);
    }

    public static byte[] IntToByte(int num) {
        byte[] bytes = new byte[4];
        bytes[0] = (byte) ((num >> 24) & 0xff);
        bytes[1] = (byte) ((num >> 16) & 0xff);
        bytes[2] = (byte) ((num >> 8) & 0xff);
        bytes[3] = (byte) (num & 0xff);
        return bytes;
    }

    public static int Byte2Int(byte[]bytes) {
        return (bytes[0]&0xff)<<24
                | (bytes[1]&0xff)<<16
                | (bytes[2]&0xff)<<8
                | (bytes[3]&0xff);
    }

    /**

     * 浮点转换为字节

     *

     * @param f

     * @return

     */

    public static byte[] float2byte(float f) {
        // 把float转换为byte[]
        int fbit = Float.floatToIntBits(f);
        byte[] b = new byte[4];
        for (int i = 0; i < 4; i++) {
            b[i] = (byte) (fbit >> (24 - i * 8));
        }
        // 翻转数组
        int len = b.length;
        // 建立一个与源数组元素类型相同的数组
        byte[] dest = new byte[len];
        // 为了防止修改源数组，将源数组拷贝一份副本
        System.arraycopy(b, 0, dest, 0, len);
        byte temp;
        // 将顺位第i个与倒数第i个交换
        for (int i = 0; i < len / 2; ++i) {
            temp = dest[i];
            dest[i] = dest[len - i - 1];
            dest[len - i - 1] = temp;
        }
        return dest;
    }

    /**

     * 字节转换为浮点

     *

     * @param b 字节（至少4个字节）

     * @param index 开始位置

     * @return

     */
    public static float byte2float(byte[] b, int index) {
        int l;
        l = b[index + 0];
        l &= 0xff;
        l |= ((long) b[index + 1] << 8);
        l &= 0xffff;
        l |= ((long) b[index + 2] << 16);
        l &= 0xffffff;
        l |= ((long) b[index + 3] << 24);
        return Float.intBitsToFloat(l);
    }
    public static byte[] byteMerger(byte[] bt1, byte[] bt2){
        byte[] bt3 = new byte[bt1.length+bt2.length];
        System.arraycopy(bt1, 0, bt3, 0, bt1.length);
        System.arraycopy(bt2, 0, bt3, bt1.length, bt2.length);
        return bt3;
    }
    public static byte[] floattobyte(String fs) {
    /*    try {
            Float value = Float.parseFloat(fs) * 10;
            ByteBuffer buffer = ByteBuffer.allocate(4);
            buffer.putFloat(value);
            byte[] bytes = buffer.array();

            // 如果需要大端字节序，取消以下注释
            // ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).getShort();

            // 返回前两个字节
            byte[] result = new byte[2];
            System.arraycopy(bytes, 0, result, 0, 2);
            //Log.i("floattobyte", "String value:" + result[0]);
          //  Log.i("floattobyte", "String value:" + result[1]);
            return result;
        }catch (NumberFormatException e){
          //  Log.i("floattobyte","str="+fs+"不是float 型");
            byte[] result = new byte[2];
            return result;

        }

     */
        try {
            short value = (short) (Float.parseFloat(fs) * 10);
            ByteBuffer buffer = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN);
            buffer.putShort(value); // 将short值写入ByteBuffer
// 将ByteBuffer转换为byte数组
            byte[] result = buffer.array();
            return result;
        }catch (NumberFormatException e){
            //  Log.i("floattobyte","str="+fs+"不是float 型");
            byte[] result = new byte[2];
            return result;

        }
    }
    public static short byte2short (byte[] fs) {
        return  (short) ((fs[1] << 8) | (fs[0] & 0xFF));
    }
    public static byte[] floattobyteMQTT(String fs) {
        try {
            Float value = Float.parseFloat(fs);
            ByteBuffer buffer = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN);
            buffer.putFloat(value);
            buffer.flip();
            byte[] bytes = new byte[4];
            buffer.get(bytes);
            return bytes;
        }catch (NumberFormatException e){
            Log.i("floattobyte","str="+fs+"不是float 型");
            byte[] result = new byte[4];
            return result;

        }
    }
//    public static byte[] floattobyte(String fs) {
//        Float floatValue = Float.parseFloat(fs);
//        Log.i("floattobyte","String value:"+floatValue);
//        int intBits = Float.floatToIntBits(floatValue);
//        byte lowerByte = (byte) (intBits & 0x7F); // 提取低7位
//        byte signByte = (byte) ((intBits >> 24) & 0xFF); // 提取符号位
//        Log.i("floattobyte","lowerByte value:"+lowerByte);
//        Log.i("floattobyte","signByte value:"+signByte);
//        return new byte[]{lowerByte, signByte};
//    }
//    public static byte[] floattobyte(String fs){
//        Log.i("floattobyte","String value:"+fs);
//        Float f = Float.parseFloat("34.1");
//        byte[] b = new byte[2];
//        // 将浮点数转换为整数
//        int intValue = (int) (f * 127);
//        // 分离出低7位和符号位
//        byte byteValue = (byte) (intValue << 1);
//        if (intValue < 0) {
//            // 如果是负数，则在第0位上设置1来保留符号
//            byteValue |= 0x01;
//        }
//        Log.i("floattobyte","Byte value:" + (intValue & 0x7F));
//        Log.i("floattobyte","Low 7 bits:" + Integer.toBinaryString(byteValue & 0xFF));
//        b[0] = bitToByte(Integer.toBinaryString(byteValue & 0xFF));
//        b[1] =(byte) (intValue & 0x7F);
//
//        return b;
//    }
    public static byte[] floattobyte2(String fs,int ns,int ew){
        Float f = Float.parseFloat(fs);
        byte[] b = new byte[2];
        // 将浮点数转换为整数
        int intValue = (int) (f * 127);
        // 分离出低7位和符号位
        byte byteValue = (byte) (intValue << 1);
        String bits ="";
        for (int i = 7; i >= 0; i--) {
            // 使用无符号右移操作符和按位与操作符获取每一位
            boolean bit = ((byteValue >> i) & 1) == 1;
            String res = bit ? "1" : "0";
            bits=bits+res;
        }
        String bit6 = bits.substring(0,6);
        String bit8 = ns+""+ew+""+bit6;
        Log.i("bit8","Byte value:" + bit8);
        b[0] = bitToByte(bit8);
        b[1] =(byte) (intValue & 0x7F);

        return b;
    }
    public static byte bitToByte(String bits) {
        int len = bits.length();
        if (len != 8) {
            throw new IllegalArgumentException("Invalid bit sequence: " + bits);
        }
        byte result = 0;
        for (int i = 0; i < len; i++) {
            char bit = bits.charAt(i);
            if (bit != '0' && bit != '1') {
                throw new IllegalArgumentException("Invalid bit sequence: " + bits);
            }
            result = (byte) (result << 1 | (bit == '1' ? 1 : 0));
        }
        return result;
    }
//    public static byte[] longToBytes(long x) {
//        ByteBuffer buffer = ByteBuffer.allocate(8);
//        buffer.putLong(x);
//        buffer.flip(); // 反转缓冲区，为读取做准备
//        byte[] bytes = new byte[4];
//        buffer.get(bytes, 0, 4); // 只获取前4个字节
//        return bytes;
//    }

    public static boolean[] byteTo8Bits(byte b) {
        boolean[] bits = new boolean[8];
        for (int i = 0; i < 8; i++) {
            bits[i] = (b & (1 << i)) != 0;
        }
        return bits;
    }
    public static byte[] longToBytes(long x) {
        byte[] bytes = new byte[4];
        for (int i = 0; i < 4; i++) {
            bytes[i] = (byte) (x >>> (i * 8));
        }
        return bytes;
    }
    public static long bytesToLong(byte[] bytes) {
        return (bytes[3] & 0xFF) << 24|(bytes[2] & 0xFF) << 16|(bytes[1] & 0xFF) << 8 | (bytes[0] & 0xFF);

    }

    public static byte[] floatTo2Byte(String value) {
        Float f = Float.parseFloat(value)*1.852f;
       // int intBits = Float.floatToIntBits(f);
        short intBits = (short)  Math.round(f);
        ByteBuffer buffer = ByteBuffer.allocate(2).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort(intBits); // 将short值写入ByteBuffer
// 将ByteBuffer转换为byte数组
        byte[] result = buffer.array();
        return result;

      /*  byte[] bytes = new byte[2];

        bytes[0] = (byte) (intBits >> 8); // 取高8位
        bytes[1] = (byte) intBits;        // 取低8位

        return bytes;

       */
    }
    public static byte[] ChineseToBytes(String x) {
        try {
            byte[] data = x.getBytes("GBK");
//            byte[] res = new byte[data.length+1];
//            res[0] = (byte) 0xA4;
//            System.arraycopy(data, 0, res, 1, data.length);
//            return res;
            return data;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static String BytesToChinese(byte[] bytes) throws UnsupportedEncodingException {
       return new String(bytes, "GBK");
    }
    public static byte[] ChineseToBytes2(String x) {
        try {
            byte[] data = x.getBytes("GBK");
            byte[] res = new byte[data.length+1];
            res[0] = (byte) 0xA4;
            System.arraycopy(data, 0, res, 1, data.length);
            return res;
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static String BytesToChinese2(byte[] bytes) throws UnsupportedEncodingException {
        byte[] res = new byte[bytes.length-1];
        System.arraycopy(bytes, 1, res, 0, bytes.length-1);
        return new String(res, "GBK");
    }
    public static byte generateChecksum(byte[] data) {
        byte checksum = 0;
        for (int i =1;i<data.length;i++) {
            byte b = data[i];
            checksum ^= b;
        }
        return checksum;
    }

    public static List<byte[]> cutData(byte[] data,int num,int MIYAO,String MIYAOTYPE){
        List<byte[]> datas = new ArrayList<>();
        int sum = data.length/num;
       // Log.i("zxycut",encodeHexStr(data));

        for (int i = 0 ;i <sum;i++){

            byte [] dan = new byte[num];
            System.arraycopy(data, i*num, dan, 0, dan.length);

            if(MIYAO==1){

                String rand_dat = "/data/zxy/rand_outtest1.dat";
                Log.i("源数据",HexFormatUtils.encodeHexStr(dan));
                byte[]  bytecont = JniUtils.enc_data(rand_dat, dan,dan.length,MIYAOTYPE);
                Log.i("jiami",HexFormatUtils.encodeHexStr(bytecont));
//                byte[] ix2 =  JniUtils.dec_data(rand_dat, bytecont,bytecont.length,MIYAOTYPE);
//                Log.i("jiemi",HexFormatUtils.encodeHexStr(ix2));

                datas.add(bytecont);
            }else {
                Log.i("zxycut","4");
                datas.add(dan);
            }
            Log.i("zxycut"+i,encodeHexStr(dan));
        }
        if(data.length%num!=0){

            byte [] dan = new byte[data.length%num];
            System.arraycopy(data, sum*num, dan, 0, dan.length);

            if(MIYAO==1){

                String rand_dat = "/data/zxy/rand_outtest1.dat";
                byte[]  bytecont = JniUtils.enc_data(rand_dat, dan,dan.length,MIYAOTYPE);
                datas.add(bytecont);

            }else {
                datas.add(dan);
            }
           // Log.i("zxycutend",encodeHexStr(dan));
        }
        return datas;
    }

    public static byte[] intTo2Bytes(int value) {
        byte[] bytes = new byte[2];

        bytes[0] = (byte) (value & 0xFF); // 低位字节
        bytes[1] = (byte) (value >> 8); // 高位字节
        return bytes;
    }
    public static byte[] intTo2BytesMQ(int value) {
        // 只使用低24位
        int low24Bits = value & 0x00FFFFFF; // 0x00FFFFFF是24位的掩码

        // 将整数拆分为三个字节
        byte[] bytes = new byte[3];
        bytes[0] = (byte)(low24Bits & 0xFF); // 取最低8位
        bytes[1] = (byte)((low24Bits >> 8) & 0xFF); // 中间8位
        bytes[2] = (byte)((low24Bits >> 16) & 0xFF); // 最高8位
        return bytes;
    }
    public static int Bytetoint2(byte[] bytes) {
          int value = ((bytes[0] & 0xFF) |
                ((bytes[1] & 0xFF) << 8) |
                ((bytes[2] & 0xFF) << 16));
        return value;

    }
    public static int Bytetoint(byte byte1,byte byte2){
        return (byte2 & 0xFF) << 8 | (byte1 & 0xFF);
    }

}

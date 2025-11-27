package com.zxy.ase_model;

public class JniUtils {
    static {
        System.loadLibrary("JNISample");
    }
    public static native String getJniString();
    public static native byte[]  enc_data(String keyfilepath,byte[] inbuf,int inbuflen,String pwd);
    public static native byte[]  dec_data(String keyfilepath,byte[] inbuf,int inbuflen,String pwd);
}

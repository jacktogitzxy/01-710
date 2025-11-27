#include "com_zxy_t710_JniUtils.h"
#include "aes_local.h"
#include <stdio.h>
#include <stdlib.h>
#include <memory.h>


JNIEXPORT jstring JNICALL Java_com_zxy_ase_1model_JniUtils_getJniString
  (JNIEnv *env, jclass){
	 // new 一个字符串，返回Hello World
    return env -> NewStringUTF("jni return string");
}

int enc_data( char* keyfilepath,unsigned char *inbuf,int inbuflen,unsigned char *outbuf,char pw[16]){
    FILE *fp_k;
    FILE *fp_i;
    int fileindex;
    int keyfilelen;
    unsigned char key[32]={0};
    unsigned char *keybuf;
    unsigned char *keystream2;
    unsigned char ctrin[16]={
        0x52U, 0x09U, 0x6aU, 0xd5U, 0x30U, 0x36U, 0xa5U, 0x38U,
        0xbfU, 0x40U, 0xa3U, 0x9eU, 0x81U, 0xf3U, 0xd7U, 0xfbU,};
    AES_KEY aeskey;

    for(int i=0;i<16;i++)
        ctrin[i]^=pw[i];

    fp_k=fopen(keyfilepath,"rb");
    if(fp_k==NULL){
    LOGI("fp_k%0x,",1);
        return -1;
    }
    fseek(fp_k,0,SEEK_END);
    keyfilelen=ftell(fp_k);
    fseek(fp_k,0,SEEK_SET);

    fp_i=fopen("/data/zxy/index.dat","rb");
    if(fp_i==NULL)   return -2;

    fread(&fileindex,4,1,fp_i);

    fclose(fp_i);

    if((fileindex+inbuflen)>keyfilelen){
        return -3;
    }

    fseek(fp_k,fileindex,SEEK_SET);
    keybuf=(unsigned char *)malloc(inbuflen);
    if(keybuf==NULL)
        return -4;

    keystream2=(unsigned char *)malloc(inbuflen+16);
    if(keybuf==NULL)
        return -4;
    fread(keybuf,inbuflen,1,fp_k);

    if(inbuflen>32)memcpy(key,keybuf,32);
    else memcpy(key,keybuf,inbuflen);

    AES_set_encrypt_key(key,256,&aeskey);
    for(int i=0;i<(inbuflen/16+1);i++){
        ctrin[0]+=i&0xff;
        ctrin[1]+=(i>>8)&0xff;
        ctrin[2]+=(i>>16)&0xff;
        ctrin[3]+=(i>>24)&0xff;
        AES_encrypt(ctrin,keystream2+i*16,&aeskey);
    }

    memcpy(outbuf,&fileindex,4);

    for(int i=0;i<inbuflen;i++){

            outbuf[4+i]=inbuf[i]^keybuf[i]^keystream2[i];
    }

    fileindex+=inbuflen;

    fp_i=fopen("/data/zxy/index.dat","wb");
    fwrite(&fileindex,4,1,fp_i);
    fclose(fp_i);
 LOGI("fclose%0x,",1);
    return 1;
}

int dec_data(char* keyfilepath,unsigned char *inbuf,int inbuflen,unsigned char *outbuf,char pw[16]){
    FILE *fp_k;
    FILE *fp_i;
    int fileindex;
    int keyfilelen;
    unsigned char key[32]={0};
    unsigned char *keybuf;
    unsigned char *keystream2;
    unsigned char ctrin[16]={
        0x52U, 0x09U, 0x6aU, 0xd5U, 0x30U, 0x36U, 0xa5U, 0x38U,
        0xbfU, 0x40U, 0xa3U, 0x9eU, 0x81U, 0xf3U, 0xd7U, 0xfbU,};
    AES_KEY aeskey;

    for(int i=0;i<16;i++)
        ctrin[i]^=pw[i];

    fp_k=fopen(keyfilepath,"rb");
    if(fp_k==NULL){

        return -1;
    }
    fseek(fp_k,0,SEEK_END);
    keyfilelen=ftell(fp_k);
    fseek(fp_k,0,SEEK_SET);


    memcpy(&fileindex,inbuf,4);

    inbuflen-=4;

    if((fileindex+inbuflen)>keyfilelen){
        return -3;
    }

    fseek(fp_k,fileindex,SEEK_SET);
    keybuf=(unsigned char *)malloc(inbuflen);
    if(keybuf==NULL)
        return -4;

    keystream2=(unsigned char *)malloc(inbuflen+16);
    if(keybuf==NULL)
        return -4;


    fread(keybuf,inbuflen,1,fp_k);

    if(inbuflen>32)memcpy(key,keybuf,32);
    else memcpy(key,keybuf,inbuflen);

    AES_set_encrypt_key(key,256,&aeskey);
    for(int i=0;i<(inbuflen/16+1);i++){
        ctrin[0]+=i&0xff;
        ctrin[1]+=(i>>8)&0xff;
        ctrin[2]+=(i>>16)&0xff;
        ctrin[3]+=(i>>24)&0xff;
        AES_encrypt(ctrin,keystream2+i*16,&aeskey);
    }

    for(int i=0;i<inbuflen;i++){

            outbuf[i]=inbuf[i+4]^keybuf[i]^keystream2[i];
    }

    return 1;
}


char*   Jstring2CStr(JNIEnv*   env,   jstring   jstr)
{
 char*   rtn   =   NULL;
 jclass   clsstring   =   env->FindClass("java/lang/String");
 jstring   strencode   =   env->NewStringUTF("utf-8");
 jmethodID   mid   =   env->GetMethodID(clsstring,   "getBytes",   "(Ljava/lang/String;)[B");
 jbyteArray   barr=   (jbyteArray)env->CallObjectMethod(jstr,mid,strencode);
 jsize   alen   =   env->GetArrayLength(barr);
 jbyte*   ba   =   env->GetByteArrayElements(barr,JNI_FALSE);
 if(alen   >   0)
 {
  rtn   =   (char*)malloc(alen+1);         //new   char[alen+1];
  memcpy(rtn,ba,alen);
  rtn[alen]=0;
 }
 env->ReleaseByteArrayElements(barr,ba,0);
 return rtn;
 }
unsigned char*   JbyteArray2CStr(JNIEnv*   env,   jbyteArray   byteArray){
    jsize length = env->GetArrayLength(byteArray);
    jbyte *bytes = env->GetByteArrayElements(byteArray, NULL);
    unsigned char* ucArray = new unsigned char[length];
    memcpy(ucArray, bytes, length);
    // 确保释放内存
    env->ReleaseByteArrayElements(byteArray, bytes, 0);
 return ucArray;
}



static bool isEnableLog = false;
JNIEXPORT jbyteArray   JNICALL Java_com_zxy_ase_1model_JniUtils_enc_1data
  (JNIEnv *env, jclass, jstring keypath, jbyteArray in, jint inbuflen, jstring pwd){
          unsigned char mi[1324];
      unsigned char* ming2 =JbyteArray2CStr(env,in);
        // 使用charArray的代码...

//"/data/zxy/rand_outtest1.dat"
 int res = enc_data(Jstring2CStr(env,keypath),ming2,inbuflen,mi,Jstring2CStr(env,pwd));
LOGI("res%0x,",res);
 jbyteArray jarray = env->NewByteArray(inbuflen+4);
    env->SetByteArrayRegion(jarray, 0, inbuflen+4, reinterpret_cast<jbyte*>(mi));

    LOGI("-------------------------------------------------------------------------------------------enc_test");

  for(int i=0;i<inbuflen;i++){
            // LOGI("mi%0x,",mi[i]);
              // LOGI("mi%0x,",ming3[i]);
              //   LOGI("mi%0x,",ming2[i]);
            //  LOGI("mi%0x,",ming[i]==ming2[i]);
             }
    // 如果buf是从原生代码分配的，需要释放它
  //  free(mi); // 或者相应的释放函数
    return jarray;
  }
JNIEXPORT jbyteArray  JNICALL Java_com_zxy_ase_1model_JniUtils_dec_1data
 (JNIEnv *env, jclass, jstring keypath, jbyteArray in, jint inbuflen, jstring pwd){
 unsigned char jiemi[1324];
  unsigned char* mi =JbyteArray2CStr(env,in);

int res = dec_data(Jstring2CStr(env,keypath),mi,inbuflen,jiemi,Jstring2CStr(env,pwd));
LOGI("res%0x,",res);
  LOGI("-------------------------------------------------------------------------------------------dec_test");
          jbyteArray jarray = env->NewByteArray(inbuflen-4);
             env->SetByteArrayRegion(jarray, 0, inbuflen-4, reinterpret_cast<jbyte*>(jiemi));
return jarray;
 }


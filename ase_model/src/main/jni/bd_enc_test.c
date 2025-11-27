#include <stdio.h>
#include <stdlib.h>
#include <memory.h>
#include "aes_local.h"


int enc_data(char * keyfilepath,unsigned char *inbuf,int inbuflen,unsigned char *outbuf,char pw[16]){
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

    fp_i=fopen("index.dat","rb");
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

    fp_i=fopen("index.dat","wb");
    fwrite(&fileindex,4,1,fp_i);
    fclose(fp_i);
    
    return 1;
}

int dec_data(char * keyfilepath,unsigned char *inbuf,int inbuflen,unsigned char *outbuf,char pw[16]){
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


int test(){
    FILE *fp;
    unsigned char buf[4]={0};
    unsigned char ming[1280]={0};
    unsigned char mi[1324];
    unsigned char jiemi[1324];
    char pw[16]="1234567890abcedf";

    /*
    fp=fopen("index.dat","wb");
    fwrite(buf,4,1,fp);
    fclose(fp);

    */

   enc_data("rand_outtest1.dat",ming,200,mi,pw);
   printf("enc _test \n\nming:");
   for(int i=0;i<200;i++)
   printf("%0x,",ming[i]);
   printf("\n\nmi;");

   for(int i=0;i<204;i++)
   printf("%0x,",mi[i]);

   dec_data("rand_outtest1.dat",mi,204,jiemi,pw);

   printf("\n\n");
   for(int i=0;i<200;i++)
   printf("%0x,",jiemi[i]);
}

void main(){


    test();
    printf("test over\n");
}
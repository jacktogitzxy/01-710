LOCAL_PATH := $(call my-dir)
include $(CLEAR_VARS)

LOCAL_MODULE := JNISample
LOCAL_SRC_FILES := com_zxy_t710_JniUtils.cpp aes_asm.c
LOCAL_LDLIBS := -llog

include $(BUILD_SHARED_LIBRARY)
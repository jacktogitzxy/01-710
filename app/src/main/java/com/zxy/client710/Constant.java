package com.zxy.client710;

public class Constant {
    public static int port= 8888;
    public static final String devPath4G = "dev/ttyUSB1";
    public static final String devPathBD2 = "dev/ttyS0";
    public static final int baudRate = Integer.decode("115200");

    public static final String devPathBD = "dev/ttyS2";
    //public static final String[] commands = new String[]{"chmod 777 /dev/ttyUSB1"};
    public static String ACTION_CALL= "com.zxy.call_phone";
    public static String ACTION_CALL_EXT= "CALL";
    public static String ACTION_CALL_EXT_NUM= "PHONE";
    public static String ACTION_MSG_DETAIL= "MSG_DETAIL";
    public static String ACTION_MSG= "com.zxy.msg_phone";
    public static String ACTION_MSG_EXT= "MSG";
    public static String ACTION_BDMSG= "com.zxy.bdmsg_phone";
    public static String ACTION_BDMSG_EXT= "BDMSG";
    public static final int BASE_UDP_PORT= 8888;
    public static final String BASE_UDP_HOST="8.134.218.93";//"192.168.1.27";//"8.134.218.93";
    public static final String BASE_UDP_LOCAL_HOST="127.0.0.1";
    public static final int BASE_UDP_LOCAL_PORT=1234;
//MQTT
    public static String ACTION_SETTING_MSG= "com.zxy.settings";
    public static String serverURI = "tcp://59.110.125.231:1883";
    public static String username = "bflk";
    public static String password = "Bflk123*";
    public static String clientID="BT255";//"241115141541040001";//241105142300010001
    public static String subscribe = "bdcs/BT255/sub";//"bdcs/241115141541040001/sub";
    public static String pushtopic = "msg_data_center/BT255";//"message_center_mailbox";
    public static String ACTION_SEND_FILE= "com.zxy.sendfile";
    public static int BDSTATETIMMER= 4;
    //
    public static String ACTION_SETTING_MSG_REFRESH= "com.zxy.settings.refresh";
}

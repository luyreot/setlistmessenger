package com.dsmndev.setlistmessenger.utils;

public final class Const
{
    private static final String packageName = "com.dsmndev.setlistmessenger";
    // notification vars, CHANGES TO THESE REQUIRES AN APP REINSTALL
    public static final String NOTIFICATION_CHANNEL_ID_1 = "Background Service";
    public static final String NOTIFICATION_CHANNEL_ID_2 = "Song Messages";
    public static final String NOTIFICATION_CHANNEL_ID_3 = "Quick Messages";
    public static final String NOTIFICATION_CHANNEL_ID_4 = "Song or Setlist Messages";
    public static final int NOTIFICATION_ID_1 = 1;
    public static final int NOTIFICATION_ID_2 = 2;
    public static final int NOTIFICATION_ID_3 = 3;
    public static final int NOTIFICATION_ID_4 = 4;

    // intent actions vars
    public static final String INTENT_ACTION_START_SERVER_SERVICE = packageName.concat(".START_SERVER");
    public static final String INTENT_ACTION_STOP_SERVER_SERVICE = packageName.concat(".STOP_SERVER");
    public static final String INTENT_ACTION_START_CLIENT_SERVICE = packageName.concat(".START_CLIENT");
    public static final String INTENT_ACTION_STOP_CLIENT_SERVICE = packageName.concat(".STOP_CLIENT");
    public static final String INTENT_ACTION_SONG_LIST_STATE_CHANGED = packageName.concat(".SONG_LIST_STATE_CHANGED");
    public static final String INTENT_ACTION_NETWORK_STATE_CHANGED = packageName.concat(".NETWORK_STATE_CHANGED");
    public static final String INTENT_ACTION_RECEIVED_SONG_LIST_VIA_NOTIFICATION = packageName.concat(".RECEIVED_SONG_LIST_VIA_NOTIFICATION");
    public static final String INTENT_ACTION_UPDATED_SONG_LIST_VIA_NOTIFICATION = packageName.concat(".UPDATED_SONG_LIST_VIA_NOTIFICATION");
    public static final String INTENT_ACTION_RECEIVED_SET_LIST_VIA_NOTIFICATION = packageName.concat(".RECEIVED_SET_LIST_VIA_NOTIFICATION");
    public static final String INTENT_ACTION_UPDATED_SET_LIST_VIA_NOTIFICATION = packageName.concat(".UPDATED_SET_LIST_VIA_NOTIFICATION");
    // intent extra vars
    public static final String INTENT_EXTRA_NETWORK_STATE_CHANGED_BOOL = packageName.concat(".network_state_bool");
    public static final String INTENT_EXTRA_ADDED_NEW_SONG_VIA_NOTIFICATION = packageName.concat(".added_new_song_via_notification");

    // server vars
    public static final int SERVER_DEFAULT_PORT = 9090;
    public static final int[] SERVER_AUXILIARY_PORTS = {4444, 5555, 10010, 12999}; // 5555, 5858, 6161, 6363, 7447, 8100, 8686, 9191, 16567, 18300, 24842, 44444
    public static final int CLIENT_SOCKET_ESTABLISH_CONNECTION_TIMEOUT = 2000;
    public static final int CLIENT_SOCKET_CHECK_CONNECTION_TIMEOUT = 15000;
    public static final int CLIENT_SOCKET_MAX_TIMEOUT_LIMIT = 1;
    public static final String SOCKET_PING_MSG = "ping";
    public static final String SOCKET_PONG_MSG = "pong";

    // json tags vars
    public static final String JSON_FILE_NAME_SONG_LIST_TAG = packageName.concat(".song_list_data");
    public static final String JSON_FILE_NAME_SET_LIST_NAMES_TAG = packageName.concat(".set_list_names_data");
    public static final String JSON_FILE_NAME_SET_LIST_TAG = packageName.concat(".set_list_data.");
    public static final String JSON_FILE_NAME_QUICK_MESSAGES_TAG = packageName.concat(".quick_messages_data"); // initially .normal_messages_data

    public static final String JSON_SONG_AUTHOR_TAG = "author_name";
    public static final String JSON_SONG_TITLE_TAG = "song_title";
    public static final String JSON_QUICK_MESSAGE_TAG = "quick_message";

    // messages
    public static final String JSON_MSG_TYPE_TAG = "msg_type";
    public static final String JSON_MSG_CONTENTS_TAG = "msg_contents";
    public static final String JSON_MSG_SONG_NEXT1_TAG = "song_next1";
    public static final String JSON_MSG_SONG_NEXT2_TAG = "song_next2";

    // other vars
    public static final String LAST_SERVER_IP_DEFAULT_VALUE = "192.168.0.0";
    public static final int INPUT_DIALOG_TEXT_MAX_LENGTH = 24;
    public static final String SCREEN_WAKE_LOCK_TAG = packageName.concat(":songnotificationwakelock");
    public static final String SCREEN_WAKE_LOCK_TAG_CPU = packageName.concat(":songnotificationwakelockcpu");
    public static final int SCREEN_WAKE_LOCK_TIMEOUT = 10000;
}

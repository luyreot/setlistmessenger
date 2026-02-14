package com.dsmndev.setlistmessenger.utils;

public class MyEnums
{
    /**
     * Used for sorting song lists by author name or song title.
     */
    public enum SortType
    {
        AUTHOR_NAME,
        SONG_TITLE,
        NONE;

        public static int getIntValOf(SortType enumVal)
        {
            switch (enumVal)
            {
                case AUTHOR_NAME:
                    return 0;
                case SONG_TITLE:
                    return 1;
                default:
                    return -1;
            }
        }

        public static SortType getEnumValOf(int intVal)
        {
            switch (intVal)
            {
                case 0:
                    return AUTHOR_NAME;
                case 1:
                    return SONG_TITLE;
                default:
                    return NONE;
            }
        }
    }

    /**
     * Used for labeling different types of messages.
     */
    public enum MessageType
    {
        SONG_MESSAGE,
        QUICK_MESSAGE,
        SONG_LIST_MESSAGE,
        SET_LIST_MESSAGE,
        NONE;

        public static int getIntValOf(MessageType enumVal)
        {
            switch (enumVal)
            {
                case SONG_MESSAGE:
                    return 0;
                case QUICK_MESSAGE:
                    return 1;
                case SONG_LIST_MESSAGE:
                    return 2;
                case SET_LIST_MESSAGE:
                    return 3;
                default:
                    return -1;
            }
        }

        public static MessageType getEnumValOf(int intVal)
        {
            switch (intVal)
            {
                case 0:
                    return SONG_MESSAGE;
                case 1:
                    return QUICK_MESSAGE;
                case 2:
                    return SONG_LIST_MESSAGE;
                case 3:
                    return SET_LIST_MESSAGE;
                default:
                    return NONE;
            }
        }
    }

    /**
     * Used when creating different types of notifications.
     */
    public enum NotificationType
    {
        SERVER, CLIENT, SONG_MESSAGE, QUICK_MESSAGE, SONG_LIST, SET_LIST
    }

    public enum SettingType
    {
        NOTIFICATION_SONG_DISPLAY_ORDER, SONG_LIST_SORT_TYPE, AUTOSAVE, CHANGE_BACKGROUND, AUTO_COLLAPSE, TAP_TO_EDIT
    }
}

package com.dsmndev.setlistmessenger.utils;

public final class QuickMessageNotificationsHistory
{
    private static QuickMessageNotificationsHistory instance;

    public static QuickMessageNotificationsHistory getInstance()
    {
        if (instance == null) instance = new QuickMessageNotificationsHistory();
        return instance;
    }

    private String msg1;
    private String msg2;

    private QuickMessageNotificationsHistory()
    {
        resetQuickMessageNotificationsHistory();
    }

    public String getMsg1()
    {
        return msg1;
    }

    public String getMsg2()
    {
        return msg2;
    }

    public void onNewMessageReceived(String newMessage)
    {
        msg2 = msg1;
        msg1 = newMessage;
    }

    public void resetQuickMessageNotificationsHistory()
    {
        msg1 = "";
        msg2 = "";
    }
}

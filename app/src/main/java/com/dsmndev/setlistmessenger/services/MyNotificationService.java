package com.dsmndev.setlistmessenger.services;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.os.PowerManager;
import android.support.annotation.Nullable;
import android.support.v4.app.NotificationCompat;
import android.support.v4.app.NotificationManagerCompat;
import android.support.v4.content.LocalBroadcastManager;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.main.MainActivity;
import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.receivers.MyNotificationActionReceiver;
import com.dsmndev.setlistmessenger.receivers.WifiStateReceiver;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.IO;
import com.dsmndev.setlistmessenger.utils.MyEnums;
import com.dsmndev.setlistmessenger.utils.NextSongNotificationsHistory;
import com.dsmndev.setlistmessenger.utils.QuickMessageNotificationsHistory;
import com.dsmndev.setlistmessenger.utils.SharedSettingsManager;
import com.dsmndev.setlistmessenger.utils.SongsManager;

import java.lang.ref.WeakReference;

public class MyNotificationService extends Service
{
    private NotificationManagerCompat notificationManager;

    @Override
    public void onCreate()
    {
        super.onCreate();
        notificationManager = NotificationManagerCompat.from(this);
        // register local broadcast receiver
        LocalBroadcastManager.getInstance(this).registerReceiver(wifiStateReceiver, new IntentFilter(Const.INTENT_ACTION_NETWORK_STATE_CHANGED));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId)
    {
        String action = intent.getAction();

        // stop current running server or client service
        if (Const.INTENT_ACTION_STOP_SERVER_SERVICE.equals(action) || Const.INTENT_ACTION_STOP_CLIENT_SERVICE.equals(action))
        {
            stopMe();
            return START_NOT_STICKY;
        }

        if (Const.INTENT_ACTION_START_SERVER_SERVICE.equals(action) || Const.INTENT_ACTION_START_CLIENT_SERVICE.equals(action))
        {
            // create a background service for server or client
            Intent notificationIntent = new Intent(this, MainActivity.class);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);
            Notification notification;

            if (Const.INTENT_ACTION_START_SERVER_SERVICE.equals(action))
            {
                // SERVER
                String contentText = "";
                String ip = WifiStateReceiver.getLocalIpAddress(this);

                if (ip != null)
                    contentText = getResources().getString(R.string.notification_text_server).concat(ip);

                notification = createNotification(MyEnums.NotificationType.SERVER,
                        Const.NOTIFICATION_CHANNEL_ID_1, R.drawable.ic_server, getResources().getString(R.string.notification_title_server), contentText,
                        NotificationCompat.PRIORITY_MAX, NotificationCompat.CATEGORY_SERVICE, false, R.color.colorPrimary, Notification.DEFAULT_ALL, pendingIntent);

                Server.getInstance().setMyNotificationServiceWeakReference(new WeakReference<>(this));

                if (notification != null && Server.getInstance().startThreadService())
                {
                    startForeground(Const.NOTIFICATION_ID_1, notification);
                    return START_NOT_STICKY;
                }
            } else if (Const.INTENT_ACTION_START_CLIENT_SERVICE.equals(action))
            {
                // CLIENT
                String contentText = "";

                if (WifiStateReceiver.getLastServerIp() != null)
                    contentText = getResources().getString(R.string.notification_text_client).concat(WifiStateReceiver.getLastServerIp());

                notification = createNotification(MyEnums.NotificationType.CLIENT,
                        Const.NOTIFICATION_CHANNEL_ID_1, R.drawable.ic_client, getResources().getString(R.string.notification_title_client), contentText,
                        NotificationCompat.PRIORITY_MAX, NotificationCompat.CATEGORY_SERVICE, false, R.color.colorPrimary, Notification.DEFAULT_ALL, pendingIntent);

                Client.getInstance().setMyNotificationServiceWeakReference(new WeakReference<>(this));

                if (notification != null && Client.getInstance().startThreadService())
                {
                    startForeground(Const.NOTIFICATION_ID_1, notification);
                    return START_NOT_STICKY;
                }
            }
        }

        stopMe();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy()
    {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(wifiStateReceiver);
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent)
    {
        return null;
    }

    public void stopMe()
    {
        stopForeground(true);
        stopSelf();
        NextSongNotificationsHistory.getInstance().resetNextSongNotificationsHistory();
        QuickMessageNotificationsHistory.getInstance().resetQuickMessageNotificationsHistory();
        SongsManager.getInstance().clearSongsReceivedViaNotification();
    }

    /**
     * Called when a server or client receives a message in order to display a specific notification.
     *
     * @param msg
     */
    public void showNotification(MyMessage msg)
    {
        switch (msg.getMsgType())
        {
            case SONG_MESSAGE:
                showSongMessageNotification(msg);
                break;
            case QUICK_MESSAGE:
                showQuickMessageNotification(msg);
                break;
            case SONG_LIST_MESSAGE:
                showSongListMessageNotification(msg);
                break;
            case SET_LIST_MESSAGE:
                showSetListMessageNotification(msg);
                break;
            default:
                return;
        }
    }

    private void showSongMessageNotification(MyMessage msg)
    {
        // update the song notification history
        if (!msg.didSetNextSongsFromMessage()) return;

        // create and show the notification
        String contentTitle = NextSongNotificationsHistory.getInstance().getNext1() == null ? "" : "\u25B6 ".concat(NextSongNotificationsHistory.getInstance().getNext1().getSongStringForNotification());
        String contentText = NextSongNotificationsHistory.getInstance().getNext2() == null ? "" : "\u25B6\u25B6 ".concat(NextSongNotificationsHistory.getInstance().getNext2().getSongStringForNotification());

        Notification notification = createNotification(MyEnums.NotificationType.SONG_MESSAGE, Const.NOTIFICATION_CHANNEL_ID_2, R.drawable.ic_note, contentTitle, contentText,
                NotificationCompat.PRIORITY_MAX, NotificationCompat.CATEGORY_MESSAGE, false, R.color.colorPrimary, Notification.DEFAULT_ALL, null);

        if (notification != null)
        {
            getScreenWakeLock();
            notificationManager.notify(Const.NOTIFICATION_ID_2, notification);
        }

        // add next songs to the song list and update the song list view if that fragment is in the foreground and if the song was actually added
        if (SharedSettingsManager.getInstance().isAutosaveSongsEnabled())
        {
            boolean anySongWasAdded = false;

            if (NextSongNotificationsHistory.getInstance().getNext1() != null && SongsManager.getInstance().addSong(NextSongNotificationsHistory.getInstance().getNext1()))
            {
                anySongWasAdded = true;
                Intent updateSongListViewIntent = new Intent(Const.INTENT_ACTION_SONG_LIST_STATE_CHANGED);
                updateSongListViewIntent.putExtra(Const.INTENT_EXTRA_ADDED_NEW_SONG_VIA_NOTIFICATION, NextSongNotificationsHistory.getInstance().getNext1());
                LocalBroadcastManager.getInstance(this).sendBroadcast(updateSongListViewIntent);
            }

            if (NextSongNotificationsHistory.getInstance().getNext2() != null && SongsManager.getInstance().addSong(NextSongNotificationsHistory.getInstance().getNext2()))
            {
                anySongWasAdded = true;
                Intent updateSongListViewIntent = new Intent(Const.INTENT_ACTION_SONG_LIST_STATE_CHANGED);
                updateSongListViewIntent.putExtra(Const.INTENT_EXTRA_ADDED_NEW_SONG_VIA_NOTIFICATION, NextSongNotificationsHistory.getInstance().getNext2());
                LocalBroadcastManager.getInstance(this).sendBroadcast(updateSongListViewIntent);
            }

            if (anySongWasAdded) IO.saveSongListData(this);
        }
    }

    /**
     * Used only when this device has sent a message, to updates its own song notification.
     * Next songs already set in {@link com.dsmndev.setlistmessenger.fragments.songlist.SongListAdapter#sendMessage(int, int, boolean)}.
     */
    public void showOwnSongMessageNotification()
    {
        if (NextSongNotificationsHistory.getInstance().areBothNextSongsNull()) return;

        // create and show the notification
        String contentTitle = NextSongNotificationsHistory.getInstance().getNext1() == null ? "" : "\u25B6 ".concat(NextSongNotificationsHistory.getInstance().getNext1().getSongStringForNotification());
        String contentText = NextSongNotificationsHistory.getInstance().getNext2() == null ? "" : "\u25B6\u25B6 ".concat(NextSongNotificationsHistory.getInstance().getNext2().getSongStringForNotification());

        Notification notification = createNotification(MyEnums.NotificationType.SONG_MESSAGE, Const.NOTIFICATION_CHANNEL_ID_2, R.drawable.ic_note, contentTitle, contentText,
                NotificationCompat.PRIORITY_MAX, NotificationCompat.CATEGORY_MESSAGE, false, R.color.colorPrimary, Notification.DEFAULT_ALL, null);

        if (notification != null) notificationManager.notify(Const.NOTIFICATION_ID_2, notification);
    }

    private void showQuickMessageNotification(MyMessage msg)
    {
        if (!msg.didSetQuickMessageFromMessage()) return;

        // create and show the notification
        String contentTitle = QuickMessageNotificationsHistory.getInstance().getMsg1();
        String contentText = QuickMessageNotificationsHistory.getInstance().getMsg2();

        Notification notification = createNotification(MyEnums.NotificationType.QUICK_MESSAGE, Const.NOTIFICATION_CHANNEL_ID_3, R.drawable.ic_quick_messages, contentTitle, contentText,
                NotificationCompat.PRIORITY_MAX, NotificationCompat.CATEGORY_MESSAGE, false, R.color.colorPrimary, Notification.DEFAULT_ALL, null);

        if (notification != null)
        {
            getScreenWakeLock();
            notificationManager.notify(Const.NOTIFICATION_ID_3, notification);
        }
    }

    private void showSongListMessageNotification(MyMessage msg)
    {
        if (!msg.didSetSongListFromMessage()) return;

        // create and show the notification
        Intent broadcastIntent = new Intent(this, MyNotificationActionReceiver.class);
        broadcastIntent.setAction(Const.INTENT_ACTION_RECEIVED_SONG_LIST_VIA_NOTIFICATION);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, broadcastIntent, PendingIntent.FLAG_UPDATE_CURRENT);

        Notification notification = createNotification(MyEnums.NotificationType.SONG_LIST, Const.NOTIFICATION_CHANNEL_ID_4, R.drawable.ic_song_list,
                getResources().getString(R.string.notification_song_list_received), getResources().getString(R.string.notification_song_set_list_tap_to_add),
                NotificationCompat.PRIORITY_DEFAULT, NotificationCompat.CATEGORY_MESSAGE, true, R.color.colorPrimary, Notification.DEFAULT_ALL, pendingIntent);

        if (notification != null) notificationManager.notify(Const.NOTIFICATION_ID_4, notification);
    }

    private void showSetListMessageNotification(MyMessage msg)
    {
        // TODO add show setlist received notification logic
    }

    private Notification createNotification(MyEnums.NotificationType nType,
                                            String nChannelId, int nSmallIcon, String nContentTitle, String nContentText, int nPriority, String nCategory, boolean autoCancel, int nColor,
                                            int nDefaults, PendingIntent nContentIntent)
    {
        // shared variables by all types of notifications
        NotificationCompat.Builder notification = new NotificationCompat.Builder(this, nChannelId);
        notification.setSmallIcon(nSmallIcon);
        notification.setContentTitle(nContentTitle);
        notification.setContentText(nContentText);
        notification.setPriority(nPriority);
        notification.setCategory(nCategory);
        notification.setAutoCancel(autoCancel);
        notification.setColor(getResources().getColor(nColor));
        // add specific variables depending on the notification type
        if (nType == MyEnums.NotificationType.SERVER || nType == MyEnums.NotificationType.CLIENT)
        {
            if (nContentIntent == null) return null;
            notification.setContentIntent(nContentIntent);
            return notification.build();
        }

        if (nType == MyEnums.NotificationType.SONG_MESSAGE || nType == MyEnums.NotificationType.QUICK_MESSAGE)
        {
            notification.setDefaults(nDefaults);
            return notification.build();
        }

        if (nType == MyEnums.NotificationType.SONG_LIST || nType == MyEnums.NotificationType.SET_LIST)
        {
            if (nContentIntent == null) return null;
            notification.setDefaults(nDefaults);
            notification.setContentIntent(nContentIntent);
            return notification.build();
        }

        return null;
    }

    private void getScreenWakeLock()
    {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);

        if (pm == null) return;

        if (!pm.isScreenOn())
        {
            PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.FULL_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP | PowerManager.ON_AFTER_RELEASE, Const.SCREEN_WAKE_LOCK_TAG);
            wl.acquire(Const.SCREEN_WAKE_LOCK_TIMEOUT);
            PowerManager.WakeLock wl_cpu = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, Const.SCREEN_WAKE_LOCK_TAG_CPU);
            wl_cpu.acquire(Const.SCREEN_WAKE_LOCK_TIMEOUT);
        }
    }

    private final BroadcastReceiver wifiStateReceiver = new BroadcastReceiver()
    {
        @Override
        public void onReceive(Context context, Intent intent)
        {
            if (Const.INTENT_ACTION_NETWORK_STATE_CHANGED.equals(intent.getAction()))
            {
                boolean wifiState = intent.getBooleanExtra(Const.INTENT_EXTRA_NETWORK_STATE_CHANGED_BOOL, false);
                if (!wifiState)
                {
                    Server.getInstance().stopThreadService();
                    Client.getInstance().stopThreadService();
                }
            }
        }
    };
}

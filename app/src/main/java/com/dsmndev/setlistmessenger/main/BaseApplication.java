package com.dsmndev.setlistmessenger.main;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.IO;

/**
 * Called first when the app starts, before any activities.
 */
public class BaseApplication extends Application
{
    @Override
    public void onCreate()
    {
        super.onCreate();
        createNotificationChannels();
        IO.loadData(this);
    }

    /**
     * Creates notification channels for android versions above Oreo.
     */
    private void createNotificationChannels()
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            NotificationChannel channel1 = new NotificationChannel(
                    Const.NOTIFICATION_CHANNEL_ID_1,
                    Const.NOTIFICATION_CHANNEL_ID_1,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel1.setDescription("Displays running background services.");

            NotificationChannel channel2 = new NotificationChannel(
                    Const.NOTIFICATION_CHANNEL_ID_2,
                    Const.NOTIFICATION_CHANNEL_ID_2,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel2.setDescription("Displays received song messages.");

            NotificationChannel channel3 = new NotificationChannel(
                    Const.NOTIFICATION_CHANNEL_ID_3,
                    Const.NOTIFICATION_CHANNEL_ID_3,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel3.setDescription("Displays received quick messages.");

            NotificationChannel channel4 = new NotificationChannel(
                    Const.NOTIFICATION_CHANNEL_ID_4,
                    Const.NOTIFICATION_CHANNEL_ID_4,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel4.setDescription("Displays received song or setlist messages.");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null)
            {
                manager.createNotificationChannel(channel1);
                manager.createNotificationChannel(channel2);
                manager.createNotificationChannel(channel3);
                manager.createNotificationChannel(channel4);
            }
        }
    }
}

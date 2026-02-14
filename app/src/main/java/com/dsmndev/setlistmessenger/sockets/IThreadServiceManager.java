package com.dsmndev.setlistmessenger.sockets;

import com.dsmndev.setlistmessenger.fragments.client.ClientFragment;
import com.dsmndev.setlistmessenger.fragments.server.ServerFragment;
import com.dsmndev.setlistmessenger.main.MainActivity;
import com.dsmndev.setlistmessenger.services.MyNotificationService;

import java.lang.ref.WeakReference;

public interface IThreadServiceManager
{
    /**
     * Reference to the {@link MainActivity} for starting / stopping the foreground service while app is still running.
     *
     * @param mainActivityWeakReference
     */
    void setMainActivityWeakReference(WeakReference<MainActivity> mainActivityWeakReference);

    /**
     * Reference to the respective fragment:
     * ({@link ServerFragment} or {@link ClientFragment}),
     * for updating its views when it's loaded in the view.
     *
     * @param fragmentWeakReference
     */
    void setFragmentWeakReference(WeakReference<?> fragmentWeakReference);

    /**
     * Reference to the running {@link MyNotificationService} for showing notifications,
     * also for starting / stopping or when the app is closed ({@link MainActivity} was destroyed).
     *
     * @param myNotificationServiceWeakReference
     */
    void setMyNotificationServiceWeakReference(WeakReference<MyNotificationService> myNotificationServiceWeakReference);

    void createThreadService();

    boolean startThreadService();

    void stopThreadService();

    boolean isThreadServiceRunning();

    void showOwnSongMessageNotification();
}

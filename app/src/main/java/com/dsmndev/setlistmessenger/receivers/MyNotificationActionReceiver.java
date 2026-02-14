package com.dsmndev.setlistmessenger.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.support.v4.content.LocalBroadcastManager;

import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.IO;
import com.dsmndev.setlistmessenger.utils.MyEnums;
import com.dsmndev.setlistmessenger.utils.SongsManager;

import java.lang.ref.WeakReference;

/**
 * Used only for song and set list updates via notifications.
 */
public class MyNotificationActionReceiver extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (Const.INTENT_ACTION_RECEIVED_SONG_LIST_VIA_NOTIFICATION.equals(intent.getAction()))
        {
            final PendingResult pendingResult = goAsync();
            MyTask asyncTask = new MyTask(pendingResult, new WeakReference<>(context), MyEnums.MessageType.SONG_LIST_MESSAGE);
            asyncTask.execute();
        }
    }

    /**
     * In case saving the new song takes long time to finish we do the operation in a async task so the system doesn't terminate the spawned thread running in the process.
     */
    private static class MyTask extends AsyncTask
    {
        private final PendingResult pendingResult;
        private final WeakReference<Context> context; // NOTE: may or may not be null by the end of this task's work
        private final MyEnums.MessageType msgType;

        private MyTask(PendingResult pendingResult, WeakReference<Context> context, MyEnums.MessageType msgType)
        {
            this.pendingResult = pendingResult;
            this.context = context;
            this.msgType = msgType;
        }

        @Override
        protected Object doInBackground(Object[] objects)
        {
            if (context != null && context.get() != null)
            {
                if (msgType == MyEnums.MessageType.SONG_LIST_MESSAGE)
                {
                    SongsManager.getInstance().copySongsReceivedViaNotification();
                    // update the song list view if that fragment is in the foreground
                    Intent updateSongListViewIntent = new Intent(Const.INTENT_ACTION_UPDATED_SONG_LIST_VIA_NOTIFICATION);
                    LocalBroadcastManager.getInstance(context.get()).sendBroadcast(updateSongListViewIntent);
                    IO.saveSongListData(context.get());
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Object o)
        {
            // Must call finish() so the BroadcastReceiver can be recycled.
            pendingResult.finish();
            super.onPostExecute(o);
        }
    }
}

package com.dsmndev.setlistmessenger.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.dsmndev.setlistmessenger.fragments.client.ClientFragment;
import com.dsmndev.setlistmessenger.fragments.server.ServerFragment;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;

import java.lang.ref.WeakReference;

public class LocalFragmentWifiStateReceiver extends BroadcastReceiver
{
    private WeakReference<ServerFragment> serverFragmentWeakReference;
    private WeakReference<ClientFragment> clientFragmentWeakReference;

    public LocalFragmentWifiStateReceiver(WeakReference<?> fragmentWeakReference)
    {
        if (fragmentWeakReference.get() instanceof ServerFragment)
            this.serverFragmentWeakReference = (WeakReference<ServerFragment>) fragmentWeakReference;

        if (fragmentWeakReference.get() instanceof ClientFragment)
            this.clientFragmentWeakReference = (WeakReference<ClientFragment>) fragmentWeakReference;
    }

    private void updateFragmentViews(final boolean wifiState)
    {
        if (serverFragmentWeakReference != null)
        {
            serverFragmentWeakReference.get().getActivity().runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    serverFragmentWeakReference.get().updateViewsOnWifiStateChanged(wifiState);
                }
            });
        }

        if (clientFragmentWeakReference != null)
        {
            clientFragmentWeakReference.get().getActivity().runOnUiThread(new Runnable()
            {
                @Override
                public void run()
                {
                    clientFragmentWeakReference.get().updateViewsOnWifiStateChanged(wifiState);
                }
            });
        }
    }

    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (Const.INTENT_ACTION_NETWORK_STATE_CHANGED.equals(intent.getAction()))
        {
            boolean wifiState = intent.getBooleanExtra(Const.INTENT_EXTRA_NETWORK_STATE_CHANGED_BOOL, false);
            if (wifiState)
            {
                updateFragmentViews(true);
            } else
            {
                Server.getInstance().stopThreadService();
                Client.getInstance().stopThreadService();
                updateFragmentViews(false);
            }
        }
    }
}

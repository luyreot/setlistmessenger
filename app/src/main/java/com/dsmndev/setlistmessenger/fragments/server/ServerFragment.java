package com.dsmndev.setlistmessenger.fragments.server;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.content.LocalBroadcastManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.receivers.LocalFragmentWifiStateReceiver;
import com.dsmndev.setlistmessenger.receivers.WifiStateReceiver;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;

import java.lang.ref.WeakReference;

public class ServerFragment extends Fragment implements View.OnClickListener
{
    private Button serverStartBtn;
    private TextView serverStatusTextView, serverIpTextView, serverConnectedClientsTextView;
    private BroadcastReceiver wifiStateReceiver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        WeakReference<ServerFragment> serverFragmentWeakReference = new WeakReference<>(this);
        Server.getInstance().setFragmentWeakReference(serverFragmentWeakReference);

        View view = inflater.inflate(R.layout.fragment_server, container, false);

        serverStartBtn = view.findViewById(R.id.fragment_server_button); // by default disabled, text: start server
        serverStatusTextView = view.findViewById(R.id.fragment_server_status_text); // by default invisible, text: server offline
        serverIpTextView = view.findViewById(R.id.fragment_server_ip_text); // by default invisible, no text
        serverConnectedClientsTextView = view.findViewById(R.id.fragment_server_connected_clients_status_text); // by default invisible, no text

        serverStartBtn.setOnClickListener(this);

        updateViewsOnWifiStateChanged(WifiStateReceiver.isNetworkAvailable(getContext()));

        // register local broadcast receiver
        wifiStateReceiver = new LocalFragmentWifiStateReceiver(serverFragmentWeakReference);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(wifiStateReceiver, new IntentFilter(Const.INTENT_ACTION_NETWORK_STATE_CHANGED));

        return view;
    }

    @Override
    public void onDestroyView()
    {
        // unregister local broadcast receiver
        if (getContext() != null)
            LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(wifiStateReceiver);
        super.onDestroyView();
    }

    public void updateViewsOnServerStatusChanged()
    {
        if (Server.getInstance().isThreadServiceRunning())
            updateViewsWhenServerIsRunning();
        else
            updateViewsWhenCanStartSever();
    }

    public void updateViewsOnWifiStateChanged(boolean wifiNetworkAvailable)
    {
        // NOTE: Server or Client can only be started when there was an available wifi network.
        // So here the Server or Client will already be running, if started.
        if (wifiNetworkAvailable)
        {
            if (Client.getInstance().isThreadServiceRunning())
            {
                updateViewsWhenClientIsRunning();
                return;
            }
            if (Server.getInstance().isThreadServiceRunning())
            {
                updateViewsWhenServerIsRunning();
                return;
            }
            // neither client nor server thread are running
            updateViewsWhenCanStartSever();
        } else
        {
            // network unavailable
            updateViewsWhenNetworkIsUnavailable();
        }
    }

    private void updateViewsWhenClientIsRunning()
    {
        serverStartBtn.setEnabled(false);
        serverStartBtn.setBackgroundResource(R.drawable.button_round);
        serverStartBtn.setText(R.string.server_start);
        serverStatusTextView.setText(R.string.server_client_running);
        serverStatusTextView.setVisibility(View.VISIBLE);
        serverIpTextView.setVisibility(View.INVISIBLE);
        serverConnectedClientsTextView.setVisibility(View.INVISIBLE);
    }

    private void updateViewsWhenServerIsRunning()
    {
        serverStartBtn.setEnabled(true);
        serverStartBtn.setBackgroundResource(R.drawable.button_round_running);
        serverStartBtn.setText(R.string.server_stop);
        serverStatusTextView.setText(R.string.server_running);
        serverStatusTextView.setVisibility(View.VISIBLE);
        String ip = WifiStateReceiver.getLocalIpAddress(getContext());
        if (ip == null)
        {
            Server.getInstance().stopThreadService();
            if (getContext() != null)
                Toast.makeText(getContext(), R.string.local_wifi_address_not_found, Toast.LENGTH_LONG).show();
        } else
        {
            serverIpTextView.setText(getResources().getString(R.string.ip_address).concat(ip));
        }
        serverIpTextView.setVisibility(View.VISIBLE);
        serverConnectedClientsTextView.setText(getResources().getString(R.string.connected_clients).concat(Server.getInstance().getConnectedClientsCount() + ""));
        serverConnectedClientsTextView.setVisibility(View.VISIBLE);
    }

    private void updateViewsWhenCanStartSever()
    {
        serverStartBtn.setEnabled(true);
        serverStartBtn.setBackgroundResource(R.drawable.button_round);
        serverStartBtn.setText(R.string.server_start);
        serverStatusTextView.setText(R.string.server_offline);
        serverStatusTextView.setVisibility(View.VISIBLE);
        serverIpTextView.setVisibility(View.INVISIBLE);
        serverConnectedClientsTextView.setVisibility(View.INVISIBLE);
    }

    private void updateViewsWhenNetworkIsUnavailable()
    {
        serverStartBtn.setEnabled(false);
        serverStartBtn.setBackgroundResource(R.drawable.button_round);
        serverStartBtn.setText(R.string.server_start);
        serverStatusTextView.setText(R.string.wifi_not_available);
        serverStatusTextView.setVisibility(View.VISIBLE);
        serverIpTextView.setVisibility(View.INVISIBLE);
        serverConnectedClientsTextView.setVisibility(View.INVISIBLE);
    }

    @Override
    public void onClick(View v)
    {
        if (R.id.fragment_server_button == v.getId())
        {   // clicked the server create btn
            // disable to prevent spamming
            serverStartBtn.setEnabled(false);
            if (Server.getInstance().isThreadServiceRunning())
            {   // server is running -> STOP SERVER
                serverStatusTextView.setText(R.string.server_stopping);
                Server.getInstance().stopThreadService();
            } else
            {   // server isn't running -> START SERVER
                Server.getInstance().createThreadService();
            }
        }
    }
}

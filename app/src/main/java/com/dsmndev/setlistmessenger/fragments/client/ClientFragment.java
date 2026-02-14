package com.dsmndev.setlistmessenger.fragments.client;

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
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.receivers.LocalFragmentWifiStateReceiver;
import com.dsmndev.setlistmessenger.receivers.WifiStateReceiver;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;

import java.lang.ref.WeakReference;

public class ClientFragment extends Fragment implements View.OnClickListener
{
    private Button serverJoinBtn;
    private TextView clientTextView;
    private EditText eText1, eText2, eText3, eText4;
    private BroadcastReceiver wifiStateReceiver;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        WeakReference<ClientFragment> clientFragmentWeakReference = new WeakReference<>(this);
        Client.getInstance().setFragmentWeakReference(clientFragmentWeakReference);

        View view = inflater.inflate(R.layout.fragment_client, container, false);

        serverJoinBtn = view.findViewById(R.id.fragment_client_button); // by default disabled, text: join server
        clientTextView = view.findViewById(R.id.fragment_client_status_text); // by default visible, text: enter server ip...

        eText1 = view.findViewById(R.id.fragment_client_ip_input1);
        eText2 = view.findViewById(R.id.fragment_client_ip_input2);
        eText3 = view.findViewById(R.id.fragment_client_ip_input3);
        eText4 = view.findViewById(R.id.fragment_client_ip_input4);

        WifiStateReceiver.loadLastServerIp(getActivity());
        String[] ipArr = WifiStateReceiver.getLastServerIp().split("\\.");
        eText1.setText(ipArr[0]);
        eText2.setText(ipArr[1]);
        eText3.setText(ipArr[2]);
        eText4.setText(ipArr[3]);

        serverJoinBtn.setOnClickListener(this);

        updateViewsOnWifiStateChanged(WifiStateReceiver.isNetworkAvailable(getContext()));

        // register local broadcast receiver
        wifiStateReceiver = new LocalFragmentWifiStateReceiver(clientFragmentWeakReference);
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

    public void updateViewsOnClientStatusChanged()
    {
        if (Client.getInstance().isThreadServiceRunning())
            updateViewsWhenClientIsRunning();
        else
            updateViewsWhenCanJoinServer();
    }

    public void updateViewsWhenCantConnectToServer()
    {
        if (getContext() != null)
            Toast.makeText(getContext(), R.string.server_not_found, Toast.LENGTH_LONG).show();
        serverJoinBtn.setEnabled(true);
        clientTextView.setText(R.string.client_enter_ip);
    }

    public void updateViewsOnWifiStateChanged(boolean wifiNetworkAvailable)
    {
        if (wifiNetworkAvailable)
        {
            if (Server.getInstance().isThreadServiceRunning())
            {
                updateViewsWhenServerIsRunning();
                return;
            }
            if (Client.getInstance().isThreadServiceRunning())
            {
                updateViewsWhenClientIsRunning();
                return;
            }
            // neither server nor client thread are running
            updateViewsWhenCanJoinServer();
        } else
        {
            // network unavailable
            updateViewsWhenNetworkIsUnavailable();
        }
    }

    private void updateViewsWhenServerIsRunning()
    {
        serverJoinBtn.setEnabled(false);
        serverJoinBtn.setBackgroundResource(R.drawable.button_round);
        serverJoinBtn.setText(R.string.server_join);
        clientTextView.setText(R.string.client_server_running);
    }

    private void updateViewsWhenClientIsRunning()
    {
        serverJoinBtn.setEnabled(true);
        serverJoinBtn.setBackgroundResource(R.drawable.button_round_running);
        serverJoinBtn.setText(R.string.server_disconnect);
        clientTextView.setText(R.string.client_running);
    }

    private void updateViewsWhenCanJoinServer()
    {
        serverJoinBtn.setEnabled(true);
        serverJoinBtn.setBackgroundResource(R.drawable.button_round);
        serverJoinBtn.setText(R.string.server_join);
        clientTextView.setText(R.string.client_enter_ip);
    }

    private void updateViewsWhenNetworkIsUnavailable()
    {
        serverJoinBtn.setEnabled(false);
        serverJoinBtn.setBackgroundResource(R.drawable.button_round);
        serverJoinBtn.setText(R.string.server_join);
        clientTextView.setText(R.string.wifi_not_available);
    }

    /**
     * Returns a string ip representation of the 4 number picker inputs, with a dot as a separator.
     *
     * @return
     */
    private String getServerIpFromNumberPickers()
    {
        if (isEditTextViewTextEmpty(eText1.getText().toString())
                || isEditTextViewTextEmpty(eText2.getText().toString())
                || isEditTextViewTextEmpty(eText3.getText().toString())
                || isEditTextViewTextEmpty(eText4.getText().toString())) return "";

        if (doesEditTextViewTextExceedBoundaries(eText1.getText().toString())
                || doesEditTextViewTextExceedBoundaries(eText2.getText().toString())
                || doesEditTextViewTextExceedBoundaries(eText3.getText().toString())
                || doesEditTextViewTextExceedBoundaries(eText4.getText().toString())) return "";

        return eText1.getText().toString()
                .concat(".").concat(eText2.getText().toString())
                .concat(".").concat(eText3.getText().toString())
                .concat(".").concat(eText4.getText().toString());
    }

    /**
     * Check if any edit text entry is empty ="".
     *
     * @param text
     * @return
     */
    private boolean isEditTextViewTextEmpty(String text)
    {
        return "".equals(text);
    }

    /**
     * Check if any edit text entry is not within the boundaries: 0 - 255.
     *
     * @param text
     * @return
     */
    private boolean doesEditTextViewTextExceedBoundaries(String text)
    {
        int num = Integer.parseInt(text);
        return num < 0 || num > 255;
    }

    @Override
    public void onClick(View v)
    {
        if (R.id.fragment_client_button == v.getId())
        {   // clicked the server join btn
            // disable to prevent spamming
            serverJoinBtn.setEnabled(false);
            if (Client.getInstance().isThreadServiceRunning())
            {   // client is running -> DISCONNECT CLIENT
                clientTextView.setText(R.string.client_stopping);
                Client.getInstance().stopThreadService();
                updateViewsOnClientStatusChanged();
            } else
            {
                // get the entered ip address
                String ip = getServerIpFromNumberPickers();
                if (ip.equals(""))
                {
                    serverJoinBtn.setEnabled(true);
                    return;
                }
                // client isn't running -> CONNECT TO SERVER
                clientTextView.setText(R.string.server_looking_for);
                WifiStateReceiver.setLastServerIp(ip);
                Client.getInstance().createThreadService();
            }
        }
    }
}

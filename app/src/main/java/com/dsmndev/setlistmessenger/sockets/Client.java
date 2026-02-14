package com.dsmndev.setlistmessenger.sockets;

import android.content.Intent;

import com.dsmndev.setlistmessenger.fragments.client.ClientFragment;
import com.dsmndev.setlistmessenger.main.MainActivity;
import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.receivers.WifiStateReceiver;
import com.dsmndev.setlistmessenger.services.MyNotificationService;
import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.MyEnums;

import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.ref.WeakReference;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public final class Client implements IThreadServiceManager, IUpdateClientFragment
{
    private static Client instance;

    public static Client getInstance()
    {
        if (instance == null) instance = new Client();
        return instance;
    }

    private WeakReference<MainActivity> mainActivityWeakReference;
    private WeakReference<ClientFragment> clientFragmentWeakReference;
    private WeakReference<MyNotificationService> myNotificationServiceWeakReference;
    private ClientFragmentThread clientThread;

    private Client()
    {
    }

    @Override
    public void setMainActivityWeakReference(WeakReference<MainActivity> mainActivityWeakReference)
    {
        this.mainActivityWeakReference = mainActivityWeakReference;
    }

    @Override
    public void setFragmentWeakReference(WeakReference<?> fragmentWeakReference)
    {
        if (fragmentWeakReference.get() instanceof ClientFragment)
            this.clientFragmentWeakReference = (WeakReference<ClientFragment>) fragmentWeakReference;
    }

    @Override
    public void setMyNotificationServiceWeakReference(WeakReference<MyNotificationService> myNotificationServiceWeakReference)
    {
        this.myNotificationServiceWeakReference = myNotificationServiceWeakReference;
    }

    /**
     * 1. Needs a ref to {@link MainActivity} to start / stop the foreground service.
     * 2. When client already running -> stop it and instantiate a new one.
     * 3. Start {@link MyNotificationService}, when started it sets its own ref in here by calling {@link Client#setMyNotificationServiceWeakReference(WeakReference)}
     * and then starts the thread by calling {@link Client#startThreadService()}.
     */
    @Override
    public void createThreadService()
    {
        if (mainActivityWeakReference == null) return;

        if (clientThread != null) clientThread.interruptThread();
        clientThread = new ClientFragmentThread();

        mainActivityWeakReference.get().startSongNotificationService(Const.INTENT_ACTION_START_CLIENT_SERVICE);
    }

    /**
     * Called from {@link MyNotificationService#onStartCommand(Intent, int, int)}.
     * 1. Exit when there is no instantiated client thread.
     * 2. Exit when there is no weak ref to {@link MyNotificationService},
     * then also update the {@link ClientFragment} views.
     * 4. Exit when the server ip is mussing, will be null in {@link com.dsmndev.setlistmessenger.receivers.WifiStateReceiver#lastServerIp}.
     * 3. Finally start the client thread if everything else is ok.
     *
     * @return True - when the thread got started, False - otherwise.
     */
    @Override
    public boolean startThreadService()
    {
        if (clientThread == null || myNotificationServiceWeakReference == null)
        {
            onClientStatusChanged();
            clientThread = null;
            return false;
        }

        if (WifiStateReceiver.getLastServerIp() == null)
        {
            onServerNotFound();
            clientThread = null;
            return false;
        }

        clientThread.startThread();
        return true;
    }

    @Override
    public void stopThreadService()
    {
        if (clientThread == null) return;

        clientThread.interruptThread();
        clientThread.closeSocket();
        clientThread = null;

        // stop the running service
        if (mainActivityWeakReference != null && mainActivityWeakReference.get() != null)
        {
            mainActivityWeakReference.get().stopSongNotificationService(Const.INTENT_ACTION_STOP_CLIENT_SERVICE);
        } else if (myNotificationServiceWeakReference != null && myNotificationServiceWeakReference.get() != null)
        {
            myNotificationServiceWeakReference.get().stopMe();
        }
    }

    @Override
    public void onServerNotFound()
    {
        if (clientFragmentWeakReference == null
                || clientFragmentWeakReference.get() == null
                || clientFragmentWeakReference.get().isDetached()
                || clientFragmentWeakReference.get().getActivity() == null)
        {
            return;
        }

        clientFragmentWeakReference.get().getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                clientFragmentWeakReference.get().updateViewsWhenCantConnectToServer();
            }
        });
    }

    @Override
    public void onClientStatusChanged()
    {
        if (clientFragmentWeakReference == null
                || clientFragmentWeakReference.get() == null
                || clientFragmentWeakReference.get().isDetached()
                || clientFragmentWeakReference.get().getActivity() == null)
        {
            return;
        }

        clientFragmentWeakReference.get().getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                clientFragmentWeakReference.get().updateViewsOnClientStatusChanged();
            }
        });
    }

    @Override
    public boolean isThreadServiceRunning()
    {
        if (clientThread == null) return false;
        return clientThread.isThreadRunning();
    }

    @Override
    public void showOwnSongMessageNotification()
    {
        if (myNotificationServiceWeakReference == null
                || myNotificationServiceWeakReference.get() == null)
        {
            return;
        }
        myNotificationServiceWeakReference.get().showOwnSongMessageNotification();
    }

    public void onSendMessage(MyMessage msg)
    {
        if (clientThread == null) return;
        clientThread.onSendMessage(msg.getMessageAsString());

        if (MyEnums.MessageType.SONG_MESSAGE == msg.getMsgType())
            showOwnSongMessageNotification();
    }

    /**
     * Creates a notification for for this client.
     *
     * @param msg
     */
    private void onReceiveMessage(MyMessage msg)
    {
        if (myNotificationServiceWeakReference == null
                || myNotificationServiceWeakReference.get() == null)
        {
            return;
        }
        myNotificationServiceWeakReference.get().showNotification(msg);
    }

    private void saveServerIp()
    {
        if (clientFragmentWeakReference == null
                || clientFragmentWeakReference.get() == null
                || clientFragmentWeakReference.get().isDetached()
                || clientFragmentWeakReference.get().getActivity() == null)
        {
            return;
        }
        WifiStateReceiver.saveLastServerIp(clientFragmentWeakReference.get().getActivity());
    }

    public class ClientFragmentThread extends SuperClientSocketThread
    {
        @Override
        protected void onReceiveMessage(MyMessage msg)
        {
            Client.getInstance().onReceiveMessage(msg);
        }

        @Override
        protected boolean connectingToAuxiliaryPortFailed()
        {
            for (int port : Const.SERVER_AUXILIARY_PORTS)
            {
                try // DONE
                {
                    clientSocket.connect(new InetSocketAddress(WifiStateReceiver.getLastServerIp(), port), Const.CLIENT_SOCKET_ESTABLISH_CONNECTION_TIMEOUT);
                    return false;
                } catch (IOException e)
                {
                    //e.printStackTrace();
                }
            }
            return true;
        }

        @Override
        public void run()
        {
            clientSocket = new Socket();

            // try connecting to a port
            try // DONE
            {
                clientSocket.connect(new InetSocketAddress(WifiStateReceiver.getLastServerIp(), Const.SERVER_DEFAULT_PORT), Const.CLIENT_SOCKET_ESTABLISH_CONNECTION_TIMEOUT);
            } catch (IOException e)
            {
                //e.printStackTrace();
                // try connecting to a backup port
                if (connectingToAuxiliaryPortFailed())
                {
                    // cannot connect to any of the backup ports
                    stopThreadService();
                    onServerNotFound();
                    return;
                }
            }

            // try setting the socket connection live check timeout
            try // DONE
            {
                clientSocket.setSoTimeout(Const.CLIENT_SOCKET_CHECK_CONNECTION_TIMEOUT);
            } catch (SocketException e)
            {
                //e.printStackTrace();
                stopThreadService();
                onServerNotFound();
                return;
            }

            // try getting the input stream
            try // DONE
            {
                in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            } catch (IOException e)
            {
                // cannot get the input stream
                //e.printStackTrace();
                stopThreadService();
                onServerNotFound();
                return;
            }

            // try getting the output stream
            try // DONE
            {
                out = new PrintWriter(clientSocket.getOutputStream(), true);
            } catch (IOException e)
            {
                // cannot get the output stream
                //e.printStackTrace();
                stopThreadService();
                onServerNotFound();
                return;
            }

            onClientStatusChanged(); // connected to server successfully
            saveServerIp(); // save the last used server ip
            tTracker.resetCount(); // sets the timeout counter to 0

            while (!isInterrupted())
            {
                // blocks until it receives a msg from server
                String line;
                try // DONE
                {
                    line = in.readLine();
                } catch (SocketTimeoutException e)
                {
                    //e.printStackTrace();
                    // if server timeout occurs sent a ping msg to the server to see if it is alive
                    tTracker.increaseTimeoutCount();
                    if (tTracker.didExceedAllowedTimeouts())
                    {
                        stopThreadService();
                        onClientStatusChanged();
                        return;
                    }
                    onSendMessage(Const.SOCKET_PING_MSG);
                    continue;
                } catch (IOException e)
                {
                    //e.printStackTrace();
                    // error accessing the socket -> stop thread
                    stopThreadService();
                    onClientStatusChanged();
                    return;
                }
                if (line == null)
                {
                    // when server disconnected -> stop thread
                    stopThreadService();
                    onClientStatusChanged();
                    return;
                }
                // received line just fine
                tTracker.resetCount(); // set the timeout count 0 when receiving any kind of msg from server
                try // DONE
                {
                    MyMessage msg = new MyMessage(line);
                    onReceiveMessage(msg);
                } catch (JSONException e)
                {
                    //e.printStackTrace();
                    // something else other than an actual message object was sent
                    if (line.equals(Const.SOCKET_PING_MSG)) // received 'PING' from server, send 'PONG' back
                        onSendMessage(Const.SOCKET_PONG_MSG);
                }
            }
        }
    }
}

package com.dsmndev.setlistmessenger.sockets;

import android.content.Intent;

import com.dsmndev.setlistmessenger.fragments.server.ServerFragment;
import com.dsmndev.setlistmessenger.main.MainActivity;
import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.services.MyNotificationService;
import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.MyEnums;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public final class Server implements IThreadServiceManager, IUpdateServerFragment
{
    private static Server instance;

    public static Server getInstance()
    {
        if (instance == null) instance = new Server();
        return instance;
    }

    private WeakReference<MainActivity> mainActivityWeakReference;
    private WeakReference<ServerFragment> serverFragmentWeakReference;
    private WeakReference<MyNotificationService> myNotificationServiceWeakReference;
    private ServerThread serverThread;

    private Server()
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
        if (fragmentWeakReference.get() instanceof ServerFragment)
            this.serverFragmentWeakReference = (WeakReference<ServerFragment>) fragmentWeakReference;
    }

    @Override
    public void setMyNotificationServiceWeakReference(WeakReference<MyNotificationService> myNotificationServiceWeakReference)
    {
        this.myNotificationServiceWeakReference = myNotificationServiceWeakReference;
    }

    /**
     * 1. Needs a ref to {@link MainActivity} to start / stop the foreground service.
     * 2. When server already running -> stop it and instantiate a new one.
     * 3. Start {@link MyNotificationService}, when started it sets its own ref in here by calling {@link Server#setMyNotificationServiceWeakReference(WeakReference)}
     * and then starts the thread by calling {@link Server#startThreadService()}.
     */
    @Override
    public void createThreadService()
    {
        if (mainActivityWeakReference == null) return;

        if (serverThread != null) serverThread.interruptThread();
        serverThread = new ServerThread();

        mainActivityWeakReference.get().startSongNotificationService(Const.INTENT_ACTION_START_SERVER_SERVICE);
    }

    /**
     * Called from {@link MyNotificationService#onStartCommand(Intent, int, int)}.
     * 1. Exit when there is no instantiated server thread.
     * 2. Exit if there is no weak ref to {@link MyNotificationService},
     * then also update the {@link ServerFragment} views.
     * 3. Finally start the server thread if everything else is ok.
     *
     * @return True - when the thread got started, False - otherwise.
     */
    @Override
    public boolean startThreadService()
    {
        if (serverThread == null || myNotificationServiceWeakReference == null)
        {
            onServerStatusChanged();
            serverThread = null;
            return false;
        }

        serverThread.startThread();
        return true;
    }

    @Override
    public void stopThreadService()
    {
        if (serverThread == null) return;

        serverThread.interruptThread();
        serverThread.disconnectClients();
        serverThread.closeSocket();
        serverThread = null;

        // stop the running service
        if (mainActivityWeakReference != null && mainActivityWeakReference.get() != null)
        {
            mainActivityWeakReference.get().stopSongNotificationService(Const.INTENT_ACTION_STOP_SERVER_SERVICE);
        } else if (myNotificationServiceWeakReference != null && myNotificationServiceWeakReference.get() != null)
        {
            myNotificationServiceWeakReference.get().stopMe();
        }

        onServerStatusChanged();
    }

    @Override
    public void onServerStatusChanged()
    {
        if (serverFragmentWeakReference == null
                || serverFragmentWeakReference.get() == null
                || serverFragmentWeakReference.get().isDetached()
                || serverFragmentWeakReference.get().getActivity() == null)
        {
            return;
        }

        serverFragmentWeakReference.get().getActivity().runOnUiThread(new Runnable()
        {
            @Override
            public void run()
            {
                serverFragmentWeakReference.get().updateViewsOnServerStatusChanged();
            }
        });
    }

    @Override
    public boolean isThreadServiceRunning()
    {
        if (serverThread == null) return false;
        return serverThread.isThreadRunning();
    }

    @Override
    public void showOwnSongMessageNotification()
    {
        if (myNotificationServiceWeakReference != null
                && myNotificationServiceWeakReference.get() != null)
        {
            myNotificationServiceWeakReference.get().showOwnSongMessageNotification();
        }
    }

    /**
     * Creates a notification on the server side with the client's message.
     *
     * @param msg
     */
    private void onReceivedClientMessage(MyMessage msg)
    {
        if (myNotificationServiceWeakReference != null
                && myNotificationServiceWeakReference.get() != null)
        {
            myNotificationServiceWeakReference.get().showNotification(msg);
        }
    }

    public void onBroadcastMessageToClients(MyMessage msg)
    {
        if (serverThread == null) return;
        serverThread.onBroadcastMessageToClients(msg);

        if (MyEnums.MessageType.SONG_MESSAGE == msg.getMsgType())
            showOwnSongMessageNotification();
    }

    /**
     * @return How many client are currently connected to this server instance.
     */
    public int getConnectedClientsCount()
    {
        if (serverThread == null || serverThread.getConnectedClients() == null) return 0;
        return serverThread.getConnectedClients().size();
    }

    public class ServerThread extends SuperServerSocketThread
    {
        ServerThread()
        {
            super();
        }

        @Override
        public void onServerStatusChanged()
        {
            Server.getInstance().onServerStatusChanged();
        }

        @Override
        protected void onReceivedClientMessage(MyMessage msg, SuperClientSocketThread client)
        {
            // for showing the notification on the server side
            Server.getInstance().onReceivedClientMessage(msg);

            // sends the message to all clients except for the one that just send the msg
            for (SuperClientSocketThread _client : connectedClients)
                if (_client != client && _client.isThreadRunning())
                    _client.onSendMessage(msg.getMessageAsString());
        }

        @Override
        public void run()
        {
            // try initiating the server socket
            try // DONE
            {
                serverSocket = new ServerSocket();
            } catch (IOException e)
            {
                //e.printStackTrace();
                Server.getInstance().stopThreadService();
                return;
            }

            // try binding to a port
            try // DONE
            {
                serverSocket.bind(new InetSocketAddress(Const.SERVER_DEFAULT_PORT));
            } catch (IOException e)
            {
                //e.printStackTrace();
                // try connecting to a backup port
                if (connectingToAuxiliaryPortFailed())
                {
                    // cannot create a socket for any of the backup ports
                    Server.getInstance().stopThreadService();
                    return;
                }
            }

            // server thread running -> update fragment views
            onServerStatusChanged();

            while (!isInterrupted())
            {
                Socket client;
                // try accepting a client
                try // DONE
                {
                    client = serverSocket.accept();
                } catch (IOException e)
                {
                    // error accessing the socket -> stop thread
                    //e.printStackTrace();
                    Server.getInstance().stopThreadService();
                    return;
                }

                try // DONE
                {
                    // new client has connected
                    SuperClientSocketThread clientThread = new ServerClient(this, client);
                    addClient(clientThread);
                    clientThread.startThread();
                } catch (SocketException e)
                {
                    //e.printStackTrace();
                }
            }
        }
    }
}

package com.dsmndev.setlistmessenger.sockets;

import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.utils.Const;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.HashSet;
import java.util.Set;

public abstract class SuperServerSocketThread extends SuperSocketThread implements IUpdateServerFragment
{
    ServerSocket serverSocket;
    Set<SuperClientSocketThread> connectedClients;

    Set<SuperClientSocketThread> getConnectedClients()
    {
        return connectedClients;
    }

    SuperServerSocketThread()
    {
        connectedClients = new HashSet<>();
    }

    @Override
    protected void closeSocket()
    {
        if (serverSocket != null)
        {
            try // DONE
            {
                serverSocket.close();
            } catch (IOException e)
            {
                //e.printStackTrace();
            }
        }
    }

    @Override
    protected boolean connectingToAuxiliaryPortFailed()
    {
        for (int port : Const.SERVER_AUXILIARY_PORTS)
        {
            try // DONE
            {
                serverSocket.bind(new InetSocketAddress(port));
                return false;
            } catch (IOException e)
            {
                //e.printStackTrace();
            }
        }
        return true;
    }

    /**
     * Adds a connected client to the connected clients' list.
     * Also calls the {@link IUpdateServerFragment#onServerStatusChanged()} method.
     *
     * @param client
     */
    void addClient(SuperClientSocketThread client)
    {
        connectedClients.add(client);
        onServerStatusChanged();
    }

    /**
     * Removes a client from the connected clients' list.
     * Also calls the {@link IUpdateServerFragment#onServerStatusChanged()} method if the removed client exists in the list.
     *
     * @param client
     */
    void removeClient(SuperClientSocketThread client)
    {
        if (connectedClients.remove(client))
            onServerStatusChanged();
    }

    /**
     * Called when the server receives a msg from a client. Broadcasts that msg to all other clients and to the server itself.
     *
     * @param msg
     * @param client
     */
    protected abstract void onReceivedClientMessage(MyMessage msg, SuperClientSocketThread client);

    /**
     * Broadcasts a msg to all clients. Called when the server issues a msg.
     *
     * @param msg
     */
    void onBroadcastMessageToClients(MyMessage msg)
    {
        for (SuperClientSocketThread client : connectedClients)
            if (client.isThreadRunning())
                client.onSendMessage(msg.getMessageAsString());
    }

    /**
     * Interrupts all server-client threads and clears the clients' list.
     */
    void disconnectClients()
    {
        if (connectedClients == null || connectedClients.isEmpty()) return;
        for (SuperClientSocketThread client : connectedClients)
            client.interruptThread();
        connectedClients.clear();
    }
}

package com.dsmndev.setlistmessenger.sockets;

import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.utils.Const;

import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;

public class ServerClient extends SuperClientSocketThread
{
    private SuperServerSocketThread server;

    /**
     * @param server
     * @param client
     * @throws SocketException DONE if the server-client socket fails to set socket timeout
     */
    ServerClient(SuperServerSocketThread server, Socket client) throws SocketException
    {
        this.server = server;
        super.clientSocket = client;
        super.clientSocket.setSoTimeout(Const.CLIENT_SOCKET_CHECK_CONNECTION_TIMEOUT);
    }

    /**
     * Interrupts this thread and removes this client form the server's list.
     */
    @Override
    public void interruptThread()
    {
        removeMeFromServerList();
        super.interruptThread();
        super.closeSocket();
    }

    /**
     * Removes this server-client thread from the server's list.
     */
    private void removeMeFromServerList()
    {
        if (server != null) server.removeClient(this);
    }

    /**
     * Send a received client msg to the server class for processing.
     *
     * @param msg
     */
    @Override
    protected void onReceiveMessage(MyMessage msg)
    {
        if (server != null) server.onReceivedClientMessage(msg, this);
    }

    /**
     * Not relevant here.
     *
     * @return
     */
    @Override
    protected boolean connectingToAuxiliaryPortFailed()
    {
        return true;
    }

    @Override
    public void run()
    {
        // tries creating getting this socket's input stream
        try // DONE
        {
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        } catch (IOException e)
        {
            //e.printStackTrace();
            // if can't get input stream, stop thread and remove it from server's list
            interruptThread();
            return;
        }

        // tries creating getting this socket's output stream
        try // DONE
        {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
        } catch (IOException e)
        {
            //e.printStackTrace();
            // if can't get output stream, stop thread and remove it from server's list
            interruptThread();
            return;
        }

        tTracker.resetCount(); // sets the timeout counter to 0

        while (!isInterrupted()) // client connected fine
        {
            // blocks until it receives a msg from client
            String line;
            try // DONE
            {
                line = in.readLine();
            } catch (SocketTimeoutException e)
            {
                //e.printStackTrace();
                // if client timeout occurs sent a ping msg to the client to see if it is alive
                tTracker.increaseTimeoutCount();
                if (tTracker.didExceedAllowedTimeouts())
                {
                    interruptThread();
                    return;
                }
                onSendMessage(Const.SOCKET_PING_MSG);
                continue;
            } catch (IOException e)
            {
                //e.printStackTrace();
                // error accessing the socket -> stop thread
                interruptThread();
                return;
            }
            if (line == null)
            {
                // when client disconnected -> stop thread
                interruptThread();
                return;
            }
            // received line just fine
            tTracker.resetCount(); // set the timeout count 0 when receiving any kind of msg from the client
            try // DONE
            {
                MyMessage msg = new MyMessage(line);
                onReceiveMessage(msg);
            } catch (JSONException e)
            {
                //e.printStackTrace();
                // something else other than an actual message object was sent
                if (line.equals(Const.SOCKET_PING_MSG)) // received 'PING' from client, send 'PONG' back
                    onSendMessage(Const.SOCKET_PONG_MSG);
            }
        }
    }
}

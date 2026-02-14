package com.dsmndev.setlistmessenger.sockets;

import com.dsmndev.setlistmessenger.model.MyMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public abstract class SuperClientSocketThread extends SuperSocketThread
{
    private final Object outLock = new Object(); // used to lock this socket's output stream when accessed from multiple threads

    Socket clientSocket;
    BufferedReader in;
    PrintWriter out;
    final TimeoutTracker tTracker = new TimeoutTracker();

    @Override
    protected void closeSocket()
    {
        if (clientSocket != null)
        {
            try // DONE
            {
                clientSocket.close();
            } catch (IOException e)
            {
                //e.printStackTrace();
            }
        }
    }

    /**
     * Called when the server receives a msg from this client or when this client receives a msg from the server.
     *
     * @param msg
     */
    protected abstract void onReceiveMessage(MyMessage msg);

    /**
     * Called when the server sends a msg to this client or when this client receives a msg from the server.
     *
     * @param msg
     */
    void onSendMessage(final String msg)
    {
        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                synchronized (outLock)
                {
                    if (out != null) out.println(msg);
                }
            }
        }).start();
    }
}

package com.dsmndev.setlistmessenger.sockets;

import java.io.IOException;

public abstract class SuperSocketThread extends Thread
{
    /**
     * Returns true if current thread is alive and not interrupted.
     *
     * @return True - when socket thread is alive and not interrupted.
     */
    boolean isThreadRunning()
    {
        return isAlive() && !isInterrupted();
    }

    /**
     * Starts the current thread if it is not currently running or already interrupted.
     */
    void startThread()
    {
        if (!isThreadRunning()) start();
    }

    /**
     * Interrupts the current thread if it is already running and not already interrupted.
     */
    protected void interruptThread()
    {
        if (isThreadRunning()) interrupt();
    }

    /**
     * Closes the socket of this thread. The socket could either be a {@link java.net.ServerSocket} or {@link java.net.Socket}.
     *
     * @throws IOException DONE
     */
    protected abstract void closeSocket() throws IOException;

    /**
     * Tries binding the socket of this thread to a backup port. Usually called when the default port is taken.
     *
     * @return True - when the socket wasn't able to connect to any auxiliary port, False - when it did connect.
     */
    protected abstract boolean connectingToAuxiliaryPortFailed();
}

package com.dsmndev.setlistmessenger.sockets;

public interface IUpdateClientFragment
{
    /**
     * Updates the button and text view in the client activity with a server not found status.
     */
    void onServerNotFound();

    /**
     * Updates the button and text view in the client when connected or disconnected to a server.
     */
    void onClientStatusChanged();
}

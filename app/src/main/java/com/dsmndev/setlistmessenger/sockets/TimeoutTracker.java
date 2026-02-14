package com.dsmndev.setlistmessenger.sockets;

import com.dsmndev.setlistmessenger.utils.Const;

/**
 * Class that tracks how ofter a client connection (server- and client-side) has thrown a SocketTimeoutException.
 */
class TimeoutTracker
{
    private int timeoutCount;

    TimeoutTracker()
    {
        resetCount();
    }

    void resetCount()
    {
        timeoutCount = 0;
    }

    void increaseTimeoutCount()
    {
        timeoutCount++;
    }

    /**
     * @return True - when the timeout count has exceeded the {@link Const#CLIENT_SOCKET_MAX_TIMEOUT_LIMIT} limit, False - otherwise.
     */
    boolean didExceedAllowedTimeouts()
    {
        return timeoutCount > Const.CLIENT_SOCKET_MAX_TIMEOUT_LIMIT;
    }
}

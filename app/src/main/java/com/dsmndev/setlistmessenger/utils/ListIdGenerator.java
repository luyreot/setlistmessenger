package com.dsmndev.setlistmessenger.utils;

public final class ListIdGenerator
{
    private long mId;

    public ListIdGenerator()
    {
        mId = 0;
    }

    public long next()
    {
        final long id = mId;
        mId++;
        return id;
    }

    public void resetmId()
    {
        setmId(0);
    }

    public void setmId(long mId)
    {
        this.mId = mId;
    }
}

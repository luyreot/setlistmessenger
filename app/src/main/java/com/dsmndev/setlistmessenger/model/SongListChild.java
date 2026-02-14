package com.dsmndev.setlistmessenger.model;

public class SongListChild
{
    private final long childId;
    private final Song song;

    public SongListChild(long childId, Song song)
    {
        this.childId = childId;
        this.song = song;
    }

    public long getChildId()
    {
        return childId;
    }

    public Song getSong()
    {
        return song;
    }

    public String getChildText()
    {
        return song.getSongStringBySortType();
    }
}

package com.dsmndev.setlistmessenger.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Contains a list of non duplicate songs and a name for the set list.
 */
public class Setlist implements Comparable<Setlist>
{
    private String setlistName;
    private Set<Song> setlistSongs;

    public Setlist(String setlistName)
    {
        this.setlistName = setlistName;
        this.setlistSongs = new HashSet<>();
    }

    public void addSong(Song newSong)
    {
        this.setlistSongs.add(newSong);
    }

    public void addSongs(Set<Song> newSongs)
    {
        this.setlistSongs.addAll(newSongs);
    }

    public void removeSong(Song toBeRemoved)
    {
        this.setlistSongs.remove(toBeRemoved);
    }

    // GETTER

    public String getSetlistName()
    {
        return setlistName;
    }

    // SETTER

    public void setSetlistName(String setlistName)
    {
        this.setlistName = setlistName;
    }

    // OTHER

    @Override
    public int compareTo(Setlist other)
    {
        return this.setlistName.toLowerCase().compareTo(other.getSetlistName().toLowerCase());
    }

    @Override
    public boolean equals(Object other)
    {
        if (!(other instanceof Setlist)) return false;
        if (other == this) return true;
        return this.setlistName.toLowerCase().equals(((Setlist) other).getSetlistName().toLowerCase());
    }

    @Override
    public int hashCode()
    {
        return 17 * 31 + this.setlistName.toLowerCase().hashCode();
    }
}

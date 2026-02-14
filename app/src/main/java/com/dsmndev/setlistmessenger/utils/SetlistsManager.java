package com.dsmndev.setlistmessenger.utils;

import com.dsmndev.setlistmessenger.model.Setlist;

import java.util.HashSet;
import java.util.Set;

public final class SetlistsManager
{
    private static SetlistsManager instance;

    public static SetlistsManager getInstance()
    {
        if (instance == null) instance = new SetlistsManager();
        return instance;
    }

    private Set<Setlist> setlists;

    private SetlistsManager()
    {
        this.setlists = new HashSet<>();
    }

    public Set<Setlist> getSetlists()
    {
        return setlists;
    }

    public boolean addSetlist(Setlist toBeAdded)
    {
        return this.setlists.add(toBeAdded);
    }

    public void removeSetlist(Setlist toBeRemoved)
    {
        this.setlists.remove(toBeRemoved);
    }
}

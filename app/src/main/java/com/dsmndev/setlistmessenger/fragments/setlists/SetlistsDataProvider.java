package com.dsmndev.setlistmessenger.fragments.setlists;

import com.dsmndev.setlistmessenger.model.Setlist;
import com.dsmndev.setlistmessenger.utils.SetlistsManager;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class SetlistsDataProvider
{
    private List<Setlist> setlistData;

    public SetlistsDataProvider()
    {
        if (SetlistsManager.getInstance().getSetlists().isEmpty())
        {
            this.setlistData = new LinkedList<>();
            return;
        }

        this.setlistData = new LinkedList<>(SetlistsManager.getInstance().getSetlists());
        Collections.sort(this.setlistData);
    }

    public int getItemCount()
    {
        return this.setlistData.size();
    }

    public Setlist getItem(int position)
    {
        return this.setlistData.get(position);
    }

    /**
     * Adds new setlist to the list and returns the position at which it was added.
     * Returns -1 if something went wrong.
     *
     * @param newSetlist
     * @return
     */
    public int addItem(Setlist newSetlist)
    {
        if (setlistData.isEmpty())
        {
            setlistData.add(newSetlist);
            return 0;
        }

        int compareResult;
        for (int i = 0; i < setlistData.size(); i++)
        {
            compareResult = newSetlist.compareTo(setlistData.get(i));
            if (compareResult < 0)
            {
                // add at index i
                setlistData.add(i, newSetlist);
                return i;
            } else if (compareResult > 0 && i == setlistData.size() - 1)
            {
                // add at the end
                setlistData.add(newSetlist);
                return setlistData.size() - 1;
            }
        }

        return -1;
    }

    public boolean removeItem(int position)
    {
        return false;
    }
}

package com.dsmndev.setlistmessenger.model;

import com.dsmndev.setlistmessenger.fragments.songlist.SongListAdapter;
import com.dsmndev.setlistmessenger.utils.ListIdGenerator;

import java.util.LinkedList;
import java.util.List;

public class SongListGroup
{
    private ListIdGenerator mChildIdGenerator;
    private final long groupId;
    private final String groupText; // will be the 'first letter' aka the header
    private List<SongListChild> groupChildren;

    public SongListGroup(long groupId, String groupText)
    {
        this.mChildIdGenerator = new ListIdGenerator();
        this.groupId = groupId;
        this.groupText = groupText.toUpperCase();
        this.groupChildren = new LinkedList<>();
    }

    public void addNewChildSorted(Song song)
    {
        SongListChild child = new SongListChild(mChildIdGenerator.next(), song);
        groupChildren.add(child);
    }

    /**
     * NOTE: Result will never be equal to 0,
     * see why {@link SongListAdapter#handleOnAddSong(Song)}}.
     *
     * @param song
     * @return The list position (as int) where the song was added. Default is 0.
     */
    public int addNewChildUnsorted(Song song)
    {
        int childPosition = 0, compareResult;

        for (int i = 0; i < groupChildren.size(); i++)
        {
            compareResult = song.compareTo(groupChildren.get(i).getSong());
            if (compareResult < 0)
            {
                // create new child at index i
                SongListChild child = new SongListChild(mChildIdGenerator.next(), song);
                groupChildren.add(i, child);
                childPosition = i;
                break;
            } else if (compareResult > 0 && i == groupChildren.size() - 1)
            {
                // create new child at the end of the list
                SongListChild child = new SongListChild(mChildIdGenerator.next(), song);
                groupChildren.add(child);
                childPosition = groupChildren.size() - 1;
                break;
            }
        }

        return childPosition;
    }

    public long getGroupId()
    {
        return groupId;
    }

    public String getGroupText()
    {
        return groupText;
    }

    public List<SongListChild> getGroupChildren()
    {
        return groupChildren;
    }
}

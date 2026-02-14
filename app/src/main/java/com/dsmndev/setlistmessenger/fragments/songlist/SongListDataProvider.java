package com.dsmndev.setlistmessenger.fragments.songlist;

import com.dsmndev.setlistmessenger.model.Song;
import com.dsmndev.setlistmessenger.model.SongListChild;
import com.dsmndev.setlistmessenger.model.SongListGroup;
import com.dsmndev.setlistmessenger.utils.ListIdGenerator;
import com.dsmndev.setlistmessenger.utils.SongsManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class SongListDataProvider
{
    private ListIdGenerator mGroupIdGenerator;
    private List<SongListGroup> songListData;

    public SongListDataProvider()
    {
        mGroupIdGenerator = new ListIdGenerator();
        songListData = new LinkedList<>();
        populateSongListData();
    }

    private void populateSongListData()
    {
        if (SongsManager.getInstance().getSongs().size() == 0) return;
        // convert the set into a list
        List<Song> allSongs = new ArrayList<>(SongsManager.getInstance().getSongs());
        // sort the list according to the current sort type
        Collections.sort(allSongs);
        // split the songs into groups according to their first letter and add each song to its respective group
        String groupText, lastAddedGroupText = "";
        for (Song song : allSongs)
        {
            // get the first letter
            groupText = song.getFirstLetterBySortType().toLowerCase();
            if (groupText.equals(lastAddedGroupText))
            {
                // group already exists, just add the song to it
                for (SongListGroup slg : songListData)
                {
                    if (!groupText.equals(slg.getGroupText().toLowerCase())) continue;
                    slg.addNewChildSorted(song);
                }
            } else
            {
                // create and add a new group
                SongListGroup newGroup = new SongListGroup(mGroupIdGenerator.next(), groupText);
                // add the song to the newly created group
                newGroup.addNewChildSorted(song);
                // add the group to the global list
                songListData.add(newGroup);
                // set the last added group text
                lastAddedGroupText = groupText;
            }
        }
    }

    public void repopulateSongListData()
    {
        songListData.clear();
        mGroupIdGenerator.resetmId();
        populateSongListData();
    }

    public int getGroupCount()
    {
        return songListData.size();
    }

    public int getChildCount(int groupPosition)
    {
        return songListData.get(groupPosition).getGroupChildren().size();
    }

    public SongListGroup getGroupItem(int groupPosition)
    {
        if (groupPosition < 0 || groupPosition >= getGroupCount())
            throw new IndexOutOfBoundsException("groupPosition = " + groupPosition);

        return songListData.get(groupPosition);
    }

    public SongListChild getChildItem(int groupPosition, int childPosition)
    {
        if (groupPosition < 0 || groupPosition >= getGroupCount())
            throw new IndexOutOfBoundsException("groupPosition = " + groupPosition);

        final List<SongListChild> children = songListData.get(groupPosition).getGroupChildren();

        if (childPosition < 0 || childPosition >= children.size())
            throw new IndexOutOfBoundsException("childPosition = " + childPosition);

        return children.get(childPosition);
    }

    /**
     * @param newSong
     * @return Integer array of length 3 { groupPosition, childPosition, 0 (group already exists) | 1 (new group added) }
     */
    public int[] addChildItem(Song newSong)
    {
        int[] positions = new int[3];
        // get song's group
        String groupText = newSong.getFirstLetterBySortType().toLowerCase();
        // if song is the first one of the list -> add it normally
        if (songListData.isEmpty())
        {
            SongListGroup newGroup = new SongListGroup(mGroupIdGenerator.next(), groupText);
            newGroup.addNewChildSorted(newSong);
            songListData.add(newGroup);
            positions[2] = 1;
            return positions;
        }
        // if other songs already exist in the group -> find out the correct position to insert the new one
        int compareResult;
        for (int i = 0; i < songListData.size(); i++)
        {
            compareResult = groupText.compareTo(songListData.get(i).getGroupText().toLowerCase());
            if (compareResult == 0)
            {
                // group already exists, add child here
                positions[0] = i;
                positions[1] = songListData.get(i).addNewChildUnsorted(newSong);
                //positions[2] = 0;
                break;
            } else if (compareResult < 0)
            {
                // create new group at index i
                SongListGroup newGroup = new SongListGroup(mGroupIdGenerator.next(), groupText);
                newGroup.addNewChildSorted(newSong);
                songListData.add(i, newGroup);
                positions[0] = i;
                //positions[1] = 0;
                positions[2] = 1;
                break;
            } else if (i == songListData.size() - 1)
            {
                // create new group at the end of the list
                SongListGroup newGroup = new SongListGroup(mGroupIdGenerator.next(), groupText);
                newGroup.addNewChildSorted(newSong);
                songListData.add(newGroup);
                positions[0] = songListData.size() - 1;
                //positions[1] = 0;
                positions[2] = 1;
                break;
            }
        }

        return positions;
    }

    /**
     * @param groupPosition
     * @return True - if the removal was successful, False - otherwise
     */
    public boolean removeGroupItem(int groupPosition)
    {
        if (groupPosition >= songListData.size()) return false;
        songListData.remove(groupPosition);
        return true;
    }

    /**
     * @param groupPosition
     * @param childPosition
     * @return True - if the removal was successful, False - otherwise
     */
    public boolean removeChildItem(int groupPosition, int childPosition)
    {
        if (groupPosition >= songListData.size()) return false;
        if (childPosition >= songListData.get(groupPosition).getGroupChildren().size())
            return false;
        // remove the child
        songListData.get(groupPosition).getGroupChildren().remove(childPosition);
        return true;
    }
}

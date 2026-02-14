package com.dsmndev.setlistmessenger.utils;

import com.dsmndev.setlistmessenger.model.Song;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

public final class SongsManager
{
    private static SongsManager instance;

    public static SongsManager getInstance()
    {
        if (instance == null) instance = new SongsManager();
        return instance;
    }

    private Set<Song> songs;
    private Set<Song> songsReceivedViaNotification;

    private SongsManager()
    {
        songs = new HashSet<>();
        songsReceivedViaNotification = new HashSet<>();
    }

    public Set<Song> getSongs()
    {
        return songs;
    }

    public void setSongsReceivedViaNotification(Set<Song> songsReceivedViaNotification)
    {
        this.songsReceivedViaNotification = songsReceivedViaNotification;
    }

    public void clearSongsReceivedViaNotification()
    {
        songsReceivedViaNotification.clear();
    }

    /**
     * Adds a song to the Set. NOTE: duplicates cannot exist.
     *
     * @param toBeAdded
     * @return True - if the song was added, False - otherwise.
     */
    public boolean addSong(Song toBeAdded)
    {
        return this.songs.add(toBeAdded);
    }

    public void removeSong(Song toBeRemoved)
    {
        this.songs.remove(toBeRemoved);
    }

    public void copySongsReceivedViaNotification()
    {
        songs.addAll(songsReceivedViaNotification);
        clearSongsReceivedViaNotification();
    }

    /**
     * Parses a JSONArray representation of the song list loaded from storage to a song objects which are added to the list and after that the letter headers as well.
     *
     * @param arr
     */
    void parseSongsFromStorage(JSONArray arr)
    {
        if (!songs.isEmpty() || arr.length() == 0) return;

        for (int i = 0; i < arr.length(); i++)
        {
            try // DONE
            {
                this.songs.add(new Song((JSONObject) arr.get(i)));
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }
    }

    /**
     * Returns a JSONArray representation of the song list.
     *
     * @return
     */
    public JSONArray getSongsAsJSON()
    {
        JSONArray data = new JSONArray();
        for (Song song : songs)
        {
            try // DONE
            {
                data.put(song.getSongAsJSON());
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }
        return data;
    }
}

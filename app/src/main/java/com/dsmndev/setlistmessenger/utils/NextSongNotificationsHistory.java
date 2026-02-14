package com.dsmndev.setlistmessenger.utils;

import com.dsmndev.setlistmessenger.model.Song;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class NextSongNotificationsHistory
{
    private static NextSongNotificationsHistory instance;

    public static NextSongNotificationsHistory getInstance()
    {
        if (instance == null) instance = new NextSongNotificationsHistory();
        return instance;
    }

    private Song next1;
    private Song next2;

    private NextSongNotificationsHistory()
    {
        resetNextSongNotificationsHistory();
    }

    public Song getNext1()
    {
        return next1;
    }

    public void setNext1(Song next1)
    {
        this.next1 = next1;
    }

    public Song getNext2()
    {
        return next2;
    }

    public void setNext2(Song next2)
    {
        this.next2 = next2;
    }

    public boolean areBothNextSongsNull()
    {
        return next1 == null && next2 == null;
    }

    public JSONArray getNextSongsAsJSON()
    {
        JSONArray data = new JSONArray();

        if (next1 != null)
        {
            try // DONE
            {
                JSONObject n1 = new JSONObject();
                n1.put(Const.JSON_MSG_SONG_NEXT1_TAG, next1.getSongAsJSON());
                data.put(n1);
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }

        if (next2 != null)
        {
            try // DONE
            {
                JSONObject n2 = new JSONObject();
                n2.put(Const.JSON_MSG_SONG_NEXT2_TAG, next2.getSongAsJSON());
                data.put(n2);
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }

        return data;
    }

    public void resetNextSongNotificationsHistory()
    {
        next1 = null;
        next2 = null;
    }
}

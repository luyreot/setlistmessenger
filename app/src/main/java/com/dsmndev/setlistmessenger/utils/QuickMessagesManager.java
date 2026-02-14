package com.dsmndev.setlistmessenger.utils;

import com.dsmndev.setlistmessenger.model.QuickMessage;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

public final class QuickMessagesManager
{
    private static QuickMessagesManager instance;

    public static QuickMessagesManager getInstance()
    {
        if (instance == null) instance = new QuickMessagesManager();
        return instance;
    }

    private Set<QuickMessage> msgSet;

    private QuickMessagesManager()
    {
        msgSet = new HashSet<>();
    }

    public Set<QuickMessage> getMsgSet()
    {
        return msgSet;
    }

    public boolean addMsg(QuickMessage msg)
    {
        return this.msgSet.add(msg);
    }

    public void removeMsg(QuickMessage toBeRemovedMsg)
    {
        this.msgSet.remove(toBeRemovedMsg);
    }

    void parseMsgSetFromStorage(JSONArray arr)
    {
        if (!msgSet.isEmpty() || arr.length() == 0) return;

        for (int i = 0; i < arr.length(); i++)
        {
            try // DONE
            {
                this.msgSet.add(new QuickMessage((JSONObject) arr.get(i)));
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }
    }

    public JSONArray getMsgSetAsJSON()
    {
        JSONArray data = new JSONArray();
        for (QuickMessage msg : msgSet)
        {
            try // DONE
            {
                data.put(msg.getQuickMessageAsJSON());
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }
        return data;
    }
}
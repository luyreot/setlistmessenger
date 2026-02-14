package com.dsmndev.setlistmessenger.model;

import android.support.annotation.NonNull;

import com.dsmndev.setlistmessenger.utils.Const;

import org.json.JSONException;
import org.json.JSONObject;

public class QuickMessage implements Comparable<QuickMessage>
{
    private String message;

    public QuickMessage(String message)
    {
        this.message = message;
    }

    /**
     * When parsing data loaded from storage.
     *
     * @param obj
     * @throws JSONException DONE if a quick message object cannot be created from a JSON object
     */
    public QuickMessage(JSONObject obj) throws JSONException
    {
        this.message = obj.get(Const.JSON_QUICK_MESSAGE_TAG).toString();
    }

    public String getMessage()
    {
        return message;
    }

    /**
     * @return
     * @throws JSONException DONE when a json obj cannot be created from this quick message
     */
    public JSONObject getQuickMessageAsJSON() throws JSONException
    {
        JSONObject obj = new JSONObject();
        obj.put(Const.JSON_QUICK_MESSAGE_TAG, message);
        return obj;
    }

    @Override
    public boolean equals(Object other)
    {
        if (!(other instanceof QuickMessage)) return false;
        if (other == this) return true;
        return getMessage().toLowerCase().equals(((QuickMessage) other).getMessage().toLowerCase());
    }

    @Override
    public int hashCode()
    {
        return 17 * 31 + message.toLowerCase().hashCode();
    }

    @Override
    public int compareTo(@NonNull QuickMessage other)
    {
        return message.toLowerCase().compareTo(other.getMessage().toLowerCase());
    }
}

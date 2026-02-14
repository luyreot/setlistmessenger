package com.dsmndev.setlistmessenger.model;

import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.MyEnums;
import com.dsmndev.setlistmessenger.utils.NextSongNotificationsHistory;
import com.dsmndev.setlistmessenger.utils.QuickMessageNotificationsHistory;
import com.dsmndev.setlistmessenger.utils.SongsManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

public class MyMessage
{
    private final JSONObject msgObj;
    private final MyEnums.MessageType msgType;

    /**
     * Used when creating a song, songlist or setlist messages.
     *
     * @param msgType
     * @throws JSONException DONE when the msg json obj could not be created
     */
    public MyMessage(MyEnums.MessageType msgType) throws JSONException
    {
        if (msgType != MyEnums.MessageType.SONG_MESSAGE
                && msgType != MyEnums.MessageType.SONG_LIST_MESSAGE
                && msgType != MyEnums.MessageType.SET_LIST_MESSAGE)
            throw new JSONException("Message type is not supported: ".concat(msgType.toString()));

        this.msgObj = new JSONObject();
        this.msgType = msgType;
        JSONArray contents = null;

        if (this.msgType == MyEnums.MessageType.SONG_MESSAGE)
            contents = NextSongNotificationsHistory.getInstance().getNextSongsAsJSON();

        if (this.msgType == MyEnums.MessageType.SONG_LIST_MESSAGE)
            contents = SongsManager.getInstance().getSongsAsJSON();

        // TODO add constructor logic for setlists
        //if (this.msgType == MyEnums.MessageType.SET_LIST_MESSAGE)

        // put the msg type and contents in
        this.msgObj.put(Const.JSON_MSG_TYPE_TAG, MyEnums.MessageType.getIntValOf(this.msgType));
        this.msgObj.put(Const.JSON_MSG_CONTENTS_TAG, contents);
    }

    /**
     * Used when creating a quick message message.
     *
     * @param msg
     * @throws JSONException DONE if a JSON message object cannot be created
     */
    public MyMessage(QuickMessage msg) throws JSONException
    {
        this.msgObj = new JSONObject();
        this.msgType = MyEnums.MessageType.QUICK_MESSAGE;
        this.msgObj.put(Const.JSON_MSG_TYPE_TAG, MyEnums.MessageType.getIntValOf(this.msgType));
        this.msgObj.put(Const.JSON_MSG_CONTENTS_TAG, msg.getMessage());
    }

    /**
     * Used when the device receives a message.
     *
     * @param msg string version of a sent JSON object
     * @throws JSONException DONE if a message object cannot be created from the string,
     *                       if the message type is {@link com.dsmndev.setlistmessenger.utils.MyEnums.MessageType#NONE}.
     */
    public MyMessage(String msg) throws JSONException
    {
        JSONObject obj = new JSONObject(msg);
        int intMsgType = Integer.parseInt(obj.get(Const.JSON_MSG_TYPE_TAG).toString());
        msgType = MyEnums.MessageType.getEnumValOf(intMsgType);

        if (msgType != MyEnums.MessageType.SONG_MESSAGE
                && msgType != MyEnums.MessageType.QUICK_MESSAGE
                && msgType != MyEnums.MessageType.SONG_LIST_MESSAGE
                && msgType != MyEnums.MessageType.SET_LIST_MESSAGE)
            throw new JSONException("Message type is not supported: ".concat(msgType.toString()));

        this.msgObj = obj;
    }

    // Song

    /**
     * See {@link NextSongNotificationsHistory}.
     *
     * @return True - If either next1 or next2, or both, songs were updated, False - if neither was updated.
     */
    public boolean didSetNextSongsFromMessage()
    {
        if (msgType != MyEnums.MessageType.SONG_MESSAGE) return false;

        JSONArray contents;
        try // DONE
        {
            contents = (JSONArray) msgObj.get(Const.JSON_MSG_CONTENTS_TAG);
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return false;
        }

        if (contents.length() == 0 || contents.length() > 2) return false;

        for (int i = 0; i < contents.length(); i++)
        {
            JSONObject nextSongObj;
            try // DONE
            {
                nextSongObj = (JSONObject) contents.get(i);
            } catch (JSONException e)
            {
                //e.printStackTrace();
                continue;
            }

            try // DONE
            {
                if (nextSongObj.get(Const.JSON_MSG_SONG_NEXT1_TAG) != null)
                {
                    NextSongNotificationsHistory.getInstance().setNext1(new Song((JSONObject) nextSongObj.get(Const.JSON_MSG_SONG_NEXT1_TAG)));
                    continue;
                }
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }

            try // DONE
            {
                if (nextSongObj.get(Const.JSON_MSG_SONG_NEXT2_TAG) != null)
                {
                    NextSongNotificationsHistory.getInstance().setNext2(new Song((JSONObject) nextSongObj.get(Const.JSON_MSG_SONG_NEXT2_TAG)));
                    continue;
                }
            } catch (JSONException e)
            {
                //e.printStackTrace();
            }
        }

        return !NextSongNotificationsHistory.getInstance().areBothNextSongsNull();
    }

    // Quick Message

    /**
     * @return True - if successfully updated {@link com.dsmndev.setlistmessenger.utils.QuickMessageNotificationsHistory}, False - otherwise
     */
    public boolean didSetQuickMessageFromMessage()
    {
        if (msgType != MyEnums.MessageType.QUICK_MESSAGE) return false;

        try // DONE
        {
            String newMessage = this.msgObj.get(Const.JSON_MSG_CONTENTS_TAG).toString();

            // JSONException is thrown if newMessage == null
            if (newMessage.trim().length() == 0) return false;

            QuickMessageNotificationsHistory.getInstance().onNewMessageReceived(newMessage);
            return true;
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return false;
        }
    }

    // Songlist

    /**
     * See {@link SongsManager#setSongsReceivedViaNotification(Set)}.
     *
     * @return
     */
    public boolean didSetSongListFromMessage()
    {
        if (msgType != MyEnums.MessageType.SONG_LIST_MESSAGE) return false;

        JSONArray contents;
        try // DONE
        {
            contents = (JSONArray) this.msgObj.get(Const.JSON_MSG_CONTENTS_TAG);
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return false;
        }

        Set<Song> songList = new HashSet<>();
        for (int i = 0; i < contents.length(); i++)
        {
            try // DONE
            {
                Song song = new Song((JSONObject) contents.get(i));
                songList.add(song);
            } catch (JSONException e)
            {
                //e.printStackTrace();
                continue;
            }
        }
        if (songList.isEmpty()) return false;
        SongsManager.getInstance().setSongsReceivedViaNotification(songList);
        return true;
    }

    // Setlist

    public String getMessageAsString()
    {
        return msgObj.toString();
    }

    public MyEnums.MessageType getMsgType()
    {
        return msgType;
    }
}

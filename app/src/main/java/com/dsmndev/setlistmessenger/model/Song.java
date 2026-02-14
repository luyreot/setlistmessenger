package com.dsmndev.setlistmessenger.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.support.annotation.NonNull;

import com.dsmndev.setlistmessenger.fragments.songlist.SongListAdapter;
import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.MyEnums.SortType;
import com.dsmndev.setlistmessenger.utils.SharedSettingsManager;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Handles a song object's author, song name.
 */
public class Song implements Comparable<Song>, Parcelable
{
    private String authorName;
    private String songTitle;
    private boolean sent;

    /**
     * When creating an actual song list item.
     *
     * @param authorName
     * @param songTitle
     */
    public Song(String authorName, String songTitle)
    {
        this.authorName = authorName;
        this.songTitle = songTitle;
        this.sent = false;
    }

    /**
     * When editing a song list item.
     *
     * @param authorName
     * @param songTitle
     * @param sent
     */
    public Song(String authorName, String songTitle, boolean sent)
    {
        this.authorName = authorName;
        this.songTitle = songTitle;
        this.sent = sent;
    }

    /**
     * When creating an actual song list item from a JSON object,
     * either loaded from storage or passed over the network as a message notification.
     *
     * @param obj
     * @throws JSONException DONE if a song object cannot be created from a JSON object
     */
    public Song(JSONObject obj) throws JSONException
    {
        this.authorName = obj.get(Const.JSON_SONG_AUTHOR_TAG).toString();
        this.songTitle = obj.get(Const.JSON_SONG_TITLE_TAG).toString();
        this.sent = false;
    }

    public Song(Parcel source)
    {
        this.authorName = source.readString();
        this.songTitle = source.readString();
        this.sent = false;
    }

    /**
     * Returns a JSON object representation of this song object.
     *
     * @return
     * @throws JSONException DONE when a json obj cannot be created from this song
     */
    public JSONObject getSongAsJSON() throws JSONException
    {
        JSONObject obj = new JSONObject();
        obj.put(Const.JSON_SONG_AUTHOR_TAG, authorName);
        obj.put(Const.JSON_SONG_TITLE_TAG, songTitle);
        return obj;
    }

    public String getSongStringBySortType()
    {
        return SharedSettingsManager.getInstance().getSongListSortType() == SortType.AUTHOR_NAME
                ? authorName.concat(" – ").concat(songTitle)
                : songTitle.concat(" – ").concat(authorName);
    }

    public String getSongStringForNotification()
    {
        return SharedSettingsManager.getInstance().getNotificationSongAuthorDisplayOrder() == SortType.AUTHOR_NAME
                ? authorName.concat(" – ").concat(songTitle)
                : songTitle.concat(" – ").concat(authorName);
    }

    // GETTER

    public String getFirstLetterBySortType()
    {
        return getSongStringBySortType().substring(0, 1);
    }

    public String getAuthorName()
    {
        return authorName;
    }

    public String getSongTitle()
    {
        return songTitle;
    }

    /**
     * - Used to indicate if the background color should be change,
     * see {@link SongListAdapter#onBindChildViewHolder(SongListAdapter.MyChildViewHolder, int, int, int)}.
     * - Used to check if a song was set when resetting all background colors,
     * see {@link SongListAdapter#handleOnResetSentSongs()}.
     *
     * @return
     */
    public boolean isSent()
    {
        return sent;
    }

    // SETTER

    /**
     * - Used when sending a message over the network, see {@link SongListAdapter#sendMessage(int, int, boolean)}.
     * - Used when resetting background colors, see {@link SongListAdapter#handleOnResetSentSongs()}.
     *
     * @param sent
     */
    public void setSent(boolean sent)
    {
        this.sent = sent;
    }

    // OTHER

    @Override
    public int compareTo(@NonNull Song other)
    {
        return getSongStringBySortType().toLowerCase().compareTo(other.getSongStringBySortType().toLowerCase());
    }

    @Override
    public boolean equals(Object other)
    {
        if (!(other instanceof Song)) return false;
        if (other == this) return true;
        return getSongStringBySortType().toLowerCase().equals(((Song) other).getSongStringBySortType().toLowerCase());
    }

    @Override
    public int hashCode()
    {
        return 17 * 31 + authorName.toLowerCase().hashCode() + songTitle.toLowerCase().hashCode();
    }

    // Parcelable

    @Override
    public int describeContents()
    {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags)
    {
        dest.writeString(authorName);
        dest.writeString(songTitle);
    }

    // This is used to regenerate your object. All Parcelables must have a CREATOR that implements these two methods
    public static final Parcelable.Creator<Song> CREATOR = new Parcelable.Creator<Song>()
    {
        @Override
        public Song createFromParcel(Parcel source)
        {
            return new Song(source);
        }

        @Override
        public Song[] newArray(int size)
        {
            return new Song[size];
        }
    };
}

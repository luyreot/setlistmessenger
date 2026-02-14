package com.dsmndev.setlistmessenger.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.support.v4.app.FragmentActivity;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.main.MainActivity;

public final class SharedSettingsManager
{
    private static SharedSettingsManager instance;

    public static SharedSettingsManager getInstance()
    {
        if (instance == null) instance = new SharedSettingsManager();
        return instance;
    }

    // THE SETTINGS
    private MyEnums.SortType songListSortType, notificationSongAuthorDisplayOrder;
    private boolean autosaveSongs, changeSentSongsBackground, autoCollapseSentSongsGroup, tapToEditSong;

    // Settings' default values
    private SharedSettingsManager()
    {
        notificationSongAuthorDisplayOrder = MyEnums.SortType.AUTHOR_NAME;
        songListSortType = MyEnums.SortType.AUTHOR_NAME;
        autosaveSongs = false;
        changeSentSongsBackground = true;
        autoCollapseSentSongsGroup = true;
        tapToEditSong = false;
    }

    // GETTER

    public MyEnums.SortType getNotificationSongAuthorDisplayOrder()
    {
        return notificationSongAuthorDisplayOrder;
    }

    public MyEnums.SortType getSongListSortType()
    {
        return songListSortType;
    }

    public boolean isAutosaveSongsEnabled()
    {
        return autosaveSongs;
    }

    public boolean isChangeSentSongsBackgroundEnabled()
    {
        return changeSentSongsBackground;
    }

    public boolean isAutoCollapseSentSongsGroupEnabled()
    {
        return autoCollapseSentSongsGroup;
    }

    public boolean isTapToEditSongEnabled()
    {
        return tapToEditSong;
    }

    // SETTER

    public void setNotificationSongAuthorDisplayOrder(MyEnums.SortType notificationSongAuthorDisplayOrder)
    {
        this.notificationSongAuthorDisplayOrder = notificationSongAuthorDisplayOrder;
    }

    public void setSongListSortType(MyEnums.SortType songListSortType)
    {
        this.songListSortType = songListSortType;
    }

    public void setAutosaveSongs(boolean enabled)
    {
        this.autosaveSongs = enabled;
    }

    public void setChangeSentSongsBackground(boolean enabled)
    {
        this.changeSentSongsBackground = enabled;
    }

    public void setAutoCollapseSentSongsGroup(boolean enabled)
    {
        this.autoCollapseSentSongsGroup = enabled;
    }

    public void setTapToEditSong(boolean enabled)
    {
        this.tapToEditSong = enabled;
    }

    // LOAD

    public void loadSettings(MainActivity activity)
    {
        if (activity == null) return;

        SharedPreferences sharedPreferences = activity.getPreferences(Context.MODE_PRIVATE);
        // NOTIFICATION SONG AUTHOR DISPLAY ORDER
        notificationSongAuthorDisplayOrder = MyEnums.SortType.getEnumValOf(sharedPreferences.getInt(activity.getString(R.string.settings_key_notification_song_author_display_order), MyEnums.SortType.getIntValOf(notificationSongAuthorDisplayOrder)));
        // SONG LIST SORT TYPE
        songListSortType = MyEnums.SortType.getEnumValOf(sharedPreferences.getInt(activity.getString(R.string.settings_key_song_list_sort_type), MyEnums.SortType.getIntValOf(songListSortType)));
        // Auto-save
        autosaveSongs = sharedPreferences.getBoolean(activity.getString(R.string.settings_key_song_list_autosave_songs), autosaveSongs);
        // Change background
        changeSentSongsBackground = sharedPreferences.getBoolean(activity.getString(R.string.settings_key_change_sent_songs_background), changeSentSongsBackground);
        // Auto-collapse
        autoCollapseSentSongsGroup = sharedPreferences.getBoolean(activity.getString(R.string.settings_key_auto_collapse_sent_songs_group), autoCollapseSentSongsGroup);
        // Tap to edit
        tapToEditSong = sharedPreferences.getBoolean(activity.getString(R.string.settings_key_tap_to_edit_song), tapToEditSong);
    }

    // SAVE

    public void saveSetting(FragmentActivity activity, MyEnums.SettingType settingType)
    {
        if (activity == null) return;

        SharedPreferences sharedPreferences = activity.getPreferences(Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        switch (settingType)
        {
            case NOTIFICATION_SONG_DISPLAY_ORDER:
                editor.putInt(activity.getString(R.string.settings_key_notification_song_author_display_order), MyEnums.SortType.getIntValOf(notificationSongAuthorDisplayOrder));
                break;
            case SONG_LIST_SORT_TYPE:
                editor.putInt(activity.getString(R.string.settings_key_song_list_sort_type), MyEnums.SortType.getIntValOf(songListSortType));
                break;
            case AUTOSAVE:
                editor.putBoolean(activity.getString(R.string.settings_key_song_list_autosave_songs), autosaveSongs);
                break;
            case CHANGE_BACKGROUND:
                editor.putBoolean(activity.getString(R.string.settings_key_change_sent_songs_background), changeSentSongsBackground);
                break;
            case AUTO_COLLAPSE:
                editor.putBoolean(activity.getString(R.string.settings_key_auto_collapse_sent_songs_group), autoCollapseSentSongsGroup);
                break;
            case TAP_TO_EDIT:
                editor.putBoolean(activity.getString(R.string.settings_key_tap_to_edit_song), tapToEditSong);
                break;
            default:
                break;
        }

        editor.apply();
    }
}

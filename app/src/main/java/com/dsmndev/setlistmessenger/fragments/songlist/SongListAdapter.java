package com.dsmndev.setlistmessenger.fragments.songlist;

import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.model.Song;
import com.dsmndev.setlistmessenger.model.SongListChild;
import com.dsmndev.setlistmessenger.model.SongListGroup;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.IO;
import com.dsmndev.setlistmessenger.utils.MyEnums;
import com.dsmndev.setlistmessenger.utils.NextSongNotificationsHistory;
import com.dsmndev.setlistmessenger.utils.SharedSettingsManager;
import com.dsmndev.setlistmessenger.utils.SongsManager;
import com.h6ah4i.android.widget.advrecyclerview.expandable.ExpandableItemConstants;
import com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemAdapter;
import com.h6ah4i.android.widget.advrecyclerview.utils.AbstractExpandableItemViewHolder;
import com.h6ah4i.android.widget.advrecyclerview.utils.RecyclerViewAdapterUtils;

import org.json.JSONException;

import java.lang.ref.WeakReference;

public class SongListAdapter extends AbstractExpandableItemAdapter<SongListAdapter.MyGroupViewHolder, SongListAdapter.MyChildViewHolder>
{
    private interface Expandable extends ExpandableItemConstants
    {
    }

    private View.OnClickListener mItemOnClickListener = new View.OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            onClickItemView(v);
        }
    };
    private RecyclerViewExpandableItemManager mRecyclerViewExpandableItemManager;
    private SongListDataProvider songListDataProvider;
    private WeakReference<SongListFragment> songListFragmentWeakReference;
    private boolean deleteSongButtonEnabled;

    public SongListAdapter(RecyclerViewExpandableItemManager mRecyclerViewExpandableItemManager, SongListDataProvider songListDataProvider, WeakReference<SongListFragment> songListFragmentWeakReference)
    {
        this.mRecyclerViewExpandableItemManager = mRecyclerViewExpandableItemManager;
        this.songListDataProvider = songListDataProvider;
        this.songListFragmentWeakReference = songListFragmentWeakReference;
        this.deleteSongButtonEnabled = false;
        // ExpandableItemAdapter requires stable ID, and also
        // have to implement the getGroupItemId()/getChildItemId() methods appropriately.
        setHasStableIds(true);
    }

    public static abstract class MyBaseViewHolder extends AbstractExpandableItemViewHolder
    {
        public FrameLayout mContainer;
        public TextView mTextView;

        public MyBaseViewHolder(View v, View.OnClickListener clickListener)
        {
            super(v);
            mContainer = v.findViewById(R.id.fragment_song_list_item_container);
            mTextView = v.findViewById(android.R.id.text1);
            mContainer.setOnClickListener(clickListener);
        }
    }

    public static class MyGroupViewHolder extends MyBaseViewHolder
    {
        public MyGroupViewHolder(View v, View.OnClickListener clickListener)
        {
            super(v, clickListener);
        }
    }

    public static class MyChildViewHolder extends MyBaseViewHolder
    {
        public ImageButton buttonNextSong1;
        public ImageButton buttonNextSong2;
        public ImageButton buttonDeleteSong;

        public MyChildViewHolder(View v, View.OnClickListener clickListener)
        {
            super(v, clickListener);
            buttonNextSong1 = v.findViewById(R.id.fragment_song_list_item_button_next_song1);
            buttonNextSong1.setOnClickListener(clickListener);
            buttonNextSong2 = v.findViewById(R.id.fragment_song_list_item_button_next_song2);
            buttonNextSong2.setOnClickListener(clickListener);
            buttonDeleteSong = v.findViewById(R.id.fragment_song_list_item_button_delete_song);
            buttonDeleteSong.setOnClickListener(clickListener);
        }
    }

    @Override
    public int getGroupCount()
    {
        return songListDataProvider.getGroupCount();
    }

    @Override
    public int getChildCount(int groupPosition)
    {
        return songListDataProvider.getChildCount(groupPosition);
    }

    @Override
    public long getGroupId(int groupPosition)
    {
        return songListDataProvider.getGroupItem(groupPosition).getGroupId();
    }

    @Override
    public long getChildId(int groupPosition, int childPosition)
    {
        return songListDataProvider.getChildItem(groupPosition, childPosition).getChildId();
    }

    @Override
    public SongListAdapter.MyGroupViewHolder onCreateGroupViewHolder(ViewGroup parent, int viewType)
    {
        final LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        final View v = inflater.inflate(R.layout.fragment_song_list_group_item, parent, false);
        return new MyGroupViewHolder(v, mItemOnClickListener);
    }

    @Override
    public SongListAdapter.MyChildViewHolder onCreateChildViewHolder(ViewGroup parent, int viewType)
    {
        final LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        final View v = inflater.inflate(R.layout.fragment_song_list_child_item, parent, false);
        return new MyChildViewHolder(v, mItemOnClickListener);
    }

    @Override
    public void onBindGroupViewHolder(SongListAdapter.MyGroupViewHolder holder, int groupPosition, int viewType)
    {
        // child item
        final SongListGroup item = songListDataProvider.getGroupItem(groupPosition);

        // set text
        holder.mTextView.setText(item.getGroupText());

        // mark as clickable
        holder.itemView.setClickable(true);

        // set background resource (target view ID: fragment_song_list_item_container)
        final int expandState = holder.getExpandStateFlags();

        if ((expandState & Expandable.STATE_FLAG_IS_UPDATED) != 0)
        {
            int bgResId;

            if ((expandState & Expandable.STATE_FLAG_IS_EXPANDED) != 0)
            {
                bgResId = R.drawable.bg_group_item_expanded_state;
            } else
            {
                bgResId = R.drawable.bg_group_item_normal_state;
            }

            holder.mContainer.setBackgroundResource(bgResId);
        }
    }

    @Override
    public void onBindChildViewHolder(SongListAdapter.MyChildViewHolder holder, int groupPosition, int childPosition, int viewType)
    {
        // group item
        final SongListChild item = songListDataProvider.getChildItem(groupPosition, childPosition);

        // set text
        holder.mTextView.setText(item.getChildText());

        // update the delete song button's visibility
        holder.buttonDeleteSong.setVisibility(deleteSongButtonEnabled ? View.VISIBLE : View.INVISIBLE);

        // set background resource (target view ID: fragment_song_list_item_container)
        int bgResId;

        if (SharedSettingsManager.getInstance().isChangeSentSongsBackgroundEnabled())
        {
            if (item.getSong().isSent())
                bgResId = R.drawable.bg_child_item_sent_state;
            else
                bgResId = R.drawable.bg_child_item_normal_state;
        } else
        {
            bgResId = R.drawable.bg_child_item_normal_state;
        }
        holder.mContainer.setBackgroundResource(bgResId);
    }

    @Override
    public boolean onCheckCanExpandOrCollapseGroup(SongListAdapter.MyGroupViewHolder holder, int groupPosition, int x, int y, boolean expand)
    {
        // NOTE: Handles all click events manually
        return false;
    }

    private void onClickItemView(View v)
    {
        RecyclerView.ViewHolder vh = RecyclerViewAdapterUtils.getViewHolder(v);
        int flatPosition = vh.getAdapterPosition();

        if (flatPosition == RecyclerView.NO_POSITION) return;

        long expandablePosition = mRecyclerViewExpandableItemManager.getExpandablePosition(flatPosition);
        int groupPosition = RecyclerViewExpandableItemManager.getPackedPositionGroup(expandablePosition);
        int childPosition = RecyclerViewExpandableItemManager.getPackedPositionChild(expandablePosition);

        switch (v.getId())
        {
            // common events
            case R.id.fragment_song_list_item_container:
                if (childPosition == RecyclerView.NO_POSITION)
                {
                    handleOnClickGroupItemContainerView(groupPosition);
                } else
                {
                    handleOnClickChildItemContainerView(groupPosition, childPosition);
                }
                break;
            // child button events
            case R.id.fragment_song_list_item_button_next_song1:
                handleOnClickNextSong1(groupPosition, childPosition);
                break;
            case R.id.fragment_song_list_item_button_next_song2:
                handleOnClickNextSong2(groupPosition, childPosition);
                break;
            case R.id.fragment_song_list_item_button_delete_song:
                handleOnClickDeleteSong(groupPosition, childPosition);
                break;
            default:
                throw new IllegalStateException("Unexpected click event");
        }
    }

    public void handleOnUpdateSongListViaNotification()
    {
        // defensive coding
        if (SongsManager.getInstance().getSongs().isEmpty()) return;

        // remove current groups and their children and update the recycler view
        mRecyclerViewExpandableItemManager.notifyGroupItemRangeRemoved(0, getGroupCount());
        // create new groups and their children with the new sorting
        songListDataProvider.repopulateSongListData();
        // update the view with the new groups and their children
        mRecyclerViewExpandableItemManager.notifyGroupItemRangeInserted(0, getGroupCount(), false);
    }

    public void handleOnToggleDeleteSongButtons()
    {
        for (int groupPosition = 0; groupPosition < songListDataProvider.getGroupCount(); groupPosition++)
            mRecyclerViewExpandableItemManager.notifyChildrenOfGroupItemChanged(groupPosition);
    }

    private void handleOnClickGroupItemContainerView(int groupPosition)
    {
        if (isGroupExpanded(groupPosition))
            mRecyclerViewExpandableItemManager.collapseGroup(groupPosition);
        else
            mRecyclerViewExpandableItemManager.expandGroup(groupPosition);
    }

    public void handleOnResetSentSongs()
    {
        for (int groupPosition = 0; groupPosition < songListDataProvider.getGroupCount(); groupPosition++)
        {
            for (int childPosition = 0; childPosition < songListDataProvider.getChildCount(groupPosition); childPosition++)
            {
                if (songListDataProvider.getChildItem(groupPosition, childPosition).getSong().isSent())
                {
                    songListDataProvider.getChildItem(groupPosition, childPosition).getSong().setSent(false);
                    mRecyclerViewExpandableItemManager.notifyChildItemChanged(groupPosition, childPosition);
                }
            }
        }
    }

    private void handleOnClickChildItemContainerView(int groupPosition, int childPosition)
    {
        if (!SharedSettingsManager.getInstance().isTapToEditSongEnabled()) return;

        if (songListFragmentWeakReference != null && songListFragmentWeakReference.get() != null)
        {
            Song editSong = songListDataProvider.getChildItem(groupPosition, childPosition).getSong();
            songListFragmentWeakReference.get().showInputDialogEditSong(editSong.getAuthorName(), editSong.getSongTitle(), groupPosition, childPosition);
        }
    }

    private void handleOnClickNextSong1(int groupPosition, int childPosition)
    {
        sendMessage(groupPosition, childPosition, true);
    }

    private void handleOnClickNextSong2(int groupPosition, int childPosition)
    {
        sendMessage(groupPosition, childPosition, false);
    }

    private void handleOnClickDeleteSong(int groupPosition, int childPosition)
    {
        Song song = songListDataProvider.getChildItem(groupPosition, childPosition).getSong();

        if (songListDataProvider.getGroupItem(groupPosition).getGroupChildren().size() == 1)
        {
            // song is the only one left within its group
            if (songListDataProvider.removeGroupItem(groupPosition))
            {
                mRecyclerViewExpandableItemManager.notifyGroupItemRemoved(groupPosition);
                SongsManager.getInstance().removeSong(song);
                if (songListFragmentWeakReference != null && songListFragmentWeakReference.get() != null)
                {
                    IO.saveSongListData(songListFragmentWeakReference.get().getContext());
                }
            }
        } else
        {
            // there is more than one song within the group
            if (songListDataProvider.removeChildItem(groupPosition, childPosition))
            {
                mRecyclerViewExpandableItemManager.notifyChildItemRemoved(groupPosition, childPosition);
                SongsManager.getInstance().removeSong(song);
                if (songListFragmentWeakReference != null && songListFragmentWeakReference.get() != null)
                    IO.saveSongListData(songListFragmentWeakReference.get().getContext());
            }
        }
    }

    public void handleOnAddSong(Song newSong)
    {
        if (SongsManager.getInstance().addSong(newSong))
        {
            updateRecyclerViewWithNewSong(newSong);

            if (songListFragmentWeakReference != null && songListFragmentWeakReference.get() != null)
            {
                IO.saveSongListData(songListFragmentWeakReference.get().getContext());
            }
        }
    }

    public void handleOnEditSong(String newAuthor, String newSongTitle, int groupPosition, int childPosition)
    {
        Song oldSong = songListDataProvider.getChildItem(groupPosition, childPosition).getSong();
        Song newSong = new Song(newAuthor, newSongTitle, oldSong.isSent());
        // check if new song already exists
        if (!SongsManager.getInstance().addSong(newSong)) return;
        // song was added
        // remove edited song and update recycler view
        if (songListDataProvider.getGroupItem(groupPosition).getGroupChildren().size() == 1)
        {
            // song is the only one left within its group
            if (songListDataProvider.removeGroupItem(groupPosition))
            {
                mRecyclerViewExpandableItemManager.notifyGroupItemRemoved(groupPosition);
                SongsManager.getInstance().removeSong(oldSong);
            }
        } else
        {
            // there is more than one song within the group
            if (songListDataProvider.removeChildItem(groupPosition, childPosition))
            {
                mRecyclerViewExpandableItemManager.notifyChildItemRemoved(groupPosition, childPosition);
                SongsManager.getInstance().removeSong(oldSong);
            }
        }

        // update recycler view with the new song
        updateRecyclerViewWithNewSong(newSong);
        // save changes
        if (songListFragmentWeakReference != null && songListFragmentWeakReference.get() != null)
            IO.saveSongListData(songListFragmentWeakReference.get().getContext());
    }

    /**
     * New song is already saved, see
     * Only update the recycler view.
     *
     * @param newSong
     */
    public void handleOnAddSongViaNotification(Song newSong)
    {
        updateRecyclerViewWithNewSong(newSong);
    }

    private void updateRecyclerViewWithNewSong(Song newSong)
    {
        // { groupPosition, childPosition, 0 (group already exists) | 1 (new group added) }
        int[] positions = songListDataProvider.addChildItem(newSong);
        if (positions[2] == 0)
        {
            expandThisGroupOnly(positions[0]);
            mRecyclerViewExpandableItemManager.notifyChildItemInserted(positions[0], positions[1]);
        } else
        {
            mRecyclerViewExpandableItemManager.notifyGroupItemInserted(positions[0], true);
            expandThisGroupOnly(positions[0]);
        }
    }

    // Utilities

    public void setDeleteSongButtonEnabled(boolean deleteSongButtonEnabled)
    {
        this.deleteSongButtonEnabled = deleteSongButtonEnabled;
    }

    private boolean isGroupExpanded(int groupPosition)
    {
        return mRecyclerViewExpandableItemManager.isGroupExpanded(groupPosition);
    }

    private void expandThisGroupOnly(int groupPosition)
    {
        for (int p = 0; p < songListDataProvider.getGroupCount(); p++)
        {
            if (p != groupPosition && isGroupExpanded(p))
            {
                mRecyclerViewExpandableItemManager.collapseGroup(p);
                continue;
            }
            if (p == groupPosition && !isGroupExpanded(p))
            {
                mRecyclerViewExpandableItemManager.expandGroup(p);
                continue;
            }
        }
    }

    /**
     * If server / client is running > get song > update its sent status to true >
     * update the song notification history > update song's background color in the recycler view >
     * create a message object > send it to other > send it to same device
     *
     * @param groupPosition
     * @param childPosition
     * @param isNext1       True - when is next1 song, False - next2 song
     */
    private void sendMessage(int groupPosition, int childPosition, boolean isNext1)
    {
        if (!Server.getInstance().isThreadServiceRunning() && !Client.getInstance().isThreadServiceRunning())
            return;

        Song song = songListDataProvider.getGroupItem(groupPosition).getGroupChildren().get(childPosition).getSong();
        if (!song.isSent())
        {
            song.setSent(true);
            if (SharedSettingsManager.getInstance().isChangeSentSongsBackgroundEnabled())
                mRecyclerViewExpandableItemManager.notifyChildItemChanged(groupPosition, childPosition);
            if (SharedSettingsManager.getInstance().isAutoCollapseSentSongsGroupEnabled())
                mRecyclerViewExpandableItemManager.collapseGroup(groupPosition);
        }

        if (isNext1) NextSongNotificationsHistory.getInstance().setNext1(song);
        else NextSongNotificationsHistory.getInstance().setNext2(song);

        MyMessage msg;
        try // DONE
        {
            msg = new MyMessage(MyEnums.MessageType.SONG_MESSAGE);
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return;
        }
        Server.getInstance().onBroadcastMessageToClients(msg);
        Client.getInstance().onSendMessage(msg);
    }
}

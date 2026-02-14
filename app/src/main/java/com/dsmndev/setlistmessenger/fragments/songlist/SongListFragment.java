package com.dsmndev.setlistmessenger.fragments.songlist;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.NinePatchDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.InputFilter;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.model.MyMessage;
import com.dsmndev.setlistmessenger.model.Song;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;
import com.dsmndev.setlistmessenger.utils.MyEnums;
import com.h6ah4i.android.widget.advrecyclerview.animator.GeneralItemAnimator;
import com.h6ah4i.android.widget.advrecyclerview.animator.RefactoredDefaultItemAnimator;
import com.h6ah4i.android.widget.advrecyclerview.decoration.ItemShadowDecorator;
import com.h6ah4i.android.widget.advrecyclerview.decoration.SimpleListDividerDecorator;
import com.h6ah4i.android.widget.advrecyclerview.expandable.RecyclerViewExpandableItemManager;
import com.h6ah4i.android.widget.advrecyclerview.utils.WrapperAdapterUtils;

import org.json.JSONException;

import java.lang.ref.WeakReference;

public class SongListFragment extends Fragment
        implements RecyclerViewExpandableItemManager.OnGroupExpandListener,
        RecyclerViewExpandableItemManager.OnGroupCollapseListener
{
    private static final String SAVED_STATE_SONG_LIST_FRAGMENT = "SongListFragment";

    private final BroadcastReceiver songListStateChangedReceiver = new BroadcastReceiver()
    {
        @Override
        public void onReceive(Context context, Intent intent)
        {
            if (Const.INTENT_ACTION_SONG_LIST_STATE_CHANGED.equals(intent.getAction()))
            {
                mAdapter.handleOnAddSongViaNotification((Song) intent.getParcelableExtra(Const.INTENT_EXTRA_ADDED_NEW_SONG_VIA_NOTIFICATION));
                return;
            }
            if (Const.INTENT_ACTION_UPDATED_SONG_LIST_VIA_NOTIFICATION.equals(intent.getAction()))
            {
                mAdapter.handleOnUpdateSongListViaNotification();
                return;
            }
        }
    };

    private RecyclerView mRecyclerView;
    private RecyclerView.LayoutManager mLayoutManager;
    private SongListAdapter mAdapter;
    private RecyclerView.Adapter mWrappedAdapter;
    private RecyclerViewExpandableItemManager mRecyclerViewExpandableItemManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        return inflater.inflate(R.layout.fragment_song_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState)
    {
        super.onViewCreated(view, savedInstanceState);

        // retrieve the saved instance and set up the expand/collapse listeners
        final Parcelable eimSavedState = (savedInstanceState != null) ? savedInstanceState.getParcelable(SAVED_STATE_SONG_LIST_FRAGMENT) : null;
        mRecyclerViewExpandableItemManager = new RecyclerViewExpandableItemManager(eimSavedState);
        mRecyclerViewExpandableItemManager.setOnGroupExpandListener(this);
        mRecyclerViewExpandableItemManager.setOnGroupCollapseListener(this);

        // get the top view layout
        //RelativeLayout mRelativeLayout = view.findViewById(R.id.fragment_song_list_layout);

        // get the recycler view and initialize its layout manager
        mRecyclerView = view.findViewById(R.id.fragment_song_list_recycler_view);
        mLayoutManager = new LinearLayoutManager(getContext());

        // initialize the adapter
        final SongListAdapter _mAdapter = new SongListAdapter(mRecyclerViewExpandableItemManager, new SongListDataProvider(), new WeakReference<>(this));
        mAdapter = _mAdapter;

        // wrap for expanding
        mWrappedAdapter = mRecyclerViewExpandableItemManager.createWrappedAdapter(_mAdapter);

        // item animation
        final GeneralItemAnimator animator = new RefactoredDefaultItemAnimator();

        // Change animations are enabled by default since support-v7-recyclerview v22.
        // Need to disable them when using animation indicator.
        animator.setSupportsChangeAnimations(false);

        mRecyclerView.setLayoutManager(mLayoutManager);
        mRecyclerView.setAdapter(mWrappedAdapter);  // requires *wrapped* adapter
        mRecyclerView.setItemAnimator(animator);
        mRecyclerView.setHasFixedSize(false);

        // additional decorations
        // noinspection StatementWithEmptyBody
        if (supportsViewElevation())
        {
            // Lollipop or later has native drop shadow feature. ItemShadowDecorator is not required.
        } else
        {
            mRecyclerView.addItemDecoration(new ItemShadowDecorator((NinePatchDrawable) ContextCompat.getDrawable(getContext(), R.drawable.material_shadow_z1)));
        }
        mRecyclerView.addItemDecoration(new SimpleListDividerDecorator(ContextCompat.getDrawable(getContext(), R.drawable.list_divider_h), true));

        // attach the recycler view to the expandable item manager
        mRecyclerViewExpandableItemManager.attachRecyclerView(mRecyclerView);

        // enable the options menu at the top
        setHasOptionsMenu(true);

        // register local broadcast receiver
        IntentFilter intentFilters = new IntentFilter();
        intentFilters.addAction(Const.INTENT_ACTION_SONG_LIST_STATE_CHANGED);
        intentFilters.addAction(Const.INTENT_ACTION_UPDATED_SONG_LIST_VIA_NOTIFICATION);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(songListStateChangedReceiver, intentFilters);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState)
    {
        super.onSaveInstanceState(outState);
        // save current state to support screen rotation, exiting app, etc...
        if (mRecyclerViewExpandableItemManager != null)
            outState.putParcelable(SAVED_STATE_SONG_LIST_FRAGMENT, mRecyclerViewExpandableItemManager.getSavedState());
    }

    @Override
    public void onDestroyView()
    {
        if (mRecyclerViewExpandableItemManager != null)
        {
            mRecyclerViewExpandableItemManager.release();
            mRecyclerViewExpandableItemManager = null;
        }

        if (mRecyclerView != null)
        {
            mRecyclerView.setItemAnimator(null);
            mRecyclerView.setAdapter(null);
            mRecyclerView = null;
        }

        if (mWrappedAdapter != null)
        {
            WrapperAdapterUtils.releaseAll(mWrappedAdapter);
            mWrappedAdapter = null;
        }

        mAdapter = null;
        mLayoutManager = null;

        // unregister local broadcast receiver
        if (getContext() != null)
            LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(songListStateChangedReceiver);

        super.onDestroyView();
    }

    /**
     * @param menu
     * @param inflater
     */
    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater)
    {
        inflater.inflate(R.menu.song_list_options_menu, menu);
        // updates the colors of the menu items
        for (int i = 0; i < menu.size(); i++)
        {
            // the delete icon
            if (R.id.song_list_options_menu_toggle_delete_buttons == menu.getItem(i).getItemId())
            {
                // must be set only once in order to change the color of a menu item icon
                menu.getItem(i).getIcon().mutate();
                menu.getItem(i).setChecked(false);
                menu.getItem(i).getIcon().setColorFilter(getResources().getColor(R.color.colorWhite), PorterDuff.Mode.SRC_ATOP);
            }
        }
    }

    /**
     * @param item
     * @return
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
        // disable the icon's click listener while operations are running
        int id = item.getItemId();
        if (R.id.song_list_options_menu_add_song == id)
        {
            showInputDialogAddSong();
            return true;
        }
        if (R.id.song_list_options_menu_toggle_delete_buttons == id)
        {
            item.setEnabled(false);
            /*
            If the delete icon is checked it should be red and it means it is enabled and the user is able to delete songs.
            If it's not enabled it should be white and the delete buttons on each song item should be removed.
            */
            if (item.isChecked())
            {
                item.setChecked(false);
                item.getIcon().setColorFilter(getResources().getColor(R.color.colorWhite), PorterDuff.Mode.SRC_ATOP);
                onToggleDeleteSongButtons(false);
            } else
            {
                item.setChecked(true);
                item.getIcon().setColorFilter(getResources().getColor(R.color.colorAccent2), PorterDuff.Mode.SRC_ATOP);
                onToggleDeleteSongButtons(true);
            }
            item.setEnabled(true);
            return true;
        }
        if (R.id.song_list_options_menu_share == id)
        {
            showAlertDialogSendSongList();
            return true;
        }
        if (R.id.song_list_options_menu_reset_sent_songs == id)
        {
            onResetSentSongs();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAlertDialogSendSongList()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.alert_dialog_share_song_list_title);
        builder.setMessage(R.string.alert_dialog_share_song_list_text);
        final DialogInterface.OnClickListener clickListener = new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                if (DialogInterface.BUTTON_POSITIVE == which)
                {
                    shareSongList();
                    dialog.dismiss();
                } else if (DialogInterface.BUTTON_NEGATIVE == which)
                {
                    dialog.cancel();
                }
            }
        };
        builder.setPositiveButton(R.string.dialog_ok, clickListener);
        builder.setNegativeButton(R.string.dialog_cancel, clickListener);
        builder.show();
    }

    private void shareSongList()
    {
        if (!Server.getInstance().isThreadServiceRunning() && !Client.getInstance().isThreadServiceRunning())
            return;

        MyMessage msg;
        try // DONE
        {
            msg = new MyMessage(MyEnums.MessageType.SONG_LIST_MESSAGE);
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return;
        }
        Server.getInstance().onBroadcastMessageToClients(msg);
        Client.getInstance().onSendMessage(msg);
    }

    private void onResetSentSongs()
    {
        mAdapter.handleOnResetSentSongs();
    }

    private void onToggleDeleteSongButtons(boolean enabled)
    {
        mAdapter.setDeleteSongButtonEnabled(enabled);
        mAdapter.handleOnToggleDeleteSongButtons();
    }

    /**
     * Shows an input dialog with two input fields - for author and song name.
     */
    private void showInputDialogAddSong()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.input_dialog_add_song_title);
        // create a linear layout for the two input fields
        View inflatedView = getLayoutInflater().inflate(R.layout.input_dialog_two_text_fields, null);
        // set up the author input field
        final EditText inputSongAuthor = inflatedView.findViewById(R.id.input_dialog_two_text_fields_text1);
        inputSongAuthor.setHint(R.string.input_dialog_add_song_author_hint);
        inputSongAuthor.setInputType(InputType.TYPE_CLASS_TEXT);
        inputSongAuthor.setTypeface(Typeface.MONOSPACE);
        inputSongAuthor.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Const.INPUT_DIALOG_TEXT_MAX_LENGTH)});
        // set up the song name input field
        final EditText inputSongTitle = inflatedView.findViewById(R.id.input_dialog_two_text_fields_text2);
        inputSongTitle.setHint(R.string.input_dialog_add_song_title_hint);
        inputSongTitle.setInputType(InputType.TYPE_CLASS_TEXT);
        inputSongTitle.setTypeface(Typeface.MONOSPACE);
        inputSongTitle.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Const.INPUT_DIALOG_TEXT_MAX_LENGTH)});
        // add the input fields to the layout and it then to the dialog builder
        builder.setView(inflatedView);
        // create button click listener
        final DialogInterface.OnClickListener clickListener = new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                if (DialogInterface.BUTTON_POSITIVE == which)
                {
                    dialog.dismiss();
                    onSongAdd(inputSongAuthor.getText().toString(), inputSongTitle.getText().toString());
                } else if (DialogInterface.BUTTON_NEGATIVE == which)
                {
                    dialog.cancel();
                }
            }
        };
        // set up the OK and Cancel buttons
        builder.setPositiveButton(R.string.dialog_ok, clickListener);
        builder.setNegativeButton(R.string.dialog_cancel, clickListener);
        // present the dialog box
        builder.show();
    }

    private void onSongAdd(String author, String songTitle)
    {
        // defensive coding
        if (author == null || songTitle == null) return;
        // remove whitespaces
        author = author.trim();
        songTitle = songTitle.trim();
        if (author.length() == 0 || songTitle.length() == 0) return;
        mAdapter.handleOnAddSong(new Song(author, songTitle));
    }

    public void showInputDialogEditSong(final String oldAuthor, final String oldSongTitle, final int groupPosition, final int childPosition)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.input_dialog_edit_song_title);
        // create a linear layout for the two input fields
        View inflatedView = getLayoutInflater().inflate(R.layout.input_dialog_two_text_fields, null);
        // set up the author input field
        final EditText inputSongAuthor = inflatedView.findViewById(R.id.input_dialog_two_text_fields_text1);
        inputSongAuthor.setHint(R.string.input_dialog_add_song_author_hint);
        inputSongAuthor.setInputType(InputType.TYPE_CLASS_TEXT);
        inputSongAuthor.setTypeface(Typeface.MONOSPACE);
        inputSongAuthor.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Const.INPUT_DIALOG_TEXT_MAX_LENGTH)});
        inputSongAuthor.setText(oldAuthor);
        // set up the song name input field
        final EditText inputSongTitle = inflatedView.findViewById(R.id.input_dialog_two_text_fields_text2);
        inputSongTitle.setHint(R.string.input_dialog_add_song_title_hint);
        inputSongTitle.setInputType(InputType.TYPE_CLASS_TEXT);
        inputSongTitle.setTypeface(Typeface.MONOSPACE);
        inputSongTitle.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Const.INPUT_DIALOG_TEXT_MAX_LENGTH)});
        inputSongTitle.setText(oldSongTitle);
        // add the input fields to the layout and it then to the dialog builder
        builder.setView(inflatedView);
        // create button click listener
        final DialogInterface.OnClickListener clickListener = new DialogInterface.OnClickListener()
        {
            @Override
            public void onClick(DialogInterface dialog, int which)
            {
                if (DialogInterface.BUTTON_POSITIVE == which)
                {
                    dialog.dismiss();
                    onSongEdit(inputSongAuthor.getText().toString(), inputSongTitle.getText().toString(), groupPosition, childPosition);
                } else if (DialogInterface.BUTTON_NEGATIVE == which)
                {
                    dialog.cancel();
                }
            }
        };
        // set up the OK and Cancel buttons
        builder.setPositiveButton(R.string.dialog_ok, clickListener);
        builder.setNegativeButton(R.string.dialog_cancel, clickListener);
        // present the dialog box
        builder.show();
    }

    private void onSongEdit(String newAuthor, String newSongTitle, int groupPosition, int childPosition)
    {
        // defensive coding
        if (newAuthor == null || newSongTitle == null) return;
        // remove whitespaces
        newAuthor = newAuthor.trim();
        newSongTitle = newSongTitle.trim();
        if (newAuthor.length() == 0 || newSongTitle.length() == 0) return;
        mAdapter.handleOnEditSong(newAuthor, newSongTitle, groupPosition, childPosition);
    }

    @Override
    public void onGroupExpand(int groupPosition, boolean fromUser, Object payload)
    {
        // NOTE: fromUser is false because explicitly calling the
        // RecyclerViewExpandableItemManager.expand() method in adapter
        adjustScrollPositionOnGroupExpanded(groupPosition);
    }

    @Override
    public void onGroupCollapse(int groupPosition, boolean fromUser, Object payload)
    {
    }

    private void adjustScrollPositionOnGroupExpanded(int groupPosition)
    {
        int childItemHeight = getActivity().getResources().getDimensionPixelSize(R.dimen.song_list_item_height);
        int topMargin = (int) (getActivity().getResources().getDisplayMetrics().density * 16); // top-spacing: 16dp
        // int bottomMargin = topMargin; // bottom-spacing: 16dp
        mRecyclerViewExpandableItemManager.scrollToGroup(groupPosition, childItemHeight, topMargin, topMargin);
    }

    private boolean supportsViewElevation()
    {
        return (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP);
    }
}

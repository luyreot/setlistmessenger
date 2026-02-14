package com.dsmndev.setlistmessenger.fragments.quickmessages;

import android.content.DialogInterface;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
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
import com.dsmndev.setlistmessenger.model.QuickMessage;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.Const;

import org.json.JSONException;

import java.lang.ref.WeakReference;

public class QuickMessagesFragment extends Fragment implements View.OnClickListener
{
    private RecyclerView mRecyclerView;
    private QuickMessagesAdapter mAdapter;
    private RecyclerView.LayoutManager mLayoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState)
    {
        View view = inflater.inflate(R.layout.fragment_quick_messages, container, false);

        mRecyclerView = view.findViewById(R.id.fragment_quick_messages_recycler_view);
        mLayoutManager = new LinearLayoutManager(getContext());
        mAdapter = new QuickMessagesAdapter(new WeakReference<>(this));

        mAdapter.setOnItemClickListener(this);

        mRecyclerView.setLayoutManager(mLayoutManager);
        mRecyclerView.setAdapter(mAdapter);
        mRecyclerView.setHasFixedSize(false);

        // enable the options menu at the top
        setHasOptionsMenu(true);

        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater)
    {
        inflater.inflate(R.menu.quick_messages_options_menu, menu);
        // updates the colors of the menu items
        for (int i = 0; i < menu.size(); i++)
        {
            // the delete icon
            if (R.id.quick_messages_options_menu_toggle_delete_buttons == menu.getItem(i).getItemId())
            {
                // must be set only once in order to change the color of a menu item icon
                menu.getItem(i).getIcon().mutate();
                menu.getItem(i).setChecked(false);
                menu.getItem(i).getIcon().setColorFilter(getResources().getColor(R.color.colorWhite), PorterDuff.Mode.SRC_ATOP);
            }
        }
        //super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
        int id = item.getItemId();
        if (R.id.quick_messages_options_menu_add_quick_message == id)
        {
            showInputDialogAddMessage();
            return true;
        }
        if (R.id.quick_messages_options_menu_toggle_delete_buttons == id)
        {
            // disable the icon's click listener while operations are running
            item.setEnabled(false);
            /*
            If the delete icon is checked it should be red and it means it is enabled and the user is able to delete songs.
            If it's not enabled it should be white and the delete buttons on each song item should be removed.
            */
            if (item.isChecked())
            {
                item.setChecked(false);
                item.getIcon().setColorFilter(getResources().getColor(R.color.colorWhite), PorterDuff.Mode.SRC_ATOP);
                onToggleDeleteMessageButtons(false);
            } else
            {
                item.setChecked(true);
                item.getIcon().setColorFilter(getResources().getColor(R.color.colorAccent2), PorterDuff.Mode.SRC_ATOP);
                onToggleDeleteMessageButtons(true);
            }
            item.setEnabled(true);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void onToggleDeleteMessageButtons(boolean enabled)
    {
        mAdapter.setDeleteMessageButtonsEnabled(enabled);
        mAdapter.handleOnToggleDeleteMessageButtons();
    }

    private void showInputDialogAddMessage()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.input_dialog_add_quick_message_title);
        // create a linear layout for the two input fields
        View inflatedView = getLayoutInflater().inflate(R.layout.input_dialog_one_text_field, null);
        // set up the msg input field
        final EditText inputMessage = inflatedView.findViewById(R.id.input_dialog_one_text_field_text);
        inputMessage.setInputType(InputType.TYPE_CLASS_TEXT);
        inputMessage.setTypeface(Typeface.MONOSPACE);
        inputMessage.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Const.INPUT_DIALOG_TEXT_MAX_LENGTH)});
        inputMessage.setHint(R.string.input_dialog_add_quick_message_hint);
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
                    onAddMessage(inputMessage.getText().toString());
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

    private void onAddMessage(String msg)
    {
        if (msg == null) return;
        msg = msg.trim();
        if (msg.length() == 0) return;
        mAdapter.handleOnAddMessage(new QuickMessage(msg));
    }

    @Override
    public void onClick(View v)
    {
        QuickMessagesAdapter.QuickMessageViewHolder viewHolder = (QuickMessagesAdapter.QuickMessageViewHolder) v.getTag();
        int position = viewHolder.getAdapterPosition();
        if (R.id.fragment_quick_messages_item_text_view == v.getId())
        {
            onItemClick(position);
            return;
        }
        if (R.id.fragment_quick_messages_item_button_delete_message == v.getId())
        {
            onDeleteClick(position);
            return;
        }
    }

    private void onItemClick(int position)
    {
        sendMessage(mAdapter.getmData().get(position));
    }

    private void onDeleteClick(int position)
    {
        mAdapter.handleOnDeleteMessage(position);
    }

    private void sendMessage(QuickMessage quickMessage)
    {
        if (!Server.getInstance().isThreadServiceRunning() && !Client.getInstance().isThreadServiceRunning())
            return;

        MyMessage msg;
        try // DONE
        {
            msg = new MyMessage(quickMessage);
        } catch (JSONException e)
        {
            //e.printStackTrace();
            return;
        }
        Server.getInstance().onBroadcastMessageToClients(msg);
        Client.getInstance().onSendMessage(msg);
    }
}

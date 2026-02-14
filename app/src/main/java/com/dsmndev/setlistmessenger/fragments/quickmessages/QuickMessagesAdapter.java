package com.dsmndev.setlistmessenger.fragments.quickmessages;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.model.QuickMessage;
import com.dsmndev.setlistmessenger.utils.IO;
import com.dsmndev.setlistmessenger.utils.QuickMessagesManager;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.LinkedList;

public class QuickMessagesAdapter extends RecyclerView.Adapter<QuickMessagesAdapter.QuickMessageViewHolder>
{
    public static class QuickMessageViewHolder extends RecyclerView.ViewHolder
    {
        private TextView mTextView;
        private ImageButton mDeleteMsgButton;

        public QuickMessageViewHolder(@NonNull View itemView, View.OnClickListener listener)
        {
            super(itemView);
            mTextView = itemView.findViewById(R.id.fragment_quick_messages_item_text_view);
            mDeleteMsgButton = itemView.findViewById(R.id.fragment_quick_messages_item_button_delete_message);
            mTextView.setTag(this);
            mTextView.setOnClickListener(listener);
            mDeleteMsgButton.setTag(this);
            mDeleteMsgButton.setOnClickListener(listener);
        }
    }

    private WeakReference<QuickMessagesFragment> quickMessageFragmentWeakReference;
    private LinkedList<QuickMessage> mData;
    private View.OnClickListener mListener;
    private boolean deleteMessageButtonsEnabled;

    public QuickMessagesAdapter(WeakReference<QuickMessagesFragment> quickMessageFragmentWeakReference)
    {
        this.quickMessageFragmentWeakReference = quickMessageFragmentWeakReference;
        this.deleteMessageButtonsEnabled = false;
        if (QuickMessagesManager.getInstance().getMsgSet().isEmpty())
        {
            this.mData = new LinkedList<>();
        } else
        {
            this.mData = new LinkedList<>(QuickMessagesManager.getInstance().getMsgSet());
            Collections.sort(this.mData);
        }
    }

    @NonNull
    @Override
    public QuickMessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int i)
    {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_quick_messages_item, parent, false);
        QuickMessageViewHolder viewHolder = new QuickMessageViewHolder(view, mListener);
        return viewHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull QuickMessageViewHolder holder, int position)
    {
        // get msg item
        QuickMessage item = mData.get(position);
        // set the text of that text view
        holder.mTextView.setText(item.getMessage());
        holder.mDeleteMsgButton.setVisibility(deleteMessageButtonsEnabled ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public int getItemCount()
    {
        return this.mData.size();
    }

    public void handleOnToggleDeleteMessageButtons()
    {
        notifyDataSetChanged();
    }

    public void handleOnAddMessage(QuickMessage newMsg)
    {
        if (QuickMessagesManager.getInstance().addMsg(newMsg))
        {
            int position = addNewQuickMessage(newMsg);

            if (position != -1)
            {
                notifyItemInserted(position);

                if (quickMessageFragmentWeakReference != null && quickMessageFragmentWeakReference.get() != null)
                    IO.saveQuickMessagesData(quickMessageFragmentWeakReference.get().getContext());
            }
        }
    }

    /**
     * Adds new quick message to the list and returns the position at which it was added.
     * Returns -1 if something went wrong.
     *
     * @param newMsg
     * @return
     */
    private int addNewQuickMessage(QuickMessage newMsg)
    {
        // if msg is the first in the list > add and return
        if (mData.isEmpty())
        {
            mData.add(newMsg);
            return 0;
        }

        // if other msg already exist in the list
        int compareResult;
        for (int i = 0; i < mData.size(); i++)
        {
            compareResult = newMsg.compareTo(mData.get(i));
            if (compareResult < 0)
            {
                // add msg at index i
                mData.add(i, newMsg);
                return i;
            } else if (compareResult > 0 && i == mData.size() - 1)
            {
                // add msg at the end of the list
                mData.add(newMsg);
                return mData.size() - 1;
            }
        }

        return -1;
    }

    public void handleOnDeleteMessage(int position)
    {
        QuickMessage deletedMsg;
        try
        {
            deletedMsg = mData.remove(position);
        } catch (IndexOutOfBoundsException e)
        {
            //e.printStackTrace();
            return;
        }
        notifyItemRemoved(position);
        QuickMessagesManager.getInstance().removeMsg(deletedMsg);

        if (quickMessageFragmentWeakReference != null && quickMessageFragmentWeakReference.get() != null)
            IO.saveQuickMessagesData(quickMessageFragmentWeakReference.get().getContext());
    }

    public void setOnItemClickListener(View.OnClickListener listener)
    {
        mListener = listener;
    }

    public LinkedList<QuickMessage> getmData()
    {
        return mData;
    }

    public void setDeleteMessageButtonsEnabled(boolean deleteMsgButtonsEnabled)
    {
        this.deleteMessageButtonsEnabled = deleteMsgButtonsEnabled;
    }
}

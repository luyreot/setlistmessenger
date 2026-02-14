package com.dsmndev.setlistmessenger.fragments.setlists;

import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import com.dsmndev.setlistmessenger.model.Setlist;
import com.dsmndev.setlistmessenger.utils.IO;
import com.dsmndev.setlistmessenger.utils.SetlistsManager;

import java.lang.ref.WeakReference;

public class SetlistsAdapter extends RecyclerView.Adapter<SetlistsAdapter.SetlistsViewHolder>
{
    public static class SetlistsViewHolder extends RecyclerView.ViewHolder
    {
        public SetlistsViewHolder(@NonNull View itemView)
        {
            super(itemView);
        }
    }

    private SetlistsDataProvider setlistsDataProvider;
    private WeakReference<SetlistsFragment> setlistsFragmentWeakReference;
    private View.OnClickListener mListener;
    private boolean deleteSetlistButtonsEnabled;

    public SetlistsAdapter(SetlistsDataProvider setlistsDataProvider, WeakReference<SetlistsFragment> setlistsFragmentWeakReference)
    {
        this.setlistsDataProvider = setlistsDataProvider;
        this.setlistsFragmentWeakReference = setlistsFragmentWeakReference;
        this.deleteSetlistButtonsEnabled = false;
    }

    @NonNull
    @Override
    public SetlistsViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i)
    {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull SetlistsViewHolder setlistsViewHolder, int i)
    {

    }

    @Override
    public int getItemCount()
    {
        return 0;
    }

    public void setOnItemClickListener(View.OnClickListener mListener)
    {
        this.mListener = mListener;
    }

    public void handleOnAddSetlist(Setlist newSetlist)
    {
        if (SetlistsManager.getInstance().addSetlist(newSetlist))
        {
            int position = setlistsDataProvider.addItem(newSetlist);
            if (position != -1)
            {
                notifyItemInserted(position);
                if (setlistsFragmentWeakReference != null && setlistsFragmentWeakReference.get() != null)
                {
                    // TODO save new setlist
                }
            }
        }
    }

    // Utils

    public void setDeleteSetlistButtonsEnabled(boolean deleteSetlistButtonsEnabled)
    {
        this.deleteSetlistButtonsEnabled = deleteSetlistButtonsEnabled;
    }
}

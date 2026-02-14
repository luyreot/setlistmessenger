package com.dsmndev.setlistmessenger.main;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.NavigationView;
import android.support.v4.app.Fragment;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.MenuItem;
import android.widget.TextView;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.fragments.client.ClientFragment;
import com.dsmndev.setlistmessenger.fragments.quickmessages.QuickMessagesFragment;
import com.dsmndev.setlistmessenger.fragments.server.ServerFragment;
import com.dsmndev.setlistmessenger.fragments.setlists.SetlistsFragment;
import com.dsmndev.setlistmessenger.fragments.settings.SettingsFragment;
import com.dsmndev.setlistmessenger.fragments.songlist.SongListFragment;
import com.dsmndev.setlistmessenger.services.MyNotificationService;
import com.dsmndev.setlistmessenger.sockets.Client;
import com.dsmndev.setlistmessenger.sockets.Server;
import com.dsmndev.setlistmessenger.utils.SharedSettingsManager;

import java.lang.ref.WeakReference;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener
{
    private DrawerLayout drawer;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        setActionBarTitle(R.string.title_home);

        Toolbar toolbar = findViewById(R.id.activity_main_toolbar);
        setSupportActionBar(toolbar);
        drawer = findViewById(R.id.activity_main_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView navView = findViewById(R.id.activity_main_nav_view);
        navView.setNavigationItemSelectedListener(this);

        Server.getInstance().setMainActivityWeakReference(new WeakReference<>(this));
        Client.getInstance().setMainActivityWeakReference(new WeakReference<>(this));

        SharedSettingsManager.getInstance().loadSettings(this);

        ((TextView) findViewById(R.id.tutorial_text_host_join)).setText(HOST_JOIN);
        ((TextView) findViewById(R.id.tutorial_text_my_songs)).setText(MY_SONGS);
        ((TextView) findViewById(R.id.tutorial_text_quick_messages)).setText(QUICK_MESSAGES);
        ((TextView) findViewById(R.id.tutorial_text_settings)).setText(SETTINGS);

        // when we want a fragment to be displayed as soon as we load the activity, remove otherwise
        // when rotating the screen; going from background to foreground
        //if (savedInstanceState == null)
        //    openFragmentWithAnim(new ClientFragment(), getString(R.string.fragment_client_tag), R.string.title_client);
    }

    /**
     * Updates the action bar titles when launching the main activity or attaching a fragment.
     *
     * @param title
     */
    private void setActionBarTitle(int title)
    {
        setTitle(title);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item)
    {
        switch (item.getItemId())
        {
            case R.id.drawer_menu_nav_server:
                if (isFragmentActive(getString(R.string.fragment_server_tag))) break;
                openFragmentWithAnim(new ServerFragment(), getString(R.string.fragment_server_tag), R.string.title_server);
                break;
            case R.id.drawer_menu_nav_client:
                if (isFragmentActive(getString(R.string.fragment_client_tag))) break;
                openFragmentWithAnim(new ClientFragment(), getString(R.string.fragment_client_tag), R.string.title_client);
                break;
            case R.id.drawer_menu_nav_setlists:
                if (isFragmentActive(getString(R.string.fragment_setlists_tag))) break;
                openFragmentWithAnim(new SetlistsFragment(), getString(R.string.fragment_setlists_tag), R.string.title_setlists);
                break;
            case R.id.drawer_menu_nav_song_list:
                if (isFragmentActive(getString(R.string.fragment_song_list_tag))) break;
                openFragmentWithAnim(new SongListFragment(), getString(R.string.fragment_song_list_tag), R.string.title_song_list);
                break;
            case R.id.drawer_menu_nav_quick_messages:
                if (isFragmentActive(getString(R.string.fragment_quick_messages_tag))) break;
                openFragmentWithAnim(new QuickMessagesFragment(), getString(R.string.fragment_quick_messages_tag), R.string.title_quick_messages);
                break;
            case R.id.drawer_menu_nav_settings:
                if (isFragmentActive(getString(R.string.fragment_settings_tag))) break;
                openFragmentWithAnim(new SettingsFragment(), getString(R.string.fragment_settings_tag), R.string.title_settings);
                break;
        }
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    /**
     * @param tag is checked if its respective fragment is currently attached to the main activity.
     * @return True - if it is, False - otherwise
     */
    private boolean isFragmentActive(String tag)
    {
        return getSupportFragmentManager().getBackStackEntryCount() != 0 && tag.equals(getSupportFragmentManager().getBackStackEntryAt(getSupportFragmentManager().getBackStackEntryCount() - 1).getName());
    }

    /**
     * Removes any previously attached fragments from the nav stack
     * and then attaches the provided fragment to the main activity. Also updates the action bar title.
     *
     * @param fragment The fragment itself
     * @param tag      The tag of the attached fragment
     * @param titleId  The new title of the action bar
     */
    private void openFragmentWithAnim(Fragment fragment, String tag, int titleId)
    {
        setActionBarTitle(titleId);
        getSupportFragmentManager().popBackStack(); // remove this line so every time a fragment is loaded it will stay in the back stack
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(R.anim.enter_from_right, R.anim.exit_to_right, R.anim.enter_from_right, R.anim.exit_to_right)
                .addToBackStack(tag)
                .replace(R.id.activity_main_fragment_container, fragment)
                .commit();
    }

    /**
     * Back button event handler. If a fragment is attached it will pop it and update the action bar title.
     * If press while in the main activity it will exit the app.
     */
    @Override
    public void onBackPressed()
    {
        if (drawer.isDrawerOpen(GravityCompat.START))
        {
            drawer.closeDrawer(GravityCompat.START);
        } else
        {
            if (getSupportFragmentManager().getBackStackEntryCount() == 1)
                setActionBarTitle(R.string.title_home);

            super.onBackPressed();
        }
    }

    public void startSongNotificationService(String action)
    {
        Intent myService = new Intent(this, MyNotificationService.class);
        myService.setAction(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForegroundService(myService);
        else
            startService(myService);
    }

    public void stopSongNotificationService(String action)
    {
        Intent myService = new Intent(this, MyNotificationService.class);
        myService.setAction(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForegroundService(myService);
        else
            startService(myService);
    }

    /**
     * Returns true if MyNotificationService is currently running, False - otherwise.
     *
     * @return
     */
    private boolean isSongNotificationServiceRunning()
    {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) return false;
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE))
            if (MyNotificationService.class.getName().equals(service.service.getClassName()))
                return true;

        return false;
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        if (Server.getInstance().isThreadServiceRunning())
            openFragmentWithAnim(new ServerFragment(), getString(R.string.fragment_server_tag), R.string.title_server);
        if (Client.getInstance().isThreadServiceRunning())
            openFragmentWithAnim(new ClientFragment(), getString(R.string.fragment_client_tag), R.string.title_client);
    }

    private static final String HOST_JOIN = "No Internet connection needed!\n\nAll devices must be connected to the same Wi-Fi router or mobile hotspot.\n\nMake sure \'Keep Wi-Fi on during sleep\' from your Wi-Fi settings is set to \'Always\' to prevent your phone from disconnecting.\n\nIf you get \'Local IP Address not found\' or \'Server not found\' error make sure your mobile network is disabled and then restart the server (Host) or client (Join). After a connection has been established you can re-enable the mobile network if you wish. When hosting a server make sure that all clients input the ip address displayed under \'Server is running\'.";
    private static final String MY_SONGS = "Add songs by clicking the + button at the top. The trash icon toggles the delete buttons for each individual song item.\n\nThere are two types of \'song messages\' indicated with two different icons: \u25B6 sends a message as a first next song, \u25B6\u25B6 – as a second.\n\nSent songs\' background color will change. To reset it, click the drop-like icon at the top. The background color will automatically reset if the app is closed and neither the server nor the client is running.\n\nAlso, tap the share icon to send your whole song list to all connected devices.";
    private static final String QUICK_MESSAGES = "Create and send short message templates. Adding and deleting happens in the same way as with the songs. Tapping on a quick message item will send it over the network.";
    private static final String SETTINGS = "Choose how songs are displayed in a notification: Song Title – Author Name or vice versa.\nBy default – Author Name – Song Title\n\nChange the way how song lists are sorted – by author name or song title.\nBy default – Author Name.\n\nControl whether to automatically save received \'song messages\' via notification.\nBy default – disabled.\n\nToggle changing the background color of sent songs.\nBy default - enabled.\n\nEnable or disable group collapsing when sending a song.\nBy default - enabled.\n\nChoose whether tapping on a song item will open a box to edit its author name and song title.\nBy default - disabled.";
}

package com.dsmndev.setlistmessenger.receivers;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.support.v4.app.FragmentActivity;
import android.support.v4.content.LocalBroadcastManager;

import com.dsmndev.setlistmessenger.R;
import com.dsmndev.setlistmessenger.utils.Const;

import java.lang.reflect.Method;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.ByteOrder;
import java.util.Enumeration;
import java.util.regex.Pattern;

public class WifiStateReceiver extends BroadcastReceiver
{
    private static String lastServerIp = null;

    public static String getLastServerIp()
    {
        return lastServerIp;
    }

    public static void setLastServerIp(String lastServerIp)
    {
        WifiStateReceiver.lastServerIp = lastServerIp;
    }

    public static void saveLastServerIp(FragmentActivity activity)
    {
        if (lastServerIp == null || activity == null) return;
        SharedPreferences sharedPreferences = activity.getPreferences(Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(activity.getString(R.string.settings_key_last_server_ip), WifiStateReceiver.lastServerIp);
        editor.apply();
    }

    public static void loadLastServerIp(FragmentActivity activity)
    {
        if (activity == null)
        {
            WifiStateReceiver.lastServerIp = Const.LAST_SERVER_IP_DEFAULT_VALUE;
            return;
        }
        SharedPreferences sharedPreferences = activity.getPreferences(Context.MODE_PRIVATE);
        WifiStateReceiver.lastServerIp = sharedPreferences.getString(activity.getString(R.string.settings_key_last_server_ip), Const.LAST_SERVER_IP_DEFAULT_VALUE);
    }

    /**
     * Cam return null.
     *
     * @param context Should always use an instance of the application context
     * @return
     */
    public static String getLocalIpAddress(Context context)
    {
        if (context == null) return null;

        if (isConnectedToWifi(context.getApplicationContext()))
            return getWifiAddress(context.getApplicationContext()); // connected to wifi network
        else
            return getWlan0InterfaceAddress(); // connected to hotspot
    }

    /**
     * @param context Should always use an instance of the application context
     * @return The wifi ip if connected. Otherwise - null
     */
    private static String getWifiAddress(Context context)
    {
        // connected to wifi, get the wifi assigned ip
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (wifiManager == null) return null;

        // The returned IP address being an int also rules it out for being IPv6 compliant.
        int ipAddress = wifiManager.getConnectionInfo().getIpAddress();

        // Convert little-endian to big-endian if needed
        if (ByteOrder.nativeOrder().equals(ByteOrder.LITTLE_ENDIAN))
            ipAddress = Integer.reverseBytes(ipAddress);

        byte[] ipByteArray = BigInteger.valueOf(ipAddress).toByteArray();

        String ipAddressString = null;
        try // DONE
        {
            ipAddressString = InetAddress.getByAddress(ipByteArray).getHostAddress();
        } catch (UnknownHostException e)
        {
            //e.printStackTrace();
        }
        return ipAddressString;
    }

    /**
     * @return The wlan0 interface ip address when connected through wifi or hotspot or null
     */
    private static String getWlan0InterfaceAddress()
    {
        final Pattern IP4_PATTERN = Pattern.compile("^(([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.){3}([01]?\\d\\d?|2[0-4]\\d|25[0-5])$");
        String wlan0Address = null;
        try // DONE
        {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements())
            {
                NetworkInterface netFace = interfaces.nextElement();
                // filters out 127.0.0.1 and inactive interfaces, is null for mobile network
                if (netFace.isLoopback() || !netFace.isUp() || netFace.getHardwareAddress() == null)
                    continue;

                Enumeration<InetAddress> addresses = netFace.getInetAddresses();
                while (addresses.hasMoreElements())
                {
                    InetAddress addr = addresses.nextElement();
                    wlan0Address = addr.getHostAddress();
                    if (IP4_PATTERN.matcher(wlan0Address).matches())
                        return wlan0Address;
                }
            }
        } catch (SocketException e)
        {
            //e.printStackTrace();
        }
        // address not found, will return null
        return wlan0Address;
    }

    /**
     * @param context Should always use an instance of the application context
     * @return True - when either connected to a wifi network or hotspot is enabled, False - otherwise.
     */
    public static boolean isNetworkAvailable(Context context)
    {
        return isConnectedToWifi(context.getApplicationContext()) || isHotspotActive(context.getApplicationContext());
    }

    /**
     * @param context Should always use an instance of the application context
     * @return True - if this device is connected to a Wifi network, False - otherwise or when a required object is null.
     */
    private static boolean isConnectedToWifi(Context context)
    {
        if (context == null) return false;

        ConnectivityManager connectivityManager = ((ConnectivityManager) context.getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE));

        if (connectivityManager == null) return false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
        {
            // For Android 5.0 (Lollipop, API Lvl 21) and above you need to use a different API to check that the device is connected to a WiFi network.
            // The device might also be simultaneously connected to a mobile network.
            Network[] networks = connectivityManager.getAllNetworks();
            if (networks == null) return false;

            for (Network network : networks)
            {
                NetworkInfo info = connectivityManager.getNetworkInfo(network);
                if (info != null
                        && info.getType() == ConnectivityManager.TYPE_WIFI
                        && info.isAvailable()
                        && info.isConnected())
                {
                    return true;
                }
            }
            return false;
        } else
        {

            NetworkInfo wifiInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            if (wifiInfo == null) return false;
            return wifiInfo.isConnected();
        }
    }

    /**
     * @param context Should always use an instance of the application context
     * @return True - if this device has Hotspot enabled, False - otherwise or when a required object is null or an exception is thrown.
     */
    private static boolean isHotspotActive(Context context)
    {
        if (context == null) return false;
        WifiManager wifiManager = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        if (wifiManager == null) return false;
        try // DONE
        {
            // NOTE: uses reflection
            final Method method = wifiManager.getClass().getDeclaredMethod("isWifiApEnabled");
            method.setAccessible(true); // in the case of visibility change in future APIs
            return (Boolean) method.invoke(wifiManager);
        } catch (final Throwable ignored)
        {
        }
        return false;
    }

    // Receiver methods =============================================================

    private void sendBroadcast(Context context, boolean wifiState)
    {
        // update the song list view if that fragment is running
        Intent wifiStateChangedIntent = new Intent(Const.INTENT_ACTION_NETWORK_STATE_CHANGED);
        wifiStateChangedIntent.putExtra(Const.INTENT_EXTRA_NETWORK_STATE_CHANGED_BOOL, wifiState || isNetworkAvailable(context.getApplicationContext()));
        LocalBroadcastManager.getInstance(context).sendBroadcast(wifiStateChangedIntent);
    }

    @Override
    public void onReceive(Context context, Intent intent)
    {
        // wifi state changes
        if ("android.net.wifi.STATE_CHANGE".equals(intent.getAction()))
        {
            sendBroadcast(context, isConnectedToWifi(context));
        }
        // hotspot state changes
        if ("android.net.wifi.WIFI_AP_STATE_CHANGED".equals(intent.getAction()))
        {
            int state = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, 0);
            /*
            when enabling, in this order
            11 = WIFI_AP_STATE_DISABLED, 1 for WIFI_STATE_DISABLED
            12 = WIFI_AP_STATE_ENABLING, 2 for WIFI_STATE_ENABLING
            13 = WIFI_AP_STATE_ENABLED, 3 for WIFI_STATE_ENABLED
            when disabling, in this order
            10 = WIFI_AP_STATE_DISABLING, 0 for WIFI_STATE_DISABLING
            11 = WIFI_AP_STATE_DISABLED, 1 for WIFI_STATE_DISABLED
            */
            if (WifiManager.WIFI_STATE_ENABLED == state % 10)
            {   // hotspot enabled
                sendBroadcast(context, true);
            } else if (WifiManager.WIFI_STATE_DISABLING == state % 10 || WifiManager.WIFI_STATE_DISABLED == state % 10)
            {   // hotspot disabled
                sendBroadcast(context, false);
            }
        }
    }
}

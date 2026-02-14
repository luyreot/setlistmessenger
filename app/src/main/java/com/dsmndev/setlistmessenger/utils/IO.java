package com.dsmndev.setlistmessenger.utils;

import android.content.Context;

import com.dsmndev.setlistmessenger.main.BaseApplication;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Loads/saves songlist, setlist and quick messages data to/from storage.
 */
public final class IO
{
    /**
     * Loads the stored data from local storage and parses it.
     *
     * @param baseApp
     */
    public static void loadData(BaseApplication baseApp)
    {
        if (baseApp == null) return;
        loadSongListData(baseApp);
        loadSetListData(baseApp);
        loadQuickMessagesData(baseApp);
    }

    // Loading =================================================================================

    private static void justLoad(BaseApplication baseApp, String fileName)
    {
        FileInputStream fis = null;
        StringBuilder sb = new StringBuilder();
        try // DONE
        {
            fis = baseApp.openFileInput(fileName);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);
            String line;

            while ((line = br.readLine()) != null) sb.append(line);

            // parse the loaded data
            if (Const.JSON_FILE_NAME_SONG_LIST_TAG.equals(fileName))
                SongsManager.getInstance().parseSongsFromStorage(new JSONArray(sb.toString()));
            else if (Const.JSON_FILE_NAME_QUICK_MESSAGES_TAG.equals(fileName))
                QuickMessagesManager.getInstance().parseMsgSetFromStorage(new JSONArray(sb.toString()));
            //else if(Const.JSON_FILE_NAME_SET_LIST_TAG.equals())
        } catch (IOException e)
        {
            //e.printStackTrace();
        } catch (JSONException e)
        {
            //e.printStackTrace();
        } finally
        {
            if (fis != null)
            {
                try // DONE
                {
                    fis.close();
                } catch (IOException e)
                {
                    //e.printStackTrace();
                }
            }
        }
    }

    private static void loadSongListData(BaseApplication baseApp)
    {
        justLoad(baseApp, Const.JSON_FILE_NAME_SONG_LIST_TAG);
    }

    private static void loadQuickMessagesData(BaseApplication baseApp)
    {
        justLoad(baseApp, Const.JSON_FILE_NAME_QUICK_MESSAGES_TAG);
    }

    private static void loadSetListData(BaseApplication baseApp)
    {
        // TODO add load setlist logic
        // justLoad(baseApp, Const.JSON_FILE_NAME_SET_LIST_TAG);
    }

    // Saving =================================================================================

    private static void justSave(final Context context, final String fileName)
    {
        if (context == null) return;

        new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                FileOutputStream fos = null;
                try // DONE
                {
                    fos = context.getApplicationContext().openFileOutput(fileName, Context.MODE_PRIVATE);
                    String data = null;

                    if (Const.JSON_FILE_NAME_SONG_LIST_TAG.equals(fileName))
                        data = SongsManager.getInstance().getSongsAsJSON().toString();
                    else if (Const.JSON_FILE_NAME_QUICK_MESSAGES_TAG.equals(fileName))
                        data = QuickMessagesManager.getInstance().getMsgSetAsJSON().toString();
                    //else if(Const.JSON_FILE_NAME_SET_LIST_TAG.equals(fileName))

                    if (data != null)
                        fos.write(data.getBytes());
                } catch (IOException e)
                {
                    //e.printStackTrace();
                } finally
                {
                    if (fos != null)
                    {
                        try // DONE
                        {
                            fos.close();
                        } catch (IOException e)
                        {
                            //e.printStackTrace();
                        }
                    }
                }
            }
        }).start();

    }

    public static void saveSongListData(final Context context)
    {
        justSave(context, Const.JSON_FILE_NAME_SONG_LIST_TAG);
    }

    public static void saveQuickMessagesData(final Context context)
    {
        justSave(context, Const.JSON_FILE_NAME_QUICK_MESSAGES_TAG);
    }

    public static void saveSetListData(final Context context)
    {
        // TODO add save setlist logic
        //justSave(context, Const.JSON_FILE_NAME_SET_LIST_TAG);
    }
}

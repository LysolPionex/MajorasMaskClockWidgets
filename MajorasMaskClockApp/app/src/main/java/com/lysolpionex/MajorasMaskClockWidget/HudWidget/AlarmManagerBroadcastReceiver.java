package com.lysolpionex.MajorasMaskClockWidget.HudWidget;

import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class AlarmManagerBroadcastReceiver extends BroadcastReceiver
{
    @Override
    public void onReceive(Context context, Intent intent)
    {
        Log.d(MMCW.LogTag(), "Calling hud onUpdate() from AlarmManagerBroadcastReceiver...");
        
        /* 
         * http://code4reference.com/2012/07/android-homescreen-widget-with-alarmmanager/
         * The above website has some additional code in its AlarmManagerBroadcastReceiver, which manages the phone's wakelock.
         * I don't know if that code will be necessary, but there it is, just in case. :)
         */
        
        new MajorasMaskHudClockWidgetProvider().updateAll(context);
    }
}

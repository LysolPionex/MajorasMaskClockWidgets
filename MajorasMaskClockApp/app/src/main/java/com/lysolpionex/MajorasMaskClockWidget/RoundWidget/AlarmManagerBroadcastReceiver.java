package com.lysolpionex.MajorasMaskClockWidget.RoundWidget;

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
        Log.d(MMCW.LogTag(), "Calling round onUpdate() from AlarmManagerBroadcastReceiver...");

        new MajorasMaskRoundClockWidgetProvider().updateAll(context);
    }
}

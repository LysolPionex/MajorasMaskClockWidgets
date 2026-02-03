package com.lysolpionex.MajorasMaskClockWidget.common;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Location;
import android.net.Uri;
import android.util.Log;
import android.widget.RemoteViews;
import android.widget.Toast;

import net.sourceforge.zmanim.AstronomicalCalendar;
import net.sourceforge.zmanim.util.GeoLocation;

import java.util.Calendar;
import java.util.TimeZone;


public abstract class MajorasMaskClockWidgetProvider extends AppWidgetProvider
{
    protected abstract Class<?> GetBroadcastReceiverClass();


    public abstract Bitmap GetWidgetBitmap(Context context, int widgetID);
    public abstract int getLayoutId();
    public abstract int getWidgetImageview();
    public abstract int getWidgetId();
    protected abstract Class<?> GetWidgetProviderClass();

    public void onDeleted(Context context, int[] appWidgetIds){}

    public void onEnabled(Context context)
    {
        super.onEnabled(context);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, GetBroadcastReceiverClass());
        PendingIntent sender = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        Calendar cal = Calendar.getInstance();
        cal.clear(Calendar.MILLISECOND);
        cal.clear(Calendar.SECOND);
        cal.add(Calendar.MINUTE, 1); // once per minute

        // This one schedules the regular minute-by-minute widget updates - the
        // first update from this scheduling will be at the next even minute
        alarmManager.setRepeating(AlarmManager.RTC, cal.getTimeInMillis(), MMCW.ONE_MINUTE_INTERVAL, sender);
    }

    public void onDisabled(Context context)
    {
        Intent intent = new Intent(context, GetBroadcastReceiverClass());
        PendingIntent sender = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        alarmManager.cancel(sender);

        super.onDisabled(context);  //likely unnecessary, but good coding practice
    }

    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int appWidgetId)
    {
        int []appWidgetIds = new int[]{appWidgetId};

        updateAll(context, appWidgetManager, appWidgetIds);
    }

    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds)
    {
        updateAll(context, appWidgetManager, appWidgetIds);
    }

    public void updateAll(Context context) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int[] appWidgetIds = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, GetWidgetProviderClass()));

        updateAll(context, appWidgetManager, appWidgetIds);
    }
    public void updateAll(Context context, AppWidgetManager appWidgetManager, int[] allWidgetIDs)
    {
        if(allWidgetIDs.length == 0)
        {
            Log.d(MMCW.LogTag(), "There are no Widgets");
            return;
        }

        Location location = null;
        MMCWPreferences preferences = new MMCWPreferences(context);

        if(preferences.GetUseLocalDawnDuskTime())
        {
            location = Utils.GetLocation(context);
        }

        if(location != null)
        {
            Calendar calendar = Calendar.getInstance();
            AstronomicalCalendar astronomicalCalendar = new AstronomicalCalendar(new GeoLocation("", location.getLatitude(), location.getLongitude(), TimeZone.getDefault()));

            calendar.setTime(astronomicalCalendar.getSunrise());
            preferences.SetLocalDawnTime(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            calendar.setTime(astronomicalCalendar.getSunset());
            preferences.SetLocalDuskTime(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE));

            Log.i(MMCW.LogTag(), "sunrise: " + astronomicalCalendar.getSunrise().toString() + "\tsunset: " + astronomicalCalendar.getSunset() + "\tLoc: " + location.getLatitude() + "," + location.getLongitude());
        }

        //this loop iterates over each instance of this widget, and updates each according to their own preferences
        for(int currentWidgetID : allWidgetIDs)
        {
            preferences = new MMCWPreferences(context, currentWidgetID);

            if( preferences == null || !preferences.GetWidgetSetup() )    //if the preferences failed for some reason (unlikely) or, more likely if the widget can't update yet
            {
                continue;       //likely hasn't finished config activity
            }
            else
            {
                update(context, appWidgetManager, currentWidgetID);     //actual grunt-work of updating the widget
            }
        }
    }

    public void update(Context context, AppWidgetManager appWidgetManager, int currentWidgetID)
    {
        MMCWPreferences preferences = new MMCWPreferences(context, currentWidgetID);

        // set current date
        Calendar date = Calendar.getInstance();

        RemoteViews views = BuildRemoteViews(context, currentWidgetID);
        appWidgetManager.updateAppWidget(currentWidgetID, views);

        Utils.PlaySoundsAndVibrate(context, preferences, date);
    }

    public RemoteViews BuildRemoteViews(Context context, int widgetID)
    {
        Bitmap widgetBitmap = GetWidgetBitmap(context, widgetID);

        RemoteViews views = new RemoteViews(context.getPackageName(), getLayoutId());
        views.setImageViewBitmap(getWidgetImageview(), widgetBitmap);

        //make this view clickable
        Intent intent = new Intent(context, MajorasMaskClockWidgetConfig.class);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetID);
        intent.setData(Uri.withAppendedPath(Uri.parse("abc" + "://widget/id/"), String.valueOf(widgetID)));
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(getWidgetId(), pendingIntent);

        return views;
    }
}

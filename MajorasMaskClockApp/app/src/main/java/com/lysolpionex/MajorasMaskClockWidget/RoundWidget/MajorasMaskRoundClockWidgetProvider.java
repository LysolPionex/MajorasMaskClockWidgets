package com.lysolpionex.MajorasMaskClockWidget.RoundWidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;

import java.util.Calendar;

import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetProvider;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.net.Uri;
import android.util.Log;
import android.widget.RemoteViews;
import android.widget.Toast;

public class MajorasMaskRoundClockWidgetProvider extends MajorasMaskClockWidgetProvider
{
    @Override
    protected Class<?> GetBroadcastReceiverClass()
    {
        return AlarmManagerBroadcastReceiver.class;
    }

    public void onEnabled(Context context)
    {
        Log.d(MMCW.LogTag(), "Round Enabled");
        super.onEnabled(context);
    }

    public void onDisabled(Context context)
    {
        Log.d(MMCW.LogTag(), "Round Disabled");
        super.onDisabled(context);
    }

    public RemoteViews BuildRemoteViews(Context context, int widgetID)
    {
        Bitmap widgetBitmap = GetAnalogWidgetBitmap(context, widgetID);
        
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.analog_widget);
        views.setImageViewBitmap(R.id.widget_imageview, widgetBitmap);
        
        //make this view clickable
        Intent intent = new Intent(context, com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig.class);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetID);
        intent.setData(Uri.withAppendedPath(Uri.parse("abc" + "://widget/id/"), String.valueOf(widgetID)));
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, 0);
        views.setOnClickPendingIntent(R.id.widget, pendingIntent);
        
        return views;
    }
    
    static Bitmap GetAnalogWidgetBitmap(Context context, int widgetID)
    {
    	Calendar date = Calendar.getInstance();
        
        MMCWPreferences preferences = new MMCWPreferences(context, widgetID);
        int clockStyle = preferences.GetClockStyle();
        
        int dialID;
        int hourID;
        int hourNightID;
        int minuteID;

        if(clockStyle == MMCW.ClockStyle._CLOCK_TOWER.ordinal())
        {
            dialID = R.drawable.clock_town_3ds_hub;
            hourID = R.drawable.clock_town_3ds_hour_day;
            hourNightID = R.drawable.clock_town_3ds_hour_night;
            minuteID = R.drawable.clock_town_3ds_minute;   
        }            
        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWER_N64.ordinal())
        {
                dialID = R.drawable.n64_town_clock_dial;
                hourID = R.drawable.n64_town_clock_hour;
                hourNightID = R.drawable.n64_town_clock_hour_night;
                minuteID = R.drawable.n64_town_clock_minute;
        }
        else if(clockStyle == MMCW.ClockStyle._TIME_TRAVEL.ordinal())
        {
            dialID = R.drawable.time_travel_clock_dial;
            hourNightID = hourID = R.drawable.time_travel_clock_hour;   //it has to load it every minute regardless, so it isn't inefficient
            minuteID = R.drawable.time_travel_clock_minute;
        }
        else if(clockStyle == MMCW.ClockStyle._TIME_TRAVEL_N64.ordinal())
        {
            dialID = R.drawable.n64_time_travel_clock_dial;
            hourNightID = hourID = R.drawable.n64_time_travel_clock_hour;
            minuteID = R.drawable.n64_time_travel_clock_minute;
        }
        else if(clockStyle == MMCW.ClockStyle._TWILI.ordinal())
        {
            dialID = R.drawable.twili_hub;
            hourID = R.drawable.twili_hour;
            hourNightID = R.drawable.twili_hour_night;
            minuteID = R.drawable.twili_minute;
        }
/*        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWN_INDOORS.ordinal())
        {
            dialID = R.drawable.;
            hourNightID = hourID = R.drawable.;
            minuteID = R.drawable.;
        }
        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWN_INDOORS_N64.ordinal())
        {
            dialID = R.drawable.;
            hourNightID = hourID = R.drawable.;
            minuteID = R.drawable.;
        }*/
        else if(clockStyle == MMCW.ClockStyle._SPENCER.ordinal())
        {
            dialID = R.drawable.spencer_hub;
            hourNightID = R.drawable.spencer_hour_night;
            hourID = R.drawable.spencer_hour;
            minuteID = R.drawable.spencer_minute;
        }
        else
        {
        	dialID = hourID = hourNightID = minuteID = 0;
        	Toast.makeText(context, "UNKNOWN CLOCK STYLE!!", Toast.LENGTH_LONG).show();
        	Log.d(MMCW.LogTag(), "UNKNOWN CLOCK STYLE!!");
        }
        
        Bitmap dial = BitmapFactory.decodeResource(context.getResources(), dialID);                //the dial (doesn't move)
        Bitmap hourRing;        //the hour (inner face)
        
        if( Utils.IsDay(date, context, widgetID) )        //if the current hour is between X AM and X PM
        {
            hourRing = BitmapFactory.decodeResource(context.getResources(), hourID);
        }
        else
        {
            hourRing = BitmapFactory.decodeResource(context.getResources(), hourNightID);
        }
        
        Bitmap minuteRing = BitmapFactory.decodeResource(context.getResources(), minuteID);        //draw the minute (outer ring)
        
        /**************
         * rotating the bitmaps involves finding the appropriate angle based on time,
         * and then using a matrix to apply that rotation to the bitmap.
         **************/
        //get the degrees of rotation
        int minute = date.get(Calendar.MINUTE);
        int hour = date.get(Calendar.HOUR);
        
        int minuteDegree = minute * 360/60;
        int hourDegree = hour * 360/12;
        
        //get the rotation matrices
        //angle to be rotated, about the center
        Matrix minuteMatrix = new Matrix();
        Matrix hourMatrix = new Matrix();
        minuteMatrix.postRotate(minuteDegree);
        hourMatrix.postRotate(hourDegree);

        //rotate the bitmaps
        Bitmap hourRingRotated = Bitmap.createBitmap(hourRing, 0, 0, hourRing.getWidth(), hourRing.getHeight(), hourMatrix, true);
        Bitmap minuteRingRotated = Bitmap.createBitmap(minuteRing, 0, 0, minuteRing.getWidth(), minuteRing.getHeight(), minuteMatrix, true);
        
        int width = dial.getWidth();
        int height = dial.getHeight();
        Bitmap.Config config = dial.getConfig();
        if(config == null)
        {
            config = Bitmap.Config.ARGB_8888;
        }
        
        Bitmap widgetBitmap = Bitmap.createBitmap(width, height, config);
        
        //a canvas is just what it sounds like; all the art goes on it
        Canvas canvas = new Canvas(widgetBitmap);
        
        Paint paint = new Paint();      //sorta a fill color; here we just need it for the drawBitmap() function

//      paint.setColor(Color.BLACK);
//      paint.setTextSize(10);
//      canvas.drawText("this is a test", 0, 0, paint);
        
        //add the three parts to the canvas
        //this averages the new size, which grew if it rotated any
        int newHourX = (hourRingRotated.getWidth()-hourRing.getWidth()) / -2,
            newHourY = (hourRingRotated.getHeight()-hourRing.getHeight())/ -2,
            newMinuteX = (minuteRingRotated.getWidth()-minuteRing.getWidth())/ -2,
            newMinuteY = (minuteRingRotated.getHeight()-minuteRing.getHeight())/ -2;
                
        canvas.drawBitmap(hourRingRotated, newHourX, newHourY, paint);
        canvas.drawBitmap(dial, 0, 0, paint);
        canvas.drawBitmap(minuteRingRotated, newMinuteX, newMinuteY, paint);
        
        return widgetBitmap;
    }

    protected Class<?> GetWidgetProviderClass()
    {
        return MajorasMaskRoundClockWidgetProvider.class;
    }

}











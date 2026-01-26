package com.lysolpionex.MajorasMaskClockWidget.HudWidget;

import java.io.File;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetProvider;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.location.Location;
import android.net.Uri;
import android.util.Log;
import android.widget.RemoteViews;

import net.sourceforge.zmanim.AstronomicalCalendar;
import net.sourceforge.zmanim.util.GeoLocation;

public class MajorasMaskHudClockWidgetProvider extends MajorasMaskClockWidgetProvider
{
    public RemoteViews BuildRemoteViews(Context context, int widgetID)
    {
        Bitmap widgetBitmap = GetHUDWidgetBitmap(context, widgetID);

        RemoteViews views = new RemoteViews(context.getPackageName(),
                R.layout.hud_widget);
        views.setImageViewBitmap(R.id.hud_widget_imageview, widgetBitmap);

        // make this view clickable
        Intent intent = new Intent(context, MajorasMaskClockWidgetConfig.class);
        intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetID);
        intent.setData(Uri.withAppendedPath(Uri.parse("abc" + "://widget/id/"),
                String.valueOf(widgetID)));
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0,
                intent, 0);
        views.setOnClickPendingIntent(R.id.hud_widget, pendingIntent);

        return views;
    }

    static Bitmap GetHUDWidgetBitmap(Context context, int widgetID) {
        Calendar date = Calendar.getInstance();

        MMCWPreferences preferences = new MMCWPreferences(context, widgetID);

        int faceID = R.drawable.hud_clock_face;
        int diamondID = R.drawable.hud_clock_diamond;
        int sunAndMoonID = R.drawable.hud_clock_sun_and_moon;
        int hourOfDayID = GetHourOfDayBitmapID(date);
        int minuteSunID = R.drawable.hud_clock_minute_sun;

        Bitmap faceBitmap = BitmapFactory.decodeResource(context.getResources(), faceID);
        Bitmap diamondBitmap = BitmapFactory.decodeResource(context.getResources(), diamondID);
        Bitmap sunAndMoonBitmap = BitmapFactory.decodeResource(context.getResources(), sunAndMoonID);
        Bitmap hourOfDayBitmap = BitmapFactory.decodeResource(context.getResources(), hourOfDayID);
        Bitmap minuteSunBitmap = BitmapFactory.decodeResource(context.getResources(), minuteSunID);

        sunAndMoonBitmap = Utils.CombineBitmaps(sunAndMoonBitmap, hourOfDayBitmap);     // now they will rotate together

        /**************
         * rotating the bitmaps involves finding the appropriate angle based on
         * time, and then using a matrix to apply that rotation to the bitmap.
         **************/
        // rotation is determined by the hours and minutes (it's a clock, after
        // all)
        int minutes = date.get(Calendar.MINUTE);
        int hours = date.get(Calendar.HOUR_OF_DAY);

        // ***rotate the sun/moon graphic***
        // however many degrees the hours rotate + the fraction of an hour that
        // minutes rotate gives the total rotation
        float degreesToRotate = (hours * MMCW.HUD_DEGREES_FOR_HOUR) + (minutes * MMCW.HUD_DEGREES_FOR_MINUTE);
        Bitmap sunAndMoonRotated = Utils.RotateBitmap(sunAndMoonBitmap, degreesToRotate); // rotate sun/moon graphic

        // ***rotate the minute-sun graphic***
        degreesToRotate = minutes * MMCW.HUD_DEGREES_FOR_SUN_MINUTE; // one full
                                                                     // rotation
                                                                     // per hour
        Bitmap minuteSunRotated = Utils.RotateBitmap(minuteSunBitmap, degreesToRotate);

        int width = faceBitmap.getWidth();
        int height = faceBitmap.getHeight();
        Bitmap.Config config = faceBitmap.getConfig();
        if (config == null)
        {
            config = Bitmap.Config.ARGB_8888; // some versions of Android don't
                                              // supply the config. fuzzy about
                                              // the details...
        }

        Bitmap widgetBitmap = Bitmap.createBitmap(width, height, config);

        // a canvas is just what it sounds like; all the art goes on it
        Canvas canvas = new Canvas(widgetBitmap);

        Paint paint = new Paint(); // sorta a fill color; here we just need it
                                   // for the drawBitmap() function

        int diamondColor = GetDiamondColor(preferences, date);
        Paint filterPaint = new Paint(diamondColor); // for changing the diamond
                                                     // color
        ColorFilter colorFilter = new LightingColorFilter(diamondColor, 1);
        filterPaint.setColorFilter(colorFilter);

        // add the three parts to the canvas
        // this averages the new size, which grew if it rotated any
        int sunAndMoonX = (sunAndMoonRotated.getWidth() - sunAndMoonBitmap.getWidth()) / -2;
        int sunAndMoonY = (sunAndMoonRotated.getHeight() - sunAndMoonBitmap.getHeight()) / -2;

        double sunMoonHeightProportion = 0.0935;
        int minuteSunX = (minuteSunRotated.getWidth() - minuteSunBitmap.getWidth()) / -2;
        int minuteSunY = ((minuteSunRotated.getHeight() - minuteSunBitmap.getHeight()) / -2) - (int) (minuteSunBitmap.getHeight() * sunMoonHeightProportion);

        canvas.drawBitmap(faceBitmap, 0, 0, paint);
        canvas.drawBitmap(diamondBitmap, 0, 0, filterPaint);

        canvas.drawBitmap(sunAndMoonRotated, sunAndMoonX, sunAndMoonY, paint);
        canvas.drawBitmap(minuteSunRotated, minuteSunX, minuteSunY, paint);

        //write the date on the diamond
/*        int fontIndex = preferences.GetDiamondDateFont();
        if(fontIndex != 0)
        {
            String fontName = GetDateFontFilename(context, fontIndex);

            paint.setTypeface(Typeface.SANS_SERIF);
            paint.setColor(0xAA000000);
            paint.setTextSize(context.getResources().getDimensionPixelSize(R.dimen.hud_font_size));

            Rect textRect = new Rect();
            String dateText = DateText(context, date);
            paint.getTextBounds(dateText, 0, dateText.length(), textRect);
            int x = (canvas.getWidth() - textRect.width()) / 2;
            int y = ((canvas.getHeight() - textRect.height()) / 2) * 960/1000;

            canvas.drawText(dateText, x, y, paint);
        }
*/
        double heightProportion = 0.5888;

        return Bitmap.createBitmap(widgetBitmap, 0, 0, widgetBitmap.getWidth(), (int) (widgetBitmap.getHeight() * heightProportion));
    }

    private static String DateText(Context context, Calendar calendar)
    {
        int date = calendar.get(Calendar.DATE);
        Resources resources = context.getResources();
        String[] dateTextArray = resources.getStringArray(R.array.date_text_array);
        if(dateTextArray.length <= 0 || date > dateTextArray.length || date < 1)
        {
            return "";
        }
        
        return dateTextArray[date - 1];          //array starts on 0, but date starts on 1
    }

    private static String GetDateFontFilename(Context context, int fontIndex)
    {
        Resources resources = context.getResources();
        String[] dateFontArray = resources.getStringArray(R.array.diamond_date_font_array);
        if(dateFontArray.length <= 0 || fontIndex > dateFontArray.length || fontIndex < 1)
        {
            return "";
        }

        return "fonts/" + dateFontArray[fontIndex] + ".otf";
    }
    
    private static int GetDiamondColor(MMCWPreferences preferences, Calendar date) {
        String green = "#82FD82";
        String blue = "#71C0FF";
        String white = "#ffffff";
        String colorString;
        if (preferences.GetDiamondColor() == MMCW.DiamondColor.SWITCH_DIAMOND_WITH_DATE
                .ordinal()) {
            if (date.get(Calendar.DATE) % 2 == 0) {
                colorString = blue;
            } else {
                colorString = green;
            }
        } else {
            if (preferences.GetDiamondColor() == MMCW.DiamondColor.CUSTOM
                    .ordinal()) {
                colorString = String.format("#%06X",
                        (0xFFFFFF & preferences.GetDiamondCustomColor()));
            } else if (preferences.GetDiamondColor() == MMCW.DiamondColor.BLUE_DIAMOND
                    .ordinal()) {
                colorString = blue;
            } else if (preferences.GetDiamondColor() == MMCW.DiamondColor.DEBUG_DIAMOND
                    .ordinal()) {
                colorString = white;
            } else // want default to be green diamond
            {
                colorString = green;
            }
        }

        return Color.parseColor(colorString);
    }

    private static int GetHourOfDayBitmapID(Calendar date) {
        switch (date.get(Calendar.HOUR)) {
        case 13:
        case 1:
            return R.drawable.hud_clock_hour_1;
        case 14:
        case 2:
            return R.drawable.hud_clock_hour_2;
        case 15:
        case 3:
            return R.drawable.hud_clock_hour_3;
        case 16:
        case 4:
            return R.drawable.hud_clock_hour_4;
        case 17:
        case 5:
            return R.drawable.hud_clock_hour_5;
        case 18:
        case 6:
            return R.drawable.hud_clock_hour_6;
        case 19:
        case 7:
            return R.drawable.hud_clock_hour_7;
        case 20:
        case 8:
            return R.drawable.hud_clock_hour_8;
        case 21:
        case 9:
            return R.drawable.hud_clock_hour_9;
        case 22:
        case 10:
            return R.drawable.hud_clock_hour_10;
        case 23:
        case 11:
            return R.drawable.hud_clock_hour_11;
        case 0:
        case 12:
        default:
            return R.drawable.hud_clock_hour_12;
        }
    }

    public void onEnabled(Context context)
    {
        Log.d(MMCW.LogTag(), "Hud Enabled");
        super.onEnabled(context);
    }

    public void onDisabled(Context context)
    {
        Log.d(MMCW.LogTag(), "Hud Disabled");
        super.onDisabled(context);
    }

    @Override
    protected Class<?> GetWidgetProviderClass() {
        return MajorasMaskHudClockWidgetProvider.class;
    }

    @Override
    protected Class<?> GetBroadcastReceiverClass()
    {
        return com.lysolpionex.MajorasMaskClockWidget.HudWidget.AlarmManagerBroadcastReceiver.class;
    }

}

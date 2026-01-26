package com.lysolpionex.MajorasMaskClockWidget.common;

import android.content.res.Resources;

import android.util.Log;

import com.lysolpionex.MajorasMaskClockWidget.R;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Created by Administrator on 007 07.12.2015.
 */
public class SilentTime
{
    public SilentTime()
    {
        m_Sunday = false;
        m_Monday = false;
        m_Tuesday = false;
        m_Wednesday = false;
        m_Thursday = false;
        m_Friday = false;
        m_Saturday = false;

        m_StartHour = 0;
        m_StartMinute = 0;
        m_EndHour = 0;
        m_EndMinute = 0;

        m_VibrationEnabled = true;
    }

    public SilentTime(boolean sunday, boolean monday, boolean tuesday, boolean wednesday, boolean thursday, boolean friday, boolean saturday,
                      int startHour, int startMinute, int endHour, int endMinute,
                      boolean vibrationEnabled)
    {
        m_Sunday = sunday;
        m_Monday = monday;
        m_Tuesday = tuesday;
        m_Wednesday = wednesday;
        m_Thursday = thursday;
        m_Friday = friday;
        m_Saturday = saturday;

        m_StartHour = startHour;
        m_StartMinute = startMinute;
        m_EndHour = endHour;
        m_EndMinute = endMinute;

        m_VibrationEnabled = vibrationEnabled;
    }

    public SilentTime(String silentTimeString)
    {
        try
        {
            XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
            parser.setInput(new StringReader(silentTimeString));

            int eventType = parser.getEventType();
            while(eventType != XmlPullParser.END_DOCUMENT)
            {
                switch(eventType)
                {
                    case XmlPullParser.START_DOCUMENT:
                    {
                    }
                    case XmlPullParser.END_DOCUMENT:
                    {
                    }
                    case XmlPullParser.START_TAG:
                    {
                        String tag = parser.getName();
                        if(tag != null && !tag.equalsIgnoreCase(SilentTimeTag))     //keep reading in start tags till we come to something relevant
                        {
                            while (eventType != XmlPullParser.TEXT && eventType != XmlPullParser.END_TAG && eventType != XmlPullParser.END_DOCUMENT)
                            {
                                eventType = parser.next();
                            }

                            if (eventType == XmlPullParser.END_TAG)
                            {
                                Log.d(MMCW.LogTag(), "Parsed an empty start/end tag pair (" + tag + ")!");
                            }
                            else if (eventType == XmlPullParser.END_DOCUMENT)
                            {
                                Log.d(MMCW.LogTag(), "Reached end of XML in the middle of a tag (" + tag + ")!");
                            }
                            else
                            {
                                String text = parser.getText();

                                //booleans
                                if (tag.equalsIgnoreCase(EnabledTag))
                                {
                                    m_Enabled = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(SundayTag))
                                {
                                    m_Sunday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(MondayTag))
                                {
                                    m_Monday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(TuesdayTag))
                                {
                                    m_Tuesday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(WednesdayTag))
                                {
                                    m_Wednesday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(ThursdayTag))
                                {
                                    m_Thursday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(FridayTag))
                                {
                                    m_Friday = text.equalsIgnoreCase("true");
                                }
                                else if (tag.equalsIgnoreCase(SaturdayTag))
                                {
                                    m_Saturday = text.equalsIgnoreCase("true");
                                }

                                else if (tag.equalsIgnoreCase(VibrationEnabledTag))
                                {
                                    m_VibrationEnabled = text.equalsIgnoreCase("true");
                                }

                                //ints
                                if (tag.equalsIgnoreCase(StartHourTag))
                                {
                                    m_StartHour = Integer.parseInt(text);
                                }
                                else if (tag.equalsIgnoreCase(StartMinuteTag))
                                {
                                    m_StartMinute = Integer.parseInt(text);
                                }
                                else if (tag.equalsIgnoreCase(EndHourTag))
                                {
                                    m_EndHour = Integer.parseInt(text);
                                }
                                else if (tag.equalsIgnoreCase(EndMinuteTag))
                                {
                                    m_EndMinute = Integer.parseInt(text);
                                }
                            }
                        }
                    }
                }

                eventType = parser.next();
            }
        }
        catch (XmlPullParserException xmlPullParserException)
        {
            Log.e(MMCW.LogTag(), "XmlPullParserException when reading SilentTimes!");
            xmlPullParserException.printStackTrace();
        }
        catch (IOException ioException)
        {
            Log.e(MMCW.LogTag(), "IOException when reading SilentTimes!");
            ioException.printStackTrace();
        }
    }

    /**
     * Splits the unparsed SilentTimes string into an array of individual SilentTime strings.
     * @param unparsedSilentTimesString
     * @return the string containing the remaining unparsed SilentTimes
     */
    public static ArrayList<SilentTime> ParseSilentTimes(String unparsedSilentTimesString)
    {
        //just does a simple string split
        String[] silentTimeStrings = unparsedSilentTimesString.split("(?=" + MakeStartTag(SilentTimeTag) + ")"); //the "?=" makes it look ahead so it doesn't remove it, might be safe in removing it, but we'd need to remove the end as well...

        ArrayList<SilentTime> silentTimes = new ArrayList<SilentTime>();

        for (String silentTimeString : silentTimeStrings)
        {
            if(silentTimeString.length() > 0)
            {
                silentTimes.add(new SilentTime(silentTimeString));
            }
        }

        return silentTimes;
    }

    public boolean OccursDuringAndCannotVibrate(Calendar calendar)
    {
        return !m_VibrationEnabled && OccursDuring(calendar);       //it cannot vibrate during this time, and this time is now
    }

    public boolean OccursDuring(Calendar calendar)
    {
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int currentMinute = calendar.get(Calendar.MINUTE);
        int currentDay = calendar.get(Calendar.DAY_OF_WEEK);

        if (Utils.TimeIsBefore(m_StartHour, m_StartMinute, m_EndHour, m_EndMinute))     //start is before end (i.e. time range is on a single day
        {
            return SilentOnThisDay(currentDay) &&
                   Utils.TimeIsBetween(currentHour, currentMinute, m_StartHour, m_StartMinute, m_EndHour, m_EndMinute);
        }
        else     //end is before start going into the next day.  if they are the same time, then the entire 24-hour period is silenced
        {
            return (SilentOnThisDay(currentDay) &&
                    Utils.TimeIsBetween(currentHour, currentMinute, m_StartHour, m_StartMinute, 23, 59))
                   ||
                   (SilentOnThisDay(currentDay + 6) &&      //make it yesterday without giving a negative number
                    Utils.TimeIsBetween(currentHour, currentMinute, 0, 0, m_EndHour, m_EndMinute));
        }
    }

    private boolean SilentOnThisDay(int dayOfWeek)
    {
        dayOfWeek = (dayOfWeek % 7);        //e.g. 10 is 3 days beyond 7 (Saturday), or Tuesday.  10 % 7 is 3, which is TUESDAY's value

        if(dayOfWeek == 0)
        {
            dayOfWeek = 7;
        }

        switch(dayOfWeek)
        {
            case Calendar.SUNDAY:
                return m_Sunday;
            case Calendar.MONDAY:
                return m_Monday;
            case Calendar.TUESDAY:
                return m_Tuesday;
            case Calendar.WEDNESDAY:
                return m_Wednesday;
            case Calendar.THURSDAY:
                return m_Thursday;
            case Calendar.FRIDAY:
                return m_Friday;
            case Calendar.SATURDAY:
                return m_Saturday;
        }

        Log.e(MMCW.LogTag(), "In SilentOnThisDay(): Invalid day of week (" + dayOfWeek + ")!");
        return false;
    }

    public String toXML()
    {
        String result = "";

        result += MakeStartTag(SilentTimeTag);

        if(m_Enabled) { result += MakeTagAndValue(EnabledTag, "true"); }

        if(m_Sunday) { result += MakeTagAndValue(SundayTag, "true"); }
        if(m_Monday) { result += MakeTagAndValue(MondayTag, "true"); }
        if(m_Tuesday) { result += MakeTagAndValue(TuesdayTag, "true"); }
        if(m_Wednesday) { result += MakeTagAndValue(WednesdayTag, "true"); }
        if(m_Thursday) { result += MakeTagAndValue(ThursdayTag, "true"); }
        if(m_Friday) { result += MakeTagAndValue(FridayTag, "true"); }
        if(m_Saturday) { result += MakeTagAndValue(SaturdayTag, "true"); }

        result += MakeTagAndValue(StartHourTag, String.valueOf(m_StartHour));
        result += MakeTagAndValue(StartMinuteTag, String.valueOf(m_StartMinute));
        result += MakeTagAndValue(EndHourTag, String.valueOf(m_EndHour));
        result += MakeTagAndValue(EndMinuteTag, String.valueOf(m_EndMinute));

        if(m_VibrationEnabled) { result += MakeTagAndValue(VibrationEnabledTag, "true"); }

        result += MakeEndTag(SilentTimeTag);

        return result;
    }

    public String HumanReadableString(Resources resources)
    {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Calendar startCal = Calendar.getInstance();
        startCal.set(Calendar.HOUR_OF_DAY, m_StartHour);
        startCal.set(Calendar.MINUTE, m_StartMinute);
        Calendar endCal = Calendar.getInstance();
        endCal.set(Calendar.HOUR_OF_DAY, m_EndHour);
        endCal.set(Calendar.MINUTE, m_EndMinute);

        Date startTime = startCal.getTime();
        Date endTime = endCal.getTime();

        String humanReadable = ( simpleDateFormat.format(startTime) +     //12:45
                                 "-" +                                                                   //     -
                                 simpleDateFormat.format(endTime) +         //      17:15
                                 (m_VibrationEnabled ? "" : "\t" +resources.getString(R.string.no_vibration)) +
                                 "\n" );

        if(m_Sunday) { humanReadable +=  (resources.getString(R.string.sunday_silent) + " "); }
        if(m_Monday) { humanReadable += (resources.getString(R.string.monday_silent) + " "); }
        if(m_Tuesday) { humanReadable += (resources.getString(R.string.tuesday_silent) + " "); }
        if(m_Wednesday) { humanReadable += (resources.getString(R.string.wednesday_silent) + " "); }
        if(m_Thursday) { humanReadable += (resources.getString(R.string.thursday_silent) + " "); }
        if(m_Friday) { humanReadable += (resources.getString(R.string.friday_silent) + " "); }
        if(m_Saturday) { humanReadable += (resources.getString(R.string.saturday_silent) + " "); }

        return humanReadable;
    }

    private static String MakeTagAndValue(String tag, String value)
    {
        return MakeStartTag(tag) + value + MakeEndTag(tag);
    }

    private static String MakeStartTag(String tag)
    {
        return MakeTag(tag, false);
    }

    private static String MakeEndTag(String tag)
    {
        return MakeTag(tag, true);
    }

    private static String MakeTag(String tag, boolean isEndTag)
    {
        return (isEndTag ? "</" : "<") + tag + ">";
    }

    public boolean IsSunday() { return m_Sunday; }
    public boolean IsMonday() { return m_Monday; }
    public boolean IsTuesday() { return m_Tuesday; }
    public boolean IsWednesday() { return m_Wednesday; }
    public boolean IsThursday() { return m_Thursday; }
    public boolean IsFriday() { return m_Friday; }
    public boolean IsSaturday() { return m_Saturday; }

    public int StartHour() { return m_StartHour; }
    public int StartMinute() { return m_StartMinute; }
    public int EndHour() { return m_EndHour; }
    public int EndMinute() { return m_EndMinute; }

    public boolean IsVibration() { return m_VibrationEnabled; }

    private boolean m_Enabled;

    private boolean m_Sunday;
    private boolean m_Monday;
    private boolean m_Tuesday;
    private boolean m_Wednesday;
    private boolean m_Thursday;
    private boolean m_Friday;
    private boolean m_Saturday;

    private int m_StartHour;
    private int m_StartMinute;
    private int m_EndHour;
    private int m_EndMinute;

    private boolean m_VibrationEnabled;

    public static final String SilentTimeTag = "silentTime";

    public static final String EnabledTag = "enabled";

    public static final String SundayTag = "sunday";
    public static final String MondayTag = "monday";
    public static final String TuesdayTag = "tuesday";
    public static final String WednesdayTag = "wednesday";
    public static final String ThursdayTag = "thursday";
    public static final String FridayTag = "friday";
    public static final String SaturdayTag = "saturday";

    public static final String StartHourTag = "startHour";
    public static final String StartMinuteTag = "startMinute";
    public static final String EndHourTag = "endHour";
    public static final String EndMinuteTag = "endMinute";

    public static final String VibrationEnabledTag = "vibrationEnabled";
}

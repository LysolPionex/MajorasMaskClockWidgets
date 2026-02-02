package com.lysolpionex.MajorasMaskClockWidget.common;


import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;


/*******************************************************************
 * When adding a new preference to this class, be sure to add:
 * - a private string followed by _key
 * - a getter
 * - a setter
 * - a line in the constructor that assigns the value to the member
 *   variable using the setter.
 *******************************************************************/

public class MMCWPreferences extends Activity 
{
    private Context m_context;
    @SuppressWarnings("unused")
    private int mAppWidgetID;
    
    //keys for the preferences' reading and writing
    private String m_widgetType_key                    = "WidgetType";
    
    private String m_useN64Graphics_key             = "UseN64Graphics";
    private String m_clockStyle_key                 = "ClockStyle";
    private String m_diamondDateFont_key            = "DiamondDateFont";
    private String m_diamondColor_key               = "DiamondColor";
    private String m_diamondCustomColor_key         = "DiamondCustomColor";

    private String m_useLocalDawnDuskTime           = "UseLocalDawnDuskTime";

    private String m_dawnHour_key                   = "DawnHour";
    private String m_dawnMinute_key                 = "DawnMinute";
    private String m_duskHour_key                   = "DuskHour";
    private String m_duskMinute_key                 = "DuskMinute";

    private String m_localDawnHour_key              = "LocalDawnHour";
    private String m_localDawnMinute_key            = "LocalDawnMinute";
    private String m_localDuskHour_key              = "LocalDuskHour";
    private String m_localDuskMinute_key            = "LocalDuskMinute";

    private String m_playSounds_key                 = "PlaySounds";
    private String m_volume_key                     = "Volume";
    private String m_playDawnSound_key              = "PlayDawnSound";      //deprecated
    private String m_playDuskSound_key              = "PlayDuskSound";      //deprecated
    private String m_playBellToll_key               = "PlayBellToll";
    private String m_dawnSound_key                  = "DawnSound";          //using a range of options for the dawn/dusk sounds now, replacing the boolean to simply play or not
    private String m_duskSound_key                  = "DuskSound";
    
    private String m_playKerchunkSound_key          = "PlayKerchunkSound";
    private String m_kerchunkFrequency_key          = "KerchunkFrequency";
    
    private String m_enableKerchunkVibration_key    = "EnableKerchunkVibration";
    private String m_kerchunkVibrationStrength_key  = "KerchunkVibrationStrength";
    private String m_kerchunkVibrationFrequency_key = "KerchunkVibrationFrequency";

    private String m_silentTimes_key                = "SilentTimes";
    
    private String m_widgetSetup_key                = "WidgetSetup";
    static private String m_adsHidden_key           = "AdsHidden";
    private String m_billingSetupOK                 = "BillingSetupOK";

    private String m_PreferencesVersion_key         = "PreferencesVersion";
    
    private SharedPreferences m_preferences;
    private SharedPreferences m_commonPreferences;
    private SharedPreferences.Editor m_editor;
    private SharedPreferences.Editor m_commonEditor;

    public MMCWPreferences(Context context, int appWidgetID)
    {
        Log.d(MMCW.LogTag(), "opening preferences " + MMCW.PrefsFileName() + appWidgetID, new Exception("Preferences stack trace"));
        //read in all the user preferences
        m_preferences = context.getSharedPreferences(MMCW.PrefsFileName() + appWidgetID, MODE_PRIVATE);
        m_commonPreferences = context.getSharedPreferences(MMCW.PrefsFileName() + DEFAULT_PREFERENCES_SUFFIX, MODE_PRIVATE);

        mAppWidgetID = appWidgetID;
        m_editor = m_preferences.edit();
        m_commonEditor = m_commonPreferences.edit();
        m_context = context;
        
        Normalize();
    }
    public MMCWPreferences(Context context)
    {
        m_preferences = context.getSharedPreferences(MMCW.PrefsFileName() + DEFAULT_PREFERENCES_SUFFIX, MODE_PRIVATE);
        m_commonPreferences = context.getSharedPreferences(MMCW.PrefsFileName() + DEFAULT_PREFERENCES_SUFFIX, MODE_PRIVATE);
        m_editor = m_preferences.edit();
        m_commonEditor = m_commonPreferences.edit();
        m_context = context;
    }
    public MMCWPreferences(Context context, int appWidgetID, MMCWPreferences source)
    {        
        m_preferences = context.getSharedPreferences(MMCW.PrefsFileName() + appWidgetID, MODE_PRIVATE);
        m_commonPreferences = context.getSharedPreferences(MMCW.PrefsFileName() + DEFAULT_PREFERENCES_SUFFIX, MODE_PRIVATE);
        mAppWidgetID = appWidgetID;
        m_editor = m_preferences.edit();
        m_commonEditor = m_commonPreferences.edit();
        m_context = context;
        
        SetUseN64Graphics(source.GetUseN64Graphics());
        SetClockStyle(source.GetClockStyle());
        SetDiamondDateFont(source.GetDiamondDateFont());
        SetDiamondColor(source.GetDiamondColor());
        SetDiamondCustomColor(source.GetDiamondCustomColor());
        
        SetDawnHour(source.GetDawnHour());
        SetDawnMinute(source.GetDawnMinute());
        SetDuskHour(source.GetDuskHour());
        SetDuskMinute(source.GetDuskMinute());
        
        SetPlaySounds(source.GetPlaySounds());
        SetPlayDawnSound(source.GetPlayDawnSound());
        SetPlayDuskSound(source.GetPlayDuskSound());
        SetDawnSound(source.GetDawnSound());
        SetDuskSound(source.GetDuskSound());
        
        SetPlayKerchunkSound(source.GetPlayKerchunkSound());
        SetKerchunkFrequencyIndex(source.GetKerchunkFrequencyIndex());
        
        SetEnableKerchunkVibration(source.GetEnableKerchunkVibration());
        SetKerchunkVibrationFrequencyIndex(source.GetKerchunkVibrationFrequencyIndex());
        SetKerchunkVibrationStrength(source.GetKerchunkVibrationStrength());
    }
    
    //called in the constructor to avoid any possibility of the old data being used
    private void Normalize()
    {
        UpgradePreferences0to1();
    }
    
    /***********************************************************************
     *                               Getters
     * The general structure is if the preferences were set up, then it will
     * return the value from the preferences.  If the preferences were not
     * set up, then it returns default values.
     ***********************************************************************/
    public int GetWidgetType()
    {
        int type = m_preferences.getInt(m_widgetType_key, DEFAULT_WIDGET_TYPE_INDEX);
        return type;
    }
    
    public boolean GetUseN64Graphics()
    {
        return m_preferences.getBoolean(m_useN64Graphics_key, DEFAULT_USE_N64_GRAPHICS);
    }

    public int GetClockStyle()
    {
        return m_preferences.getInt(m_clockStyle_key, DEFAULT_CLOCK_STYLE_INDEX);
    }
    
    public int GetDiamondDateFont()
    {
        return  m_preferences.getInt(m_diamondDateFont_key, DEFAULT_DIAMOND_DATE_FONT_INDEX);
    }

    public int GetDiamondColor()
    {
        return m_preferences.getInt(m_diamondColor_key, DEFAULT_DIAMOND_COLOR_INDEX);
    }
    
    public int GetDiamondCustomColor()
    {
        return m_preferences.getInt(m_diamondCustomColor_key, DEFAULT_DIAMOND_CUSTOM_COLOR);
    }

    public boolean GetUseLocalDawnDuskTime()
    {
        return m_commonPreferences.getBoolean(m_useLocalDawnDuskTime, DEFAULT_USE_LOCAL_DAWN_DUSK_TIME);
    }
    
    public int GetDawnHour()
    {
        return GetDawnHour(true);
    }

    public int GetDawnHour(boolean useLocalTime)
    {
        if(useLocalTime && GetUseLocalDawnDuskTime())
        {
            return m_commonPreferences.getInt(m_localDawnHour_key, DEFAULT_DAWN_HOUR);
        }
        return m_preferences.getInt(m_dawnHour_key, DEFAULT_DAWN_HOUR); //6:00 AM/PM by default
    }

    public int GetDawnMinute()
    {
        return GetDawnMinute(true);
    }

    public int GetDawnMinute(boolean useLocalTime)
    {
        if(useLocalTime && GetUseLocalDawnDuskTime())
        {
            return m_commonPreferences.getInt(m_localDawnMinute_key, DEFAULT_DAWN_MINUTE);
        }
        return m_preferences.getInt(m_dawnMinute_key, DEFAULT_DAWN_MINUTE);   //6:00 AM/PM by default
    }

    public int GetDuskHour()
    {
        return GetDuskHour(true);
    }

    public int GetDuskHour(boolean useLocalTime)
    {
        if(useLocalTime && GetUseLocalDawnDuskTime())
        {
            return m_commonPreferences.getInt(m_localDuskHour_key, DEFAULT_DUSK_HOUR);
        }
        return m_preferences.getInt(m_duskHour_key, DEFAULT_DUSK_HOUR); //6:00 AM/PM by default
    }

    public int GetDuskMinute()
    {
        return GetDuskMinute(true);
    }

    public int GetDuskMinute(boolean useLocalTime)
    {
        if(useLocalTime && GetUseLocalDawnDuskTime())
        {
            return m_commonPreferences.getInt(m_localDuskMinute_key, DEFAULT_DUSK_MINUTE);
        }
        return m_preferences.getInt(m_duskMinute_key, DEFAULT_DUSK_MINUTE);   //6:00 AM/PM by default
    }

    public int GetLocalDawnHour()
    {
        return m_commonPreferences.getInt(m_localDawnHour_key, DEFAULT_DAWN_HOUR);
    }

    public int GetLocalDawnMinute()
    {
        return m_commonPreferences.getInt(m_localDawnMinute_key, DEFAULT_DAWN_MINUTE);
    }

    public int GetLocalDuskHour()
    {
        return m_commonPreferences.getInt(m_localDuskHour_key, DEFAULT_DUSK_HOUR);
    }

    public int GetLocalDuskMinute()
    {
        return m_commonPreferences.getInt(m_localDuskMinute_key, DEFAULT_DUSK_MINUTE);
    }

    public boolean GetPlaySounds()
    {
        return m_preferences.getBoolean(m_playSounds_key, DEFAULT_PLAY_SOUNDS);
    }

    public float GetVolume()
    {
        return m_commonPreferences.getFloat(m_volume_key, DEFAULT_VOLUME);
    }

    public int GetDawnSound()
    {
        return m_preferences.getInt(m_dawnSound_key, DEFAULT_DAWN_SOUND);
    }

    public int GetDuskSound()
    {
        return m_preferences.getInt(m_duskSound_key, DEFAULT_DUSK_SOUND);
    }

    //deprecated
    public boolean GetPlayDawnSound()
    {
        return m_preferences.getBoolean(m_playDawnSound_key, DEFAULT_PLAY_DAWN);
    }
    
    //deprecated
    public boolean GetPlayDuskSound()
    {
        return m_preferences.getBoolean(m_playDuskSound_key, DEFAULT_PLAY_DUSK);
    }
    
    public boolean GetPlayBellToll()
    {
        return m_preferences.getBoolean(m_playBellToll_key, DEFAULT_PLAY_BELL_TOLL);
    }
    
    public boolean GetPlayKerchunkSound()
    {
        return m_preferences.getBoolean(m_playKerchunkSound_key, DEFAULT_PLAY_KERCHUNK);
    }
        
    public int GetKerchunkFrequency()
    {
        int index = GetKerchunkFrequencyIndex(); 

        return MMCW.KerchunkRate.values()[index].getRate();
    }
    
    public int GetKerchunkFrequencyIndex()
    {
        int index = m_preferences.getInt(m_kerchunkFrequency_key, DEFAULT_KERCHUNK_FREQ_INDEX);   //by default, it doesn't play, so it uses the first item in the list, _NEVER 
        if(index >= MMCW.KerchunkRate.values().length)
        {
            index = MMCW.KerchunkRate.values().length - 1;
        }
        return index;
    }
    
    public boolean GetEnableKerchunkVibration()
    {
        return m_preferences.getBoolean(m_enableKerchunkVibration_key, DEFAULT_ENABLE_KERCHUNK_VIBRATION);
    }
    
    public int GetKerchunkVibrationStrength()
    {
        return m_preferences.getInt(m_kerchunkVibrationStrength_key, DEFAULT_KERCHUNK_VIBRATION_STRENGTH);
    }

    public int GetKerchunkVibrationFrequency()
    {
        int index = GetKerchunkVibrationFrequencyIndex(); 

        return MMCW.KerchunkRate.values()[index].getRate();
    }
    
    public int GetKerchunkVibrationFrequencyIndex()
    {
        int index = m_preferences.getInt(m_kerchunkVibrationFrequency_key, DEFAULT_KERCHUNK_VIBRATION_FREQ_INDEX);   //by default, it doesn't vibrate, so it uses the first item in the list, _NEVER 
        if(index >= MMCW.KerchunkRate.values().length)
        {
            index = MMCW.KerchunkRate.values().length - 1;
        }
        return index;
    }

    public String GetSilentTimes()
    {
        return m_commonPreferences.getString(m_silentTimes_key, DEFAULT_SILENT_TIMES);
    }

    
    //this method is necessary to prevent the widget from updating before the configuration is finished
    public boolean GetWidgetSetup()
    {
        return m_preferences.getBoolean(m_widgetSetup_key, DEFAULT_WIDGET_SETUP);
    }
    
    boolean GetAdsHidden()
    {
        return GetAdsHidden(m_context);
    }
    
    static boolean GetAdsHidden(Context context)
    {
        SharedPreferences preferences = context.getSharedPreferences(MMCW.PrefsFileName(), MODE_PRIVATE);   //ads are (not) hidden for all widgets, so make it widgetID agnostic

        return preferences.getBoolean(m_adsHidden_key, DEFAULT_ADS_HIDDEN);
    }
    
    boolean GetBillingSetupOK()
    {
        return m_preferences.getBoolean(m_billingSetupOK, DEFAULT_BILLING_SETUP_OK);
    }

    private int GetPreferencesVersion()
    {
        return m_preferences.getInt(m_PreferencesVersion_key, DEFAULT_PREFERENCES_VERSION);
    }

//setters
    public int SetWidgetType(int type)
    {
        m_editor.putInt(m_widgetType_key, type);
        m_editor.commit();
        return type;
    }
    
    public boolean SetUseN64Graphics(boolean useN64Graphics)
    {
        m_editor.putBoolean(m_useN64Graphics_key, useN64Graphics);
        m_editor.commit();
        return useN64Graphics;
    }
    public int SetClockStyle(int style)
    {
        m_editor.putInt(m_clockStyle_key, style);
        m_editor.commit();
        return style;
    }
    public int SetDiamondDateFont(int font)
    {
        m_editor.putInt(m_diamondDateFont_key, font);
        m_editor.commit();
        return font;
    }

    public int SetDiamondColor(int color)
    {
        m_editor.putInt(m_diamondColor_key, color);
        m_editor.commit();
        return color;
    }
    public int SetDiamondCustomColor(int color)
    {
        m_editor.putInt(m_diamondCustomColor_key, color);
        m_editor.commit();
        return color;
    }

    public boolean SetUseLocalDawnDuskTime(boolean useLocalTime)
    {
        m_commonEditor.putBoolean(m_useLocalDawnDuskTime, useLocalTime);
        m_commonEditor.commit();

        return useLocalTime;
    }
    
    public int SetDawnHour(int dawnHour)
    {
        m_editor.putInt(m_dawnHour_key, dawnHour);
        m_editor.commit();
        return dawnHour;
    }
    
    public int SetDawnMinute(int dawnMinute)
    {
        m_editor.putInt(m_dawnMinute_key, dawnMinute);
        m_editor.commit();
        return dawnMinute;
    }    
    
    public int SetDuskHour(int duskHour)
    {
        m_editor.putInt(m_duskHour_key, duskHour);
        m_editor.commit();
        return duskHour;
    }
    
    public int SetDuskMinute(int duskMinute)
    {
        m_editor.putInt(m_duskMinute_key, duskMinute);
        m_editor.commit();
        return duskMinute;
    }

    public void SetLocalDawnTime(int hour, int minute)
    {
        m_commonEditor.putInt(m_localDawnHour_key, hour);
        m_commonEditor.putInt(m_localDawnMinute_key, minute);

        m_commonEditor.commit();
    }

    public void SetLocalDuskTime(int hour, int minute)
    {
        m_commonEditor.putInt(m_localDuskHour_key, hour);
        m_commonEditor.putInt(m_localDuskMinute_key, minute);

        m_commonEditor.commit();
    }

    public boolean SetPlaySounds(boolean playSounds)
    {
        m_editor.putBoolean(m_playSounds_key, playSounds);
        m_editor.commit();
        return playSounds;
    }

    public float SetVolume(float volume)
    {
        if(volume < 0)
        {
            volume = 0;
        }
        if(volume > 1)
        {
            volume = 1;
        }

        m_commonEditor.putFloat(m_volume_key, volume);
        m_commonEditor.commit();
        return volume;
    }

    public int SetDawnSound(int dawnSound)
    {
        m_editor.putInt(m_dawnSound_key, dawnSound);
        
        SetPlayDawnSound(dawnSound != MMCW.DawnSound.NONE.ordinal());   //backward compatibility
        
        m_editor.commit();
        return dawnSound;
    }

    public int SetDuskSound(int duskSound)
    {
        m_editor.putInt(m_duskSound_key, duskSound);
        SetPlayDuskSound(duskSound != MMCW.DuskSound.NONE.ordinal());   //backward compatibility
        m_editor.commit();
        return duskSound;
    }

    //deprecated
    public boolean SetPlayDawnSound(boolean playDawnSound)
    {
        m_editor.putBoolean(m_playDawnSound_key, playDawnSound);
        m_editor.commit();
        return playDawnSound;
    }

    //deprecated
    public boolean SetPlayDuskSound(boolean playDuskSound)
    {
        m_editor.putBoolean(m_playDuskSound_key, playDuskSound);
        m_editor.commit();
        return playDuskSound;
    }
    
    public boolean SetPlayBellToll(boolean playBellToll)
    {
        m_editor.putBoolean(m_playBellToll_key, playBellToll);
        m_editor.commit();
        return playBellToll;
    }
    
    public boolean SetPlayKerchunkSound(boolean playKerchunkSound)
    {
        m_editor.putBoolean(m_playKerchunkSound_key, playKerchunkSound);
        m_editor.commit();
        return playKerchunkSound;
    }
    
    public int SetKerchunkFrequencyIndex(int kerchunkFrequency)
    {
        m_editor.putInt(m_kerchunkFrequency_key, kerchunkFrequency);
        m_editor.commit();
        return kerchunkFrequency;
    }
    
    public boolean SetEnableKerchunkVibration(boolean enableVibration)
    {
        m_editor.putBoolean(m_enableKerchunkVibration_key, enableVibration);
        m_editor.commit();
        return enableVibration;
    }
    
    public int SetKerchunkVibrationStrength(int vibrationStrength)
    {
        m_editor.putInt(m_kerchunkVibrationStrength_key, vibrationStrength);
        m_editor.commit();
        return vibrationStrength;
    }

    public int SetKerchunkVibrationFrequencyIndex(int vibrationFrequency)
    {
        m_editor.putInt(m_kerchunkVibrationFrequency_key, vibrationFrequency);
        m_editor.commit();
        return vibrationFrequency;
    }

    public void SetSilentTimes(String silentTimes)
    {
        m_commonEditor.putString(m_silentTimes_key, silentTimes);
        m_commonEditor.commit();
    }

    public boolean SetWidgetSetup(boolean widgetSetup)
    {
        m_editor.putBoolean(m_widgetSetup_key, widgetSetup);
        m_editor.commit();
        
        return widgetSetup;
    }
    
    boolean SetAdsHidden(boolean adsHidden)
    {
        return SetAdsHidden(m_context, adsHidden);
    }
    
    static boolean SetAdsHidden(Context context, boolean adsHidden)
    {
        SharedPreferences preferences = context.getSharedPreferences(MMCW.PrefsFileName(), MODE_PRIVATE);   //ads are (not) hidden for all widgets, so make it widgetID agnostic
        SharedPreferences.Editor editor = preferences.edit();
        
        editor.putBoolean(m_adsHidden_key, adsHidden);
        editor.commit();
        
        return adsHidden;
    }
    
    boolean SetBillingSetupOK(boolean billingSetupOK)
    {
        m_editor.putBoolean(m_billingSetupOK, billingSetupOK);
        m_editor.commit();
        
        return billingSetupOK;
    }

    private void SetPreferencesVersion(int preferencesVersion)
    {
        m_editor.putInt(m_PreferencesVersion_key, preferencesVersion);
        m_editor.commit();
    }
    
    //default preference values

    public static int DEFAULT_DAWN_MINUTE                   = 0;
    public static int DEFAULT_DAWN_HOUR                     = 6;
    public static int DEFAULT_DUSK_HOUR                     = 18;
    public static int DEFAULT_DUSK_MINUTE                   = 0;

    public static boolean DEFAULT_PLAY_SOUNDS               = false;
    public static float DEFAULT_VOLUME                      = 1;        //range of 0-1
    public static boolean DEFAULT_PLAY_DAWN                 = true;    //deprecated
    public static boolean DEFAULT_PLAY_DUSK                 = true;    //deprecated
    public static boolean DEFAULT_PLAY_BELL_TOLL            = false;
    public static int DEFAULT_DAWN_SOUND                    = 1;       //used instead of the DEFAULT_PLAY_DAWN boolean now
    public static int DEFAULT_DUSK_SOUND                    = 1;       //used instead of the DEFAULT_PLAY_DUSK boolean now
    //public static boolean DEFAULT_PLAY_SOUNDS_AS_MEDIA      = false;

    public static boolean DEFAULT_USE_LOCAL_DAWN_DUSK_TIME  = false;

    public static boolean DEFAULT_PLAY_KERCHUNK             = true;
    public static int DEFAULT_KERCHUNK_FREQ_INDEX           = 0;
    public static boolean DEFAULT_USE_N64_GRAPHICS          = false;
    public static int DEFAULT_CLOCK_STYLE_INDEX             = 0;
    public static int DEFAULT_DIAMOND_DATE_FONT_INDEX       = 0;
    public static int DEFAULT_DIAMOND_COLOR_INDEX           = 0;
    public static int DEFAULT_DIAMOND_CUSTOM_COLOR          = 0xFFFB4747;


    public static boolean DEFAULT_ENABLE_KERCHUNK_VIBRATION = false;
    public static int DEFAULT_KERCHUNK_VIBRATION_STRENGTH   = 0;
    public static int DEFAULT_KERCHUNK_VIBRATION_FREQ_INDEX = 0;

    public static String DEFAULT_SILENT_TIMES               = "";

    public static int DEFAULT_WIDGET_TYPE_INDEX             = MMCW.WidgetType.Round.ordinal();
    public static boolean DEFAULT_WIDGET_SETUP              = false;

    public static boolean DEFAULT_ADS_HIDDEN                = false;
    public static boolean DEFAULT_BILLING_SETUP_OK          = false;

    public static int DEFAULT_PREFERENCES_VERSION           = 0;

    public static String DEFAULT_PREFERENCES_SUFFIX         = "default";

    void UpgradePreferences0to1()
    {
        if(GetPreferencesVersion() == 0)
        {
            //used to use a bool for these sounds, so if they were turned off, then the ordinal representation should be "off" as well
            if (!GetPlayDawnSound())
            {
                SetDawnSound(MMCW.DawnSound.NONE.ordinal());
            }
            if (!GetPlayDuskSound())
            {
                SetDuskSound(MMCW.DuskSound.NONE.ordinal());
            }

            //changed to a big long list of styles, rather than an n64 checkbox and a list
            if (GetUseN64Graphics())
            {
                if (GetClockStyle() == MMCW.ClockStyle._CLOCK_TOWER.ordinal())
                {
                    SetClockStyle(MMCW.ClockStyle._CLOCK_TOWER_N64.ordinal());
                }
                if (GetClockStyle() == MMCW.ClockStyle._TIME_TRAVEL.ordinal())
                {
                    SetClockStyle(MMCW.ClockStyle._TIME_TRAVEL_N64.ordinal());
                }

                SetUseN64Graphics(false);   //prevent any further madness :)
            }

            SetPreferencesVersion(1);
        }
    }
}

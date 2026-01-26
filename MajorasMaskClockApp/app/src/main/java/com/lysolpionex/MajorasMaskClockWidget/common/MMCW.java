package com.lysolpionex.MajorasMaskClockWidget.common;

import com.lysolpionex.MajorasMaskClockWidget.util.Purchase;

public class MMCW {
    public static String LogTag() { return "MMCW"; };
    static String PrefsFileName() { return "MajorasMaskClockWidgetPreferences"; };    
    public static String GetHideAdsAppID() { return "majoras_mask_hide_ads"; };
    public static String GetDonateOneAppID() { return "majoras_mask_donate_one"; };
    public static String GetDonateThreeAppID() { return "majoras_mask_donate_three"; };
    public static String GetDonateFiveAppID() { return "majoras_mask_donate_five"; };
    public static String APP_WIDGET_ID_KEY = "AppWidgetIDKeyForBundle";
    public static String EXTRA_WIDGET_TYPE = "MMCWExtraWidgetType";
    
    public static final int RC_REQUEST = 10001;    
    
    public static int ONE_MINUTE_INTERVAL = 60000;
    public static int HUD_DEGREES_FOR_HOUR = 15;    //24 hours means 360/24 degrees per hour (15 degrees per hour)...
    public static float HUD_DEGREES_FOR_MINUTE = 0.25f;     //...and since 60 minutes have to be 15 degrees, mintues are 15/60 (.25 degrees per minute)
    public static int HUD_DEGREES_FOR_SUN_MINUTE = 6;

    public static int TEN_SECOND_INTERVAL = 10000;
    public static float HUD_DEGREES_FOR_HOUR_TEN_SECOND_INTERVAL = 2.5f;    //24 hours means 360/24 degrees per hour (15 degrees per hour)...
    public static float HUD_DEGREES_FOR_MINUTE_TEN_SECOND_INTERVAL = 0.041666667f;     //...and since 60 minutes have to be 15 degrees, mintues are 15/60 (.25 degrees per minute)
    public static int HUD_DEGREES_FOR_SUN_MINUTE_TEN_SECOND_INTERVAL = 1;
    
    public enum WidgetType
    {
    	Normal,
    	HUD
    }
    
    public enum KerchunkRate
    {
        _NEVER(-1),
        _1_MINUTE(1),
        _2_MINUTES(2),
        _3_MINUTES(3),
        _4_MINUTES(4),
        _5_MINUTES(5),
//        _6_MINUTES(6),        //these are evenly divisible as well, but it's kinda a weird preference, so they're disabled
        _10_MINUTES(10),
//        _12_MINUTES(12),
        _15_MINUTES(15),
        _20_MINUTES(20),
        _30_MINUTES(30),
        _60_MINUTES(0);
        
        private int rate;
        
        private KerchunkRate(int thatRate)
        {
            rate = thatRate;
        }
        
        public int getRate()
        {
            return rate;
        }
    }

    //DON'T EVER CHANGE THE ORDER OF THESE!
    public enum ClockStyle
    {
        _CLOCK_TOWER,
        _TIME_TRAVEL,
        _CLOCK_TOWER_N64,
        _TIME_TRAVEL_N64,
        _TWILI,
        _CLOCK_TOWN_INDOORS,
        _CLOCK_TOWN_INDOORS_N64,
        _SPENCER;
    }
    
    //for translating the spinner (which can change order for aesthetics) to the stored preference (which must be constant)
    public enum SpinnerClockStyle
    {
        _CLOCK_TOWER,
        _CLOCK_TOWER_N64,
        _TIME_TRAVEL,
        _TIME_TRAVEL_N64,
        _TWILI,
        _SPENCER,
        
        //these aren't implemented yet
        _CLOCK_TOWN_INDOORS,
        _CLOCK_TOWN_INDOORS_N64;
    }
    
    public enum DiamondColor
    {
        GREEN_DIAMOND,
        BLUE_DIAMOND,
        SWITCH_DIAMOND_WITH_DATE,
        CUSTOM,
        DEBUG_DIAMOND
    }

    public enum DawnSound
    {
        NONE,
        CUCCO_ONLY,
        EXTENDED_CUCCO,
        THREE_BELLS_AND_EXTENDED_CUCCO,
        FULL_DAWN
    }
    
    public enum DuskSound
    {
        NONE,
        WOLFOS_ONLY,
        THREE_BELLS_AND_WOLFOS,
        FULL_DUSK
    }
    
    //shouldn't need this anymore...
    public static String GetAdsHiddenPayload()
    {
        return "th3m   @Ds Bbbeee 4HiI1Dde3EnMNm!";
    }
    
    public static String GetDonateOnePayload()
    {
    	return "donated one rupee!";
    }

    public static String GetDonateThreePayload()
    {
    	return "donated three green rupees!";
    }
    
    public static String GetDonateFivePayload()
    {
    	return "donated one blue rupee (five rupees)!";
    }

    public static boolean VerifyPayload(Purchase uncertain)
    {
        return uncertain != null && uncertain.getDeveloperPayload().equals(GetAdsHiddenPayload());
    }
}

package com.lysolpionex.MajorasMaskClockWidget.common;


import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.TimeZone;

import android.Manifest;

import com.lysolpionex.MajorasMaskClockWidget.R;

import android.app.Service;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.location.Location;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnCompletionListener;
import android.media.MediaPlayer.OnPreparedListener;
import android.os.Vibrator;
import android.telephony.TelephonyManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import net.sourceforge.zmanim.AstronomicalCalendar;
import net.sourceforge.zmanim.util.GeoLocation;

public class Utils
{
    final static LinkedList<Integer> playlist = new LinkedList<Integer>();
    final static MediaPlayer mediaPlayer = new MediaPlayer();

    public static void ResetSounds() { playlist.clear(); }

    public static String ColorIntToString(int color)
    {
        return String.format("#%06X", 0xFFFFFF & color);
    }

    public static boolean TimeIsBefore(int hourA, int minuteA, int hourB, int minuteB)
    {
        return hourA < hourB || (hourA == hourB && minuteA < minuteB);
    }

    public static boolean TimeIsBetween(int hour, int minute, int beforeHour, int beforeMinute, int afterHour, int afterMinute)
    {
        return !Utils.TimeIsBefore(hour, minute, beforeHour, beforeMinute) &&       //!before == after OR at the same time
               !Utils.TimeIsBefore(afterHour, afterMinute, hour, minute);
    }

    public static boolean IsDay(Calendar currentDate, Context context, int widgetID)
    {
        MMCWPreferences preferences = new MMCWPreferences(context, widgetID);
        int dawnHour = preferences.GetDawnHour();
        int dawnMinute = preferences.GetDawnMinute();
        int duskHour = preferences.GetDuskHour();
        int duskMinute = preferences.GetDuskMinute();

        int theHour = currentDate.get(Calendar.HOUR_OF_DAY);
        int theMinute = currentDate.get(Calendar.MINUTE);

        boolean dawnIsFirst = true;

        if(duskHour < dawnHour ||
            (duskHour == dawnHour && duskMinute < dawnMinute) ) //tie goes to dawn
        {
            dawnIsFirst = false;
        }

        boolean result;

        if(dawnIsFirst)
        {
            result = ((theHour > dawnHour || (theHour == dawnHour && theMinute >= dawnMinute)) &&      //greater than dawn start
                      (theHour < duskHour || (theHour == duskHour && theMinute < duskMinute))) ||       //less than dusk start
                      (theHour == dawnHour && theHour == duskHour && theMinute == dawnMinute && theMinute == duskMinute);  //or if dawn and dusk are at the same time, and it's that time
        }
        else
        {
            result = theHour < duskHour ||
                     (theHour == duskHour && theMinute < duskMinute) ||      //less than dusk start
                     theHour > dawnHour ||
                     (theHour == dawnHour && theMinute >= dawnMinute);       //greater than dawn start
        }

        return result;
    }

    public static boolean JustTurnedDay(Calendar currentDate, int hourToSwitchToDayOrNight, int minuteToSwitchToDayOrNight)
    {
        int theHour = currentDate.get(Calendar.HOUR_OF_DAY);
        int theMinute = currentDate.get(Calendar.MINUTE);

        return theHour == hourToSwitchToDayOrNight &&
               theMinute == minuteToSwitchToDayOrNight;
    }

    public static boolean JustTurnedDusk(Calendar currentDate, int hourToSwitchToDayOrNight, int minuteToSwitchToDayOrNight)
    {
        int theHour = currentDate.get(Calendar.HOUR_OF_DAY);
        int theMinute = currentDate.get(Calendar.MINUTE);

        return theHour == (hourToSwitchToDayOrNight) &&
               theMinute == minuteToSwitchToDayOrNight;
    }

    public static Location GetLocation(Context context)
    {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            throw new IllegalStateException("Cannot get location: ACCESS_COARSE_LOCATION permission not granted");
        }

        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        boolean isGPSEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        boolean isNetworkEnabled =  locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

        if(!isGPSEnabled && !isNetworkEnabled)
        {
            return null;
        }

        //lower battery using network, really doesn't need anything precise for dawn/dusk time
        String provider = isNetworkEnabled ? LocationManager.NETWORK_PROVIDER : LocationManager.GPS_PROVIDER;

        return locationManager.getLastKnownLocation(provider);
    }

    public static int ClockStyleToSpinnerClockStylePosition(int clockStyle)
    {
        if(clockStyle == MMCW.ClockStyle._CLOCK_TOWER.ordinal())
        {
            return MMCW.SpinnerClockStyle._CLOCK_TOWER.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWER_N64.ordinal())
        {
            return MMCW.SpinnerClockStyle._CLOCK_TOWER_N64.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._TIME_TRAVEL.ordinal())
        {
            return MMCW.SpinnerClockStyle._TIME_TRAVEL.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._TIME_TRAVEL_N64.ordinal())
        {
            return MMCW.SpinnerClockStyle._TIME_TRAVEL_N64.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._TWILI.ordinal())
        {
            return MMCW.SpinnerClockStyle._TWILI.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWN_INDOORS.ordinal())
        {
            return MMCW.SpinnerClockStyle._CLOCK_TOWN_INDOORS.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._CLOCK_TOWN_INDOORS_N64.ordinal())
        {
            return MMCW.SpinnerClockStyle._CLOCK_TOWN_INDOORS_N64.ordinal();
        }
        else if(clockStyle == MMCW.ClockStyle._SPENCER.ordinal())
        {
            return MMCW.SpinnerClockStyle._SPENCER.ordinal();
        }
        else
        {
            Log.e(MMCW.LogTag(), "Unknown clock style selected!!");
            return 0;
        }
    }
    
    public static int SpinnerClockStylePositionToClockStyle(int position)
    {
        if(position == MMCW.SpinnerClockStyle._CLOCK_TOWER.ordinal())
        {
            return MMCW.ClockStyle._CLOCK_TOWER.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._CLOCK_TOWER_N64.ordinal())
        {
            return MMCW.ClockStyle._CLOCK_TOWER_N64.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._TIME_TRAVEL.ordinal())
        {
            return MMCW.ClockStyle._TIME_TRAVEL.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._TIME_TRAVEL_N64.ordinal())
        {
            return MMCW.ClockStyle._TIME_TRAVEL_N64.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._TWILI.ordinal())
        {
            return MMCW.ClockStyle._TWILI.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._CLOCK_TOWN_INDOORS.ordinal())
        {
            return MMCW.ClockStyle._CLOCK_TOWN_INDOORS.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._CLOCK_TOWN_INDOORS_N64.ordinal())
        {
            return MMCW.ClockStyle._CLOCK_TOWN_INDOORS_N64.ordinal();
        }
        else if(position == MMCW.SpinnerClockStyle._SPENCER.ordinal())
        {
            return MMCW.ClockStyle._SPENCER.ordinal();
        }
        else
        {
            Log.e(MMCW.LogTag(), "Unknown clock style selected!!");
            return 0;
        }
    }
    
    public static Bitmap CombineBitmaps(Bitmap bmp1, Bitmap bmp2) {
        Bitmap bmOverlay = Bitmap.createBitmap(bmp1.getWidth(), bmp1.getHeight(), bmp1.getConfig());
        Canvas canvas = new Canvas(bmOverlay);
        canvas.drawBitmap(bmp1, 0, 0, new Paint());
        canvas.drawBitmap(bmp2, 0, 0, new Paint());
        return bmOverlay;
    }
    
    public static Bitmap RotateBitmap(Bitmap bitmapToRotate, float degreesToRotate)
    {
        Matrix rotationMatrix = new Matrix();
        rotationMatrix.setRotate(degreesToRotate);        //matrix is rotated about the center
        
        return Bitmap.createBitmap(bitmapToRotate, 0, 0, bitmapToRotate.getWidth(), bitmapToRotate.getHeight(), rotationMatrix, true);
    }

    public static void PlaySoundTest(Context context, float volume)
    {
        playlist.clear();

        playlist.add(R.raw.kerchunk);

        PlaySounds(context, volume);
    }

    public static void PlaySoundsAndVibrate(Context context, MMCWPreferences preferences, Calendar calendar)
    {
        boolean canPlaySoundNow = true;
        boolean canVibrateNow = true;

        ArrayList<SilentTime> silentTimes = SilentTime.ParseSilentTimes(preferences.GetSilentTimes());

        for(SilentTime silentTime : silentTimes)
        {
            if(silentTime.OccursDuring(calendar))
            {
                canPlaySoundNow = false;
                if(silentTime.OccursDuringAndCannotVibrate(calendar))
                {
                    canVibrateNow = false;
                }
            }

            if(!canPlaySoundNow && !canVibrateNow)
            {
                return;     //can't do anything, no point in continuing
            }
        }

        if(canPlaySoundNow)
        {
            Utils.PlaySounds(calendar, preferences, context);
        }

        if(canVibrateNow)
        {
            Utils.VibrateThoseVibes(calendar, preferences, context);
        }
    }

    private static void PlaySounds(Calendar currentDate, MMCWPreferences preferences, Context context)
    {
        if(!preferences.GetPlaySounds() ||
           !playlist.isEmpty() ||
           mediaPlayer.isPlaying()) //if we're playing sounds, then we don't want to start any new sounds
        {
            return;
        }
        
        int dawnHour = preferences.GetDawnHour();
        int dawnMinute = preferences.GetDawnMinute();
        int duskHour = preferences.GetDuskHour();
        int duskMinute = preferences.GetDuskMinute();
        boolean playKerchunk = preferences.GetPlayKerchunkSound();
        int kerchunkFreq = preferences.GetKerchunkFrequency();
        boolean playBellTolls = preferences.GetPlayBellToll();
        boolean playDawn = preferences.GetPlayDawnSound();
        boolean playDusk = preferences.GetPlayDuskSound();
        int dawnSoundIndex = preferences.GetDawnSound();
        int duskSoundIndex = preferences.GetDuskSound();
        
        //play kerchunk, then bell tolls, then dawn/dusk sound
        int theMinute = currentDate.get(Calendar.MINUTE);
        int theBellTollHour = currentDate.get(Calendar.HOUR);
        
        //noon gets 12 bells.  Go see Nook, lol.
        if(theBellTollHour == 0)
        {
            theBellTollHour = 12;
        }
        if(playKerchunk)
        {
            if(kerchunkFreq != MMCW.KerchunkRate._NEVER.getRate())
            {
                boolean itIsTimeToPlayKerchunk = false;

                if(kerchunkFreq == MMCW.KerchunkRate._60_MINUTES.getRate() )    //hourly divides differently (i.e. div by zero!)
                {
                    if(theMinute == 0)
                    {
                        itIsTimeToPlayKerchunk = true;
                    }
                }
                else if(theMinute % kerchunkFreq == 0)  //if the current minutes land on a minute evenly divisible by the rate, it's time to kerchunk
                
                {
                    itIsTimeToPlayKerchunk = true;
                }
                
                if(itIsTimeToPlayKerchunk)
                {
                    playlist.add(R.raw.kerchunk);
                }
            }
        }
        
        if(playBellTolls && theMinute == 0)
        {
            for(int i = 0; i < theBellTollHour; i++)
            {
                playlist.add(R.raw.bell_single);
            }
        }
        
        if(playDawn && Utils.JustTurnedDay(currentDate, dawnHour, dawnMinute))
        {
            if(dawnSoundIndex == MMCW.DawnSound.CUCCO_ONLY.ordinal())
            {
                playlist.add(R.raw.dawn_crow);
            }
            else if(dawnSoundIndex == MMCW.DawnSound.EXTENDED_CUCCO.ordinal())
            {
                playlist.add(R.raw.dawn_extended_crow);
            }
            else if(dawnSoundIndex == MMCW.DawnSound.THREE_BELLS_AND_EXTENDED_CUCCO.ordinal())
            {
                playlist.add(R.raw.three_bells_and_extended_cucco);
            }
            else if(dawnSoundIndex == MMCW.DawnSound.FULL_DAWN.ordinal())
            {
                playlist.add(R.raw.full_dawn);
            }
            else if(dawnSoundIndex == MMCW.DawnSound.NONE.ordinal())
            {
                Log.e(MMCW.LogTag(), "Dawn Sound is NONE, but playDawn is true!");
            }
            else
            {
                Log.d(MMCW.LogTag(), "unknown Dawn Sound index:"+dawnSoundIndex);
            }
        }
        else if(playDusk && Utils.JustTurnedDusk(currentDate, duskHour, duskMinute))
        {
            if(duskSoundIndex == MMCW.DuskSound.WOLFOS_ONLY.ordinal())
            {
                playlist.add(R.raw.dusk_howl);
            }
            else if(duskSoundIndex == MMCW.DuskSound.THREE_BELLS_AND_WOLFOS.ordinal())
            {
                playlist.add(R.raw.three_bells_and_wolfos);
            }
            else if(duskSoundIndex == MMCW.DuskSound.FULL_DUSK.ordinal())
            {
                playlist.add(R.raw.full_dusk);
            }
            else if(duskSoundIndex == MMCW.DuskSound.NONE.ordinal())
            {
                Log.e(MMCW.LogTag(), "Dusk Sound is NONE, but playDusk is true!");
            }
            else
            {
                Log.d(MMCW.LogTag(), "unknown Dusk Sound index:"+duskSoundIndex);
            }
        }

        Utils.PlaySounds(context, preferences.GetVolume());
    }

    private static void PlaySounds(final Context context, final float volume)
    {
        if(playlist.isEmpty() || mediaPlayer.isPlaying())   //if there's nothing to play, or if another instance is already playing
        {
            return;
        }
        int resourceID = playlist.remove();
        AssetFileDescriptor fileDesc = null;

        try
        {
            fileDesc = context.getResources().openRawResourceFd(resourceID);
            mediaPlayer.reset();

            mediaPlayer.setAudioAttributes(
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
            );

            // Audio focus handling
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            boolean focusGranted = true;

            mediaPlayer.setVolume(volume, volume);

            mediaPlayer.setDataSource(fileDesc.getFileDescriptor(), fileDesc.getStartOffset(), fileDesc.getLength());
            fileDesc.close();

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {  // API 26+
                AudioFocusRequest focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(
                                new AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_ALARM)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                        .build()
                        )
                        .build();

                int result = audioManager.requestAudioFocus(focusRequest);
                focusGranted = (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED);

                // Optional: store focusRequest if you want to abandon it later
                // (you can use a field or pass it through to onCompletion)
            } else {
                // Legacy audio focus (API 21–25)
                int result = audioManager.requestAudioFocus(
                        null,  // no change listener needed for simple case
                        AudioManager.STREAM_ALARM,
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                );
                focusGranted = (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED);
            }

            if (!focusGranted) {
                Log.w("PlaySounds", "Audio focus not granted");
                // Optionally skip playback or retry later
                return;
            }

            mediaPlayer.setOnPreparedListener(mp -> mp.start());

            mediaPlayer.setOnCompletionListener(mp -> {
                if(!playlist.isEmpty())
                {
                    PlaySounds(context, volume);    //recurse until we done played dem all
                }
                else
                {
                    mediaPlayer.reset();
                }
            });

            mediaPlayer.prepareAsync();
        }
        catch (IllegalArgumentException e)
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        catch (IllegalStateException e)
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        catch (IOException e)
        {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        finally {
            // Always close file descriptor
            if (fileDesc != null) {
                try {
                    fileDesc.close();
                } catch (IOException e) {
                    Log.w("PlaySounds", "Failed to close file descriptor", e);
                }
            }
        }
    }
    
    private static void VibrateThoseVibes(Calendar currentDate, MMCWPreferences preferences, Context context)
    {
        if(!preferences.GetEnableKerchunkVibration())
        {
            return;
        }
        
        int kerchunkVibStrength = preferences.GetKerchunkVibrationStrength();
        int kerchunkVibFreq = preferences.GetKerchunkVibrationFrequency();
        
        if(kerchunkVibFreq != MMCW.KerchunkRate._NEVER.getRate())
        {
            boolean itIsTimeToKerchunkVibrate = false;
            int theMinute = currentDate.get(Calendar.MINUTE);
            
            if(kerchunkVibFreq == MMCW.KerchunkRate._60_MINUTES.getRate())
            {
                if(theMinute == 0)
                {
                    itIsTimeToKerchunkVibrate = true;
                }
            }
            else if(theMinute % kerchunkVibFreq == 0)
            {
                itIsTimeToKerchunkVibrate = true;
            }
            
            if(itIsTimeToKerchunkVibrate)
            {
                Utils.KerchunkVibrate(context, kerchunkVibStrength);
            }
        }
    }
    
    public static void KerchunkVibrate(Context context, int kerchunkVibStrength)
    {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        
        long[] vibPattern = new long[4];
        vibPattern[0] = 0;      //start immediately
        vibPattern[1] = 50+kerchunkVibStrength;  //ker-
        vibPattern[2] = 50;
        vibPattern[3] = 100+kerchunkVibStrength*2;  //-CHUNK
        
        vibrator.vibrate(vibPattern, -1);   //-1 means don't repeat
    }

    public static int ScaledPixels(Context context, int pixels)
    {
        return (int) (pixels * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static String GetLicenseKey()
    {
        String assembledString;
        String piece36 = "wiPMJ";
        String piece12 = "4SE3CQ";
        String piece27 = "rBCt";
        String piece26 = "3hm4KIiFDBGi425rvo";
        String piece10 = "AQE";
        String piece09 = "gKC";
        String piece57 = "3yP";
        String piece01 = "MII";
        String piece30 = "1FYMF";
        String piece20 = "belg/DE5qdYrQ";
        String piece75 = "4ua";
        String piece34 = "cgiEu+Ts";
        String piece72 = "z8xSv";
        String piece67 = "VTY";
        String piece19 = "qStZmh";
        String piece68 = "4w";
        String piece33 = "j";
        String piece21 = "sx7+";
        String piece58 = "s2";
        String piece49 = "vnoS";
        String piece69 = "N6r2e";
        String piece52 = "Cq8";
        String piece16 = "nC367";
        String piece62 = "fXUa";
        String piece43 = "PbN";
        String piece45 = "M5kIu";
        String piece15 = "Hssb";
        String piece65 = "ys";
        String piece71 = "Cv0o/q";
        String piece76 = "EDQwQIDAQA";
        String piece22 = "pFUvfeY";
        String piece03 = "gkqh";
        String piece18 = "iEQ";
        String piece77 = "B";
        String piece56 = "Gr";
        String piece47 = "XMxOHw7";
        String piece38 = "q3Nd2VhyHv";
        String piece50 = "HfbJKEx";
        String piece60 = "0KT+I";
        String piece14 = "j6HwimVYZAO";
        String piece63 = "8SM";
        String piece66 = "rz";
        String piece59 = "3YH4";
        String piece42 = "eUwtj";
        String piece48 = "PJ6uUnD";
        String piece05 = "A";
        String piece35 = "5DSHW";
        String piece64 = "jV";
        String piece51 = "7MWsJ";
        String piece74 = "XR1KX";
        String piece54 = "4bzfJ";
        String piece70 = "hbkY";
        String piece44 = "AdYShZZHi";
        String piece24 = "ZX1VyYnZn/c";
        String piece40 = "O9H//BYbFM";
        String piece29 = "exhh";
        String piece53 = "fvlxvFTi8";
        String piece41 = "all";
        String piece55 = "JG";
        String piece08 = "Q8AMIIBC";
        String piece37 = "396DeZ";
        String piece32 = "K";
        String piece39 = "QmTmlc";
        String piece04 = "kiG9w0BAQEFA";
        String piece28 = "44Maz";
        String piece61 = "We";
        String piece23 = "kBqkh";
        String piece13 = "AV";
        String piece02 = "BIjANB";
        String piece46 = "/7HOK3xtzFQDNV5";
        String piece25 = "ltm05";
        String piece31 = "2l0";
        String piece11 = "Ajj+";
        String piece73 = "fP";
        String piece06 = "OC";
        String piece17 = "lgIhQc";
        String piece07 = "A";
        
        assembledString = piece01 + piece02 + piece03 + piece04 + piece05 + piece06 + piece07 + piece08 + piece09 + piece10 + 
                          piece11 + piece12 + piece13 + piece14 + piece15 + piece16 + piece17 + piece18 + piece19 + piece20 + 
                          piece21 + piece22 + piece23 + piece24 + piece25 + piece26 + piece27 + piece28 + piece29 + piece30 + 
                          piece31 + piece32 + piece33 + piece34 + piece35 + piece36 + piece37 + piece38 + piece39 + piece40 + 
                          piece41 + piece42 + piece43 + piece44 + piece45 + piece46 + piece47 + piece48 + piece49 + piece50 + 
                          piece51 + piece52 + piece53 + piece54 + piece55 + piece56 + piece57 + piece58 + piece59 + piece60 + 
                          piece61 + piece62 + piece63 + piece64 + piece65 + piece66 + piece67 + piece68 + piece69 + piece70 + 
                          piece71 + piece72 + piece73 + piece74 + piece75 + piece76 + piece77;
            
        return assembledString;
    }
}


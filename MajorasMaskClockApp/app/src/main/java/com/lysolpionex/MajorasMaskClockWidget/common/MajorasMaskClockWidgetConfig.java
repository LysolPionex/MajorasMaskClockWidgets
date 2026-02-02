package com.lysolpionex.MajorasMaskClockWidget.common;

import com.lysolpionex.MajorasMaskClockWidget.HudWidget.MajorasMaskHudClockWidgetProvider;
import com.lysolpionex.MajorasMaskClockWidget.RoundWidget.MajorasMaskRoundClockWidgetProvider;
import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.tabswipe.TabsPagerAdapter;

import android.appwidget.AppWidgetProviderInfo;
import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBar.Tab;
import androidx.appcompat.app.AppCompatActivity;
//import android.app.Activity;
import android.app.AlertDialog;
import android.app.FragmentTransaction;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.core.app.NavUtils;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager.widget.ViewPager.OnPageChangeListener;

public class MajorasMaskClockWidgetConfig extends AppCompatActivity implements ActionBar.TabListener
{
    Button okConfigButton;
    private int mAppWidgetID; // we get this from Android after the config activity
    public TempPrefs tempPrefs = new TempPrefs();
    private Context mContext;

    MMCWPreferences preferences;
    
    //tab stuff
    private ViewPager viewPager;
    private TabsPagerAdapter mAdapter;
    private ActionBar actionBar;
    // Tab titles
    private String[] tabTitles = {"Behavior", "Sound & Vibration", "Graphics", "Donations"};
    
    public int GetAppWidgetID() { return mAppWidgetID; }
    
    public void mainOK(View Source)
    {
        // send the first widget update
        final Context context = this;

        mAppWidgetID = getIntent().getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
        );

        if (mAppWidgetID == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(RESULT_CANCELED);
            finish();
            Log.w(MMCW.LogTag(), "Config: AppWidgetId: invalid");
            return;
        }
        Log.d(MMCW.LogTag(), "Config: AppWidgetId: " + mAppWidgetID);

        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);          //this is throwing a null pointer exception when you add the widget a second time sometimesS...
        AppWidgetProviderInfo providerInfo = appWidgetManager.getAppWidgetInfo(mAppWidgetID);

        ComponentName provider = providerInfo.provider;
        int widgetType = MMCW.WidgetType.Round.ordinal();
        if (provider.getClassName().contains("Round")) {
            Log.d("Config", "Round provider.");
        } else if (provider.getClassName().contains("Hud")) {
            Log.d("Config", "Hud provider.");
            widgetType = MMCW.WidgetType.HUD.ordinal();
        } else {
            Log.w("Config", "Unexpected provider: " + provider.getClassName() + ". Defaulting to Round.");
        }

        MMCWPreferences preferences = new MMCWPreferences(this, mAppWidgetID);

        preferences.SetWidgetSetup(true);

        tempPrefs.Save();
        
        //save these preferences as the new default preferences
        SaveDefaultPreferences(this, preferences);
        
        if(!preferences.GetPlaySounds())
        {
            Utils.ResetSounds();    //this can act as a failsafe if the customer needs to reset for some reason
        }
        
        int[] widgetIDs;


        if(preferences.GetWidgetType() == MMCW.WidgetType.Round.ordinal())
        {
            widgetIDs = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, MajorasMaskRoundClockWidgetProvider.class));

            //immediately update the widget (cause the user doesn't want to wait for the first timed update).
            new MajorasMaskRoundClockWidgetProvider().onUpdate(this, appWidgetManager, widgetIDs );
            widgetType = MMCW.WidgetType.Round.ordinal();
        }
        else
        {
            widgetIDs = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, MajorasMaskHudClockWidgetProvider.class));

            //immediately update the widget (cause the user doesn't want to wait for the first timed update).
            new MajorasMaskHudClockWidgetProvider().onUpdate(this, appWidgetManager, widgetIDs );
            widgetType = MMCW.WidgetType.HUD.ordinal();
        }

        Intent resultValue = new Intent();
        resultValue.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, mAppWidgetID);
        resultValue.putExtra(MMCW.EXTRA_WIDGET_TYPE, widgetType);
        
        setResult(RESULT_OK, resultValue);
        
        finish();
    }

    void alert(String message)
    {
        AlertDialog.Builder bld = new AlertDialog.Builder(this);
        bld.setMessage(message);
        bld.setNeutralButton("OK", null);
        Log.d(MMCW.LogTag(), "Showing alert dialog: " + message);
        bld.create().show();
    }

    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        mContext = this;
        
        mAppWidgetID = AppWidgetManager.INVALID_APPWIDGET_ID;

        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        if (extras != null)
        {
            mAppWidgetID = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }

        if (mAppWidgetID == AppWidgetManager.INVALID_APPWIDGET_ID)
        {
            Log.e(MMCW.LogTag(), "mAppWidgetID is invalid");
            finish();
        }
        
        setResult(RESULT_CANCELED); // if the user just backs out, it takes it as cancelled
        setContentView(R.layout.config);
        
        // read in all the user preferences
        preferences = new MMCWPreferences(this, mAppWidgetID);
        tempPrefs.Load();

        // Initialization
        viewPager = (ViewPager) findViewById(R.id.configPager);

        //on swiping the viewpager make respective tab selected
        viewPager.setOnPageChangeListener(viewPagerOnPageChangeListener);
        
        actionBar =  getSupportActionBar();
        mAdapter = new TabsPagerAdapter(getSupportFragmentManager(), preferences.GetWidgetType());
        
        viewPager.setAdapter(mAdapter);
        actionBar.setHomeButtonEnabled(false);
        actionBar.setNavigationMode(ActionBar.NAVIGATION_MODE_TABS);        
        
        //add tabs
        for(String tabName : tabTitles)
        {
            actionBar.addTab(actionBar.newTab().setText(tabName).setTabListener(this));
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        getMenuInflater().inflate(R.menu.activity_majoras_mask_clock_widget_customization, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
        switch (item.getItemId())
        {
            case android.R.id.home:
                NavUtils.navigateUpFromSameTask(this);
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDestroy()
    {
       super.onDestroy();
    }
    
    public class TempPrefs
    {
    	public int dawnHour;
    	public int dawnMinute;
    	public int duskHour;
    	public int duskMinute;

        public boolean useLocalDawnDuskTime;

    	public boolean playSounds;
        public float volume;
        public boolean playDawnSound;
    	public boolean playDuskSound;
    	public int dawnSound;
    	public int duskSound;
    	public boolean playKerchunkSound;
    	public boolean playBellToll;
    	public int kerchunkFrequencyIndex;
    	public boolean enableKerchunkVibration;
    	public int kerchunkVibrationFrequencyIndex;
    	public int kerchunkVibrationStrength;

        public String silentTimes;

    	public boolean useN64Graphics;
    	public int clockStyle;
        public int diamondDateFont;
    	public int diamondColor;
    	public int diamondCustomColor;
    	
        void Load()
        {
        	MMCWPreferences currentPreferences = new MMCWPreferences(mContext, mAppWidgetID);

        	//behavior
        	tempPrefs.dawnHour = currentPreferences.GetDawnHour(false);
        	tempPrefs.dawnMinute = currentPreferences.GetDawnMinute(false);
        	tempPrefs.duskHour = currentPreferences.GetDuskHour(false);
        	tempPrefs.duskMinute = currentPreferences.GetDuskMinute(false);
            tempPrefs.useLocalDawnDuskTime = currentPreferences.GetUseLocalDawnDuskTime();

            //sound&vib
        	tempPrefs.playSounds = currentPreferences.GetPlaySounds();
            tempPrefs.volume = currentPreferences.GetVolume();
            tempPrefs.playDawnSound = currentPreferences.GetPlayDawnSound();
        	tempPrefs.playDuskSound = currentPreferences.GetPlayDuskSound();
        	tempPrefs.playBellToll = currentPreferences.GetPlayBellToll();
        	tempPrefs.playKerchunkSound = currentPreferences.GetPlayKerchunkSound();
        	tempPrefs.kerchunkFrequencyIndex = currentPreferences.GetKerchunkFrequencyIndex();
        	tempPrefs.enableKerchunkVibration = currentPreferences.GetEnableKerchunkVibration();
        	tempPrefs.kerchunkVibrationFrequencyIndex = currentPreferences.GetKerchunkVibrationFrequencyIndex();
        	tempPrefs.kerchunkVibrationStrength = currentPreferences.GetKerchunkVibrationStrength();
            tempPrefs.silentTimes = currentPreferences.GetSilentTimes();

            //graphics
        	tempPrefs.useN64Graphics = currentPreferences.GetUseN64Graphics();
        	tempPrefs.clockStyle = currentPreferences.GetClockStyle();
            tempPrefs.diamondDateFont = currentPreferences.GetDiamondDateFont();
        	tempPrefs.diamondColor = currentPreferences.GetDiamondColor();
        	tempPrefs.diamondCustomColor = currentPreferences.GetDiamondCustomColor();
        }
        
        void Save()
        {
        	MMCWPreferences currentPreferences = new MMCWPreferences(mContext, mAppWidgetID);

        	//behavior
            currentPreferences.SetDawnHour(tempPrefs.dawnHour);
            currentPreferences.SetDawnMinute(tempPrefs.dawnMinute);
            currentPreferences.SetDuskHour(tempPrefs.duskHour);
            currentPreferences.SetDuskMinute(tempPrefs.duskMinute);
            currentPreferences.SetUseLocalDawnDuskTime(tempPrefs.useLocalDawnDuskTime);

            //sound&vib
            currentPreferences.SetPlaySounds(tempPrefs.playSounds);
            currentPreferences.SetVolume(tempPrefs.volume);
            currentPreferences.SetPlayDawnSound(tempPrefs.playDawnSound);
            currentPreferences.SetPlayDuskSound(tempPrefs.playDuskSound);
            currentPreferences.SetDawnSound(tempPrefs.dawnSound);
            currentPreferences.SetDuskSound(tempPrefs.duskSound);
            currentPreferences.SetPlayBellToll(tempPrefs.playBellToll);
            currentPreferences.SetPlayKerchunkSound(tempPrefs.playKerchunkSound);
            currentPreferences.SetKerchunkFrequencyIndex(tempPrefs.kerchunkFrequencyIndex);
            currentPreferences.SetEnableKerchunkVibration(tempPrefs.enableKerchunkVibration);
            currentPreferences.SetKerchunkVibrationFrequencyIndex(tempPrefs.kerchunkVibrationFrequencyIndex);
            currentPreferences.SetKerchunkVibrationStrength(tempPrefs.kerchunkVibrationStrength);
            currentPreferences.SetSilentTimes(tempPrefs.silentTimes);

            //graphics
            currentPreferences.SetUseN64Graphics(tempPrefs.useN64Graphics);
            currentPreferences.SetClockStyle(tempPrefs.clockStyle);
            currentPreferences.SetDiamondDateFont(tempPrefs.diamondDateFont);
            currentPreferences.SetDiamondColor(tempPrefs.diamondColor);
            currentPreferences.SetDiamondCustomColor(tempPrefs.diamondCustomColor);
        }
    }

    //User makes a widget, accidentally deletes it - re-adding is simple now.
    private void SaveDefaultPreferences(Context context, MMCWPreferences currentPreferences)
    {
        MMCWPreferences defaultPreferences = new MMCWPreferences(context);
        
        defaultPreferences.SetUseN64Graphics(currentPreferences.GetUseN64Graphics());
        defaultPreferences.SetClockStyle(currentPreferences.GetClockStyle());
        defaultPreferences.SetDiamondDateFont(currentPreferences.GetDiamondDateFont());
        defaultPreferences.SetDiamondColor(currentPreferences.GetDiamondColor());
        defaultPreferences.SetDiamondCustomColor(currentPreferences.GetDiamondCustomColor());
        
        defaultPreferences.SetDawnHour(currentPreferences.GetDawnHour(false));
        defaultPreferences.SetDawnMinute(currentPreferences.GetDawnMinute(false));
        defaultPreferences.SetDuskHour(currentPreferences.GetDuskHour(false));
        defaultPreferences.SetDuskMinute(currentPreferences.GetDuskMinute(false));
        defaultPreferences.SetUseLocalDawnDuskTime(currentPreferences.GetUseLocalDawnDuskTime());

        defaultPreferences.SetPlaySounds(currentPreferences.GetPlaySounds());
        defaultPreferences.SetVolume(currentPreferences.GetVolume());
        defaultPreferences.SetPlayDawnSound(currentPreferences.GetPlayDawnSound());
        defaultPreferences.SetPlayDuskSound(currentPreferences.GetPlayDuskSound());
        defaultPreferences.SetDawnSound(currentPreferences.GetDawnSound());
        defaultPreferences.SetDuskSound(currentPreferences.GetDuskSound());
        
        defaultPreferences.SetPlayBellToll(currentPreferences.GetPlayBellToll());
        
        defaultPreferences.SetPlayKerchunkSound(currentPreferences.GetPlayKerchunkSound());
        defaultPreferences.SetKerchunkFrequencyIndex(currentPreferences.GetKerchunkFrequencyIndex());
        
        defaultPreferences.SetEnableKerchunkVibration(currentPreferences.GetEnableKerchunkVibration());
        defaultPreferences.SetKerchunkVibrationFrequencyIndex(currentPreferences.GetKerchunkVibrationFrequencyIndex());
        defaultPreferences.SetKerchunkVibrationStrength(currentPreferences.GetKerchunkVibrationStrength());
        defaultPreferences.SetSilentTimes(currentPreferences.GetSilentTimes());
    }
    
    //TODO: Move this to MMCWPreferences
    public static void SetThisWidgetsDefaultPreferences(Context context, int mAppWidgetID)
    {
        MMCWPreferences defaultPreferences = new MMCWPreferences(context);
        MMCWPreferences currentPreferences = new MMCWPreferences(context, mAppWidgetID);
        
        currentPreferences.SetUseN64Graphics(defaultPreferences.GetUseN64Graphics());
        currentPreferences.SetClockStyle(defaultPreferences.GetClockStyle());
        currentPreferences.SetDiamondDateFont(defaultPreferences.GetDiamondDateFont());
        currentPreferences.SetDiamondColor(defaultPreferences.GetDiamondColor());
        currentPreferences.SetDiamondCustomColor(defaultPreferences.GetDiamondCustomColor());
        
        currentPreferences.SetDawnHour(defaultPreferences.GetDawnHour(false));
        currentPreferences.SetDawnMinute(defaultPreferences.GetDawnMinute(false));
        currentPreferences.SetDuskHour(defaultPreferences.GetDuskHour(false));
        currentPreferences.SetDuskMinute(defaultPreferences.GetDuskMinute(false));
        currentPreferences.SetUseLocalDawnDuskTime(defaultPreferences.GetUseLocalDawnDuskTime());
        
        currentPreferences.SetPlaySounds(defaultPreferences.GetPlaySounds());
        currentPreferences.SetVolume(defaultPreferences.GetVolume());
        currentPreferences.SetPlayDawnSound(defaultPreferences.GetPlayDawnSound());
        currentPreferences.SetPlayDuskSound(defaultPreferences.GetPlayDuskSound());
        currentPreferences.SetDawnSound(defaultPreferences.GetDawnSound());
        currentPreferences.SetDuskSound(defaultPreferences.GetDuskSound());
        
        currentPreferences.SetPlayBellToll(defaultPreferences.GetPlayBellToll());
        
        currentPreferences.SetPlayKerchunkSound(defaultPreferences.GetPlayKerchunkSound());
        currentPreferences.SetKerchunkFrequencyIndex(defaultPreferences.GetKerchunkFrequencyIndex());
        
        currentPreferences.SetEnableKerchunkVibration(defaultPreferences.GetEnableKerchunkVibration());
        currentPreferences.SetKerchunkVibrationFrequencyIndex(defaultPreferences.GetKerchunkVibrationFrequencyIndex());
        currentPreferences.SetKerchunkVibrationStrength(defaultPreferences.GetKerchunkVibrationStrength());
        currentPreferences.SetSilentTimes(defaultPreferences.GetSilentTimes());
    }
    
    OnPageChangeListener viewPagerOnPageChangeListener = new ViewPager.OnPageChangeListener()
    {
        @Override
        public void onPageSelected(int position)
        {
            // on changing the page, make respected tab selected
            actionBar.setSelectedNavigationItem(position);
        }

        @Override
        public void onPageScrolled(int arg0, float arg1, int arg2){}
        @Override
        public void onPageScrollStateChanged(int arg0){}
    };

	public void onTabSelected(Tab tab, FragmentTransaction ft)
	{
		
		viewPager.setCurrentItem(tab.getPosition());
	}

	@Override
	public void onTabSelected(Tab tab, androidx.fragment.app.FragmentTransaction arg1)
	{
		viewPager.setCurrentItem(tab.getPosition());
	}

	public void onTabReselected(Tab tab, FragmentTransaction ft){}
	@Override
	public void onTabReselected(Tab arg0, androidx.fragment.app.FragmentTransaction arg1){}
	public void onTabUnselected(Tab tab, FragmentTransaction ft){}
	@Override
	public void onTabUnselected(Tab arg0, androidx.fragment.app.FragmentTransaction arg1){}
}

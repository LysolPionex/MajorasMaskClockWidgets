package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TimePicker;
import android.widget.Toast;
import android.widget.TimePicker.OnTimeChangedListener;

import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;

public class BehaviorConfigFragment extends Fragment
{
    MMCWPreferences preferences;
    MajorasMaskClockWidgetConfig mHostActivity;
    int mAppWidgetID = 0;
    Context mContext;
    View mRootView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        mRootView = inflater.inflate(R.layout.behavior_config, container, false);
        mContext = mRootView.getContext();

        mHostActivity = (MajorasMaskClockWidgetConfig)getActivity();
        mAppWidgetID = mHostActivity.GetAppWidgetID();
        
        if(mAppWidgetID == 0)
        {
        	Toast.makeText(mContext, "Behavior Widget ID:??", Toast.LENGTH_LONG).show();
        }
        
        preferences = new MMCWPreferences(mHostActivity, mAppWidgetID);

        final CheckBox useLocalDawnDuskTimeCheckBox = (CheckBox) mRootView.findViewById(R.id.useLocalDawnDuskTime);
        final TimePicker dawnTimePicker = (TimePicker) mRootView.findViewById(R.id.dawnTimePicker);
        final TimePicker duskTimePicker = (TimePicker) mRootView.findViewById(R.id.duskTimePicker);
        final Button okButton = (Button) mRootView.findViewById(R.id.okconfig);
        
        /****************************************************
         *  set the initial states based on the preferences *
         ****************************************************/
        if(!preferences.GetWidgetSetup())    //if the user is re-opening the config screen, use the widget's preferences
        {
            MajorasMaskClockWidgetConfig.SetThisWidgetsDefaultPreferences(mContext, mAppWidgetID);
        }

        useLocalDawnDuskTimeCheckBox.setChecked(preferences.GetUseLocalDawnDuskTime());
        dawnTimePicker.setCurrentHour(preferences.GetDawnHour());
        dawnTimePicker.setCurrentMinute(preferences.GetDawnMinute());
        duskTimePicker.setCurrentHour(preferences.GetDuskHour());
        duskTimePicker.setCurrentMinute(preferences.GetDuskMinute());
        
        
        //update any view that need updating here.  So far none are needed
        UpdateViewsVisibility(preferences);
        
        //setup the listeners
        useLocalDawnDuskTimeCheckBox.setOnCheckedChangeListener(useLocalDawnDuskTimeCheckBoxOnCheckedChangeListener);
        useLocalDawnDuskTimeCheckBox.setOnClickListener(useLocalDawnDuskTimeOnClickListener);
        dawnTimePicker.setOnTimeChangedListener(dawnOnTimeChangedListener);
        duskTimePicker.setOnTimeChangedListener(duskOnTimeChangedListener);
        okButton.setOnClickListener(okButtonClickListener);
        
        return mRootView;
    }
    
    /*************
     * Listeners *
     *************/
    CompoundButton.OnCheckedChangeListener useLocalDawnDuskTimeCheckBoxOnCheckedChangeListener = new CompoundButton.OnCheckedChangeListener()
    {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
            mHostActivity.tempPrefs.useLocalDawnDuskTime = isChecked;
            UpdateViewsVisibility(new MMCWPreferences(mHostActivity, mAppWidgetID));
        }
    };

    OnClickListener useLocalDawnDuskTimeOnClickListener = new OnClickListener()
    {
        public void onClick(View v) {
            return;
        }
    };

    OnTimeChangedListener dawnOnTimeChangedListener = new OnTimeChangedListener()
    {
        public void onTimeChanged(TimePicker view, int hourOfDay, int minute)
        {
            TimePicker dawnTimePicker = (TimePicker)mRootView.findViewById(R.id.dawnTimePicker);
            if(dawnTimePicker.isEnabled())
            {
                mHostActivity.tempPrefs.dawnHour = hourOfDay;
                mHostActivity.tempPrefs.dawnMinute = minute;
            }
        }
    };
    
    OnTimeChangedListener duskOnTimeChangedListener = new OnTimeChangedListener()
    {
        @Override
        public void onTimeChanged(TimePicker view, int hourOfDay, int minute)
        {
            TimePicker duskTimePicker = (TimePicker)mRootView.findViewById(R.id.duskTimePicker);
            if(duskTimePicker.isEnabled())
            {
                mHostActivity.tempPrefs.duskHour = hourOfDay;
        	    mHostActivity.tempPrefs.duskMinute = minute;
            }
        }
    };

    OnClickListener okButtonClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            mHostActivity.mainOK(v);
        }
    };
    
    void UpdateViewsVisibility(MMCWPreferences preferences)
    {
        final CheckBox useLocalDawnDuskTimeCheckBox = (CheckBox) mRootView.findViewById(R.id.useLocalDawnDuskTime);

        if(preferences.GetWidgetType() == MMCW.WidgetType.Normal.ordinal())
        {
            mRootView.findViewById(R.id.willNotAffectHUDGraphicsOnlyAffectsSoundTextView).setVisibility(View.GONE); //this just informs the user that these are only for sound
        }

        if(useLocalDawnDuskTimeCheckBox.isChecked())
        {
            //disable the time pickers and set their times to the local dawn/dusk times
            TimePicker dawnTimePicker = (TimePicker)mRootView.findViewById(R.id.dawnTimePicker);
            dawnTimePicker.setEnabled(false);
            dawnTimePicker.setCurrentHour(preferences.GetLocalDawnHour());
            dawnTimePicker.setCurrentMinute(preferences.GetLocalDawnMinute());

            TimePicker duskTimePicker = (TimePicker)mRootView.findViewById(R.id.duskTimePicker);
            duskTimePicker.setEnabled(false);
            duskTimePicker.setCurrentHour(preferences.GetLocalDuskHour());
            duskTimePicker.setCurrentMinute(preferences.GetLocalDuskMinute());
        }
        else
        {
            //enable the time pickers and set the times to the previously set dawn/dusk times
            TimePicker dawnTimePicker = (TimePicker)mRootView.findViewById(R.id.dawnTimePicker);
            dawnTimePicker.setEnabled(true);
            dawnTimePicker.setCurrentHour(preferences.GetDawnHour(false));
            dawnTimePicker.setCurrentMinute(preferences.GetDawnMinute(false));

            TimePicker duskTimePicker = (TimePicker)mRootView.findViewById(R.id.duskTimePicker);
            duskTimePicker.setEnabled(true);
            duskTimePicker.setCurrentHour(preferences.GetDuskHour(false));
            duskTimePicker.setCurrentMinute(preferences.GetDuskMinute(false));
        }
    }
}

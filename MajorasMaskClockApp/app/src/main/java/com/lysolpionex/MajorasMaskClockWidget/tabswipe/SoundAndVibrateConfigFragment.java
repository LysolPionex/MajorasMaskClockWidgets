package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.common.SilentTime;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.CompoundButton.OnCheckedChangeListener;
import android.widget.SeekBar.OnSeekBarChangeListener;

import java.io.IOException;
import java.util.ArrayList;

public class SoundAndVibrateConfigFragment extends Fragment
{
	MMCWPreferences preferences;
	MajorasMaskClockWidgetConfig mHostActivity;
    int mAppWidgetID = 0;
    Context mContext;
    View mRootView;
    AlertDialog m_AddSilentHoursDialog;
    ArrayList<SilentTime> m_SilentTimes;

    //TODO: these need to be removed and made part of the dialog somehow
    private boolean m_Editing;
    private TextView m_CurrentSilentTimeTextView;

    @Override
    public void onDestroy()
    {
        if(m_AddSilentHoursDialog.isShowing())
        {
            m_AddSilentHoursDialog.dismiss();
        }

        super.onDestroy();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        mRootView = inflater.inflate(R.layout.sound_config, container, false);
        mContext = mRootView.getContext();
         
        mHostActivity = (MajorasMaskClockWidgetConfig)getActivity();
        mAppWidgetID = mHostActivity.GetAppWidgetID();
        
        if(mAppWidgetID == 0)
        {
        	Toast.makeText(mContext, "Behavior Widget ID:??", Toast.LENGTH_LONG).show();
        }

        preferences = new MMCWPreferences(mHostActivity, mAppWidgetID);
        
        final CheckBox playSoundsCheckBox = (CheckBox) mRootView.findViewById(R.id.playSoundsCheckBox);
        final SeekBar volumeSeekbar = (SeekBar) mRootView.findViewById(R.id.volumeSeekbar);
        final Spinner dawnSoundSpinner = (Spinner) mRootView.findViewById(R.id.dawnSoundSpinner);
        final Spinner duskSoundSpinner = (Spinner) mRootView.findViewById(R.id.duskSoundSpinner);

        final CheckBox playBellTollCheckBox = (CheckBox) mRootView.findViewById(R.id.playBellTollCheckBox);
        
        final CheckBox playKerchunkCheckBox = (CheckBox) mRootView.findViewById(R.id.playKeychunkCheckBox);
        final Spinner kerchunkFreqSpinner = (Spinner) mRootView.findViewById(R.id.kerchunkFreqSpinner);
        
        final CheckBox enableKerchunkVibrationCheckBox = (CheckBox) mRootView.findViewById(R.id.enableVibrationCheckBox);
        final Spinner kerchunkVibrationFreqSpinner = (Spinner) mRootView.findViewById(R.id.kerchunkVibrationFreqSpinner);
        final SeekBar kerchunkVibrationStrengthSeekbar = (SeekBar) mRootView.findViewById(R.id.kerchunkVibrationSeekbar);
        final Button okButton = (Button) mRootView.findViewById(R.id.okconfig);
        final Button addSilentTimeButton = (Button) mRootView.findViewById(R.id.addSilentTimeButton);

        /****************************************************
         *  set the initial states based on the preferences *
         ****************************************************/
        if(!preferences.GetWidgetSetup())    //if the user is re-opening the config screen, use the widget's preferences
        {
            MajorasMaskClockWidgetConfig.SetThisWidgetsDefaultPreferences(mContext, mAppWidgetID);
        }
        
        playSoundsCheckBox.setChecked(preferences.GetPlaySounds());
        volumeSeekbar.setProgress((int)(preferences.GetVolume() * 100));
        dawnSoundSpinner.setSelection(preferences.GetDawnSound());
        duskSoundSpinner.setSelection(preferences.GetDuskSound());
        playBellTollCheckBox.setChecked(preferences.GetPlayBellToll());
        playKerchunkCheckBox.setChecked(preferences.GetPlayKerchunkSound());
        kerchunkFreqSpinner.setSelection(preferences.GetKerchunkFrequencyIndex());
        enableKerchunkVibrationCheckBox.setChecked(preferences.GetEnableKerchunkVibration());
        kerchunkVibrationFreqSpinner.setSelection(preferences.GetKerchunkVibrationFrequencyIndex());
        kerchunkVibrationStrengthSeekbar.setProgress(preferences.GetKerchunkVibrationStrength());

        updateViewsVisibility();    //hide/unhide views based on the preferences
        
        playSoundsCheckBox.setOnCheckedChangeListener(playSoundsCheckBoxOnCheckedChangeListener);
        playSoundsCheckBox.setOnClickListener(playSoundsCheckBoxOnClickListener);
        volumeSeekbar.setOnSeekBarChangeListener(volumeSeekbarOnChangeListener);
        dawnSoundSpinner.setOnItemSelectedListener(dawnSoundSpinnerOnItemSelectedListener);
        duskSoundSpinner.setOnItemSelectedListener(duskSoundSpinnerOnItemSelectedListener);
        playBellTollCheckBox.setOnCheckedChangeListener(playBellTollCheckBoxOnCheckedChangeListener);
        playBellTollCheckBox.setOnClickListener(playBellTollCheckBoxOnClickListener);
        playKerchunkCheckBox.setOnCheckedChangeListener(playKerchunkCheckBoxOnCheckedChangeListener);
        playKerchunkCheckBox.setOnClickListener(playKerchunkCheckBoxOnClickListener);
        kerchunkFreqSpinner.setOnItemSelectedListener(kerchunkFreqSpinnerOnItemSelectedListener);
        enableKerchunkVibrationCheckBox.setOnCheckedChangeListener(enableKerchunkVibrationCheckBoxOnCheckedChangeListener);
        enableKerchunkVibrationCheckBox.setOnClickListener(enableKerchunkVibrationCheckBoxOnClickListener);
        kerchunkVibrationFreqSpinner.setOnItemSelectedListener(kerchunkVibrationFreqSpinnerOnItemSelectedListener);
        kerchunkVibrationStrengthSeekbar.setOnSeekBarChangeListener(kerchunkVibrationStrengthSeekbarOnSeekBarChangeListener);
        okButton.setOnClickListener(okButtonClickListener);

        //setup the silent time dialog stuff
        addSilentTimeButton.setOnClickListener(addSilentTimeButtonClickListener);

        SetupAddSilentTimeDialog();

        AddInitialSilentTimesAndSilentTimeTextViews();

        return mRootView;
    }

    void WriteSilentTimesToPreferences()
    {
        String silentTimesXML = "";

        for (SilentTime silentTime : m_SilentTimes)
        {
            silentTimesXML += silentTime.toXML();
        }
        mHostActivity.tempPrefs.silentTimes = silentTimesXML;
    }

    void AddInitialSilentTimesAndSilentTimeTextViews()
    {
        m_SilentTimes = SilentTime.ParseSilentTimes(preferences.GetSilentTimes());

        boolean greyBackground = true;

        int silentTimeIndex = 0;

        for(SilentTime silentTime : m_SilentTimes)
        {
            AddSilentTimeTextView(silentTime, silentTimeIndex++, greyBackground);

            greyBackground = !greyBackground;   //alternate colors to easily distinguish the silent times
        }
    }

    void AddSilentTimeAndSilentTimeTextView(SilentTime silentTime)
    {
        AddSilentTimeAndSilentTimeTextView(silentTime, IsGrey(m_SilentTimes.size()));
    }

    private boolean IsGrey(int index)   //they alternate grey, clear to help distinguish the SilentTimes
    {
        return index % 2 == 0;
    }

    private void SetBackgroundColor(TextView view, boolean isGrey)
    {
        if(isGrey)
        {
            view.setBackgroundColor(mContext.getResources().getColor(R.color.transparent_grey));
        }
        else
        {
            view.setBackgroundColor(0);
        }
    }

    void AddSilentTimeAndSilentTimeTextView(SilentTime silentTime, boolean greyBackground)
    {
        m_SilentTimes.add(silentTime);

        AddSilentTimeTextView(silentTime, m_SilentTimes.size() - 1, greyBackground);
    }

    void AddSilentTimeTextView(SilentTime silentTime, int id, boolean grayBackground)
    {
        TextView silentTimeTextView = new TextView(mContext);

        silentTimeTextView.setId(id);

        SetBackgroundColor(silentTimeTextView, grayBackground);

        silentTimeTextView.setLines(2);
        silentTimeTextView.setText(silentTime.HumanReadableString(mContext.getResources()));
        silentTimeTextView.setHeight(Utils.ScaledPixels(mContext, 40));
        silentTimeTextView.setOnClickListener(silentTimeTextViewOnClickListener);
        silentTimeTextView.setOnLongClickListener(silentTimeTextViewOnLongClickListener);

        LinearLayout linearLayout = (LinearLayout) mRootView.findViewById(R.id.soundConfigLinearLayout);

        linearLayout.addView(silentTimeTextView);
        linearLayout.requestChildFocus(silentTimeTextView, silentTimeTextView);
    }

    private void SetupAddSilentTimeDialog()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        LayoutInflater inflater = mHostActivity.getLayoutInflater();
        builder.setView(inflater.inflate(R.layout.add_silent_time_dialog, null));
        builder.setPositiveButton("OK", editSilentTimeDialogOKButtonClickListener);
        m_AddSilentHoursDialog = builder.create();
    }


    //TODO: these methods need to somehow go into a class that extends AlertDialog
    //I tried to do it (change 1a62c19), but couldn't make it work (Class cast exception at builder.create())
    public boolean IsEditing() { return m_Editing; }

    public void SetAdding()
    {
        m_Editing = false;

        final CheckBox sundayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.sundaySilentCheckBox);
        final CheckBox mondayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.mondaySilentCheckBox);
        final CheckBox tuesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.tuesdaySilentCheckBox);
        final CheckBox wednesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.wednesdaySilentCheckBox);
        final CheckBox thursdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.thursdaySilentCheckBox);
        final CheckBox fridayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.fridaySilentCheckBox);
        final CheckBox saturdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.saturdaySilentCheckBox);

        final TimePicker startTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.startSilentTimePicker);
        final TimePicker endTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.endSilentTimePicker);

        final CheckBox vibrationEnabledCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.vibrationEnabledSilentTimeCheckBox);

        //make sure everything is defaulted
        sundayCheckBox.setChecked(false);
        mondayCheckBox.setChecked(false);
        tuesdayCheckBox.setChecked(false);
        wednesdayCheckBox.setChecked(false);
        thursdayCheckBox.setChecked(false);
        fridayCheckBox.setChecked(false);
        saturdayCheckBox.setChecked(false);

        startTimePicker.setCurrentHour(0);
        startTimePicker.setCurrentMinute(0);
        endTimePicker.setCurrentHour(0);
        endTimePicker.setCurrentMinute(0);

        vibrationEnabledCheckBox.setChecked(false);
    }

    public void SetEditing(TextView silentTimeView)
    {
        m_Editing = true;   //otherwise we are just adding a new one.
        m_CurrentSilentTimeTextView = silentTimeView;

        SilentTime silentTime = m_SilentTimes.get(m_CurrentSilentTimeTextView.getId());

        final CheckBox sundayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.sundaySilentCheckBox);
        final CheckBox mondayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.mondaySilentCheckBox);
        final CheckBox tuesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.tuesdaySilentCheckBox);
        final CheckBox wednesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.wednesdaySilentCheckBox);
        final CheckBox thursdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.thursdaySilentCheckBox);
        final CheckBox fridayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.fridaySilentCheckBox);
        final CheckBox saturdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.saturdaySilentCheckBox);

        final TimePicker startTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.startSilentTimePicker);
        final TimePicker endTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.endSilentTimePicker);

        final CheckBox vibrationEnabledCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.vibrationEnabledSilentTimeCheckBox);

        sundayCheckBox.setChecked(silentTime.IsSunday());
        mondayCheckBox.setChecked(silentTime.IsMonday());
        tuesdayCheckBox.setChecked(silentTime.IsTuesday());
        wednesdayCheckBox.setChecked(silentTime.IsWednesday());
        thursdayCheckBox.setChecked(silentTime.IsThursday());
        fridayCheckBox.setChecked(silentTime.IsFriday());
        saturdayCheckBox.setChecked(silentTime.IsSaturday());

        startTimePicker.setCurrentHour(silentTime.StartHour());
        startTimePicker.setCurrentMinute(silentTime.StartMinute());
        endTimePicker.setCurrentHour(silentTime.EndHour());
        endTimePicker.setCurrentMinute(silentTime.EndMinute());

        vibrationEnabledCheckBox.setChecked(silentTime.IsVibration());
    }

    public SilentTime GetSilentTimeFromSilentTimeEditDialog()
    {
        final CheckBox sundayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.sundaySilentCheckBox);
        final CheckBox mondayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.mondaySilentCheckBox);
        final CheckBox tuesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.tuesdaySilentCheckBox);
        final CheckBox wednesdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.wednesdaySilentCheckBox);
        final CheckBox thursdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.thursdaySilentCheckBox);
        final CheckBox fridayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.fridaySilentCheckBox);
        final CheckBox saturdayCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.saturdaySilentCheckBox);

        final TimePicker startTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.startSilentTimePicker);
        final TimePicker endTimePicker = (TimePicker)  m_AddSilentHoursDialog.findViewById(R.id.endSilentTimePicker);

        final CheckBox vibrationEnabledCheckBox = (CheckBox)  m_AddSilentHoursDialog.findViewById(R.id.vibrationEnabledSilentTimeCheckBox);

        SilentTime silentTime = new SilentTime(sundayCheckBox.isChecked(), mondayCheckBox.isChecked(), tuesdayCheckBox.isChecked(), wednesdayCheckBox.isChecked(),
                thursdayCheckBox.isChecked(), fridayCheckBox.isChecked(), saturdayCheckBox.isChecked(),
                startTimePicker.getCurrentHour(), startTimePicker.getCurrentMinute(),
                endTimePicker.getCurrentHour(), endTimePicker.getCurrentMinute(),
                vibrationEnabledCheckBox.isChecked());

        return silentTime;
    }



    /*************
     * Listeners *
     *************/
    OnCheckedChangeListener playSoundsCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
            mHostActivity.tempPrefs.playSounds = isChecked;                        
            updateViewsVisibility();
        }
    };
                
    OnClickListener playSoundsCheckBoxOnClickListener = new OnClickListener()
    {
        public void onClick(View v) {
            return;
        }
    };

    OnSeekBarChangeListener volumeSeekbarOnChangeListener = new OnSeekBarChangeListener()
    {
        @Override
        public void onStopTrackingTouch(SeekBar seekBar)
        {
            float volume = seekBar.getProgress() / 100.0f;      //range is 0-100, we scale it to 0-1
            Log.d(MMCW.LogTag(), "Volume: " + volume);
            //give them a sample of the volume
            Utils.PlaySoundTest(mContext, volume);

            mHostActivity.tempPrefs.volume = volume;
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {}
    };
    
    OnCheckedChangeListener playDawnCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
        	mHostActivity.tempPrefs.playDawnSound = isChecked;
        }
    };
    
    OnClickListener playDawnCheckBoxOnClickListener = new OnClickListener()
    {

        public void onClick(View v) {
            return;
        }
    };
    
    OnCheckedChangeListener playDuskCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
        	mHostActivity.tempPrefs.playDuskSound = isChecked;
        }
    };
    
    OnClickListener playDuskCheckBoxOnClickListener = new OnClickListener()
    {
        public void onClick(View v) {
            return;
        }
    };
    
    OnItemSelectedListener dawnSoundSpinnerOnItemSelectedListener = new OnItemSelectedListener()
    {
        @Override
        public void onItemSelected(AdapterView<?> arg0, View arg1, int position, long arg3)
        {
            mHostActivity.tempPrefs.dawnSound = position;
            mHostActivity.tempPrefs.playDawnSound = position != MMCW.DawnSound.NONE.ordinal();  //playDawnSound is only false when the position is NONE (0)
        }
        @Override
        public void onNothingSelected(AdapterView<?> arg0) {}
    };
    
    OnItemSelectedListener duskSoundSpinnerOnItemSelectedListener = new OnItemSelectedListener()
    {
        @Override
        public void onItemSelected(AdapterView<?> arg0, View arg1, int position, long arg3)
        {
            mHostActivity.tempPrefs.duskSound = position;
            mHostActivity.tempPrefs.playDuskSound = position != MMCW.DuskSound.NONE.ordinal();  //playDuskSound is only false when the position is NONE (0)
        }
        @Override
        public void onNothingSelected(AdapterView<?> arg0) {}
    };
    
    OnCheckedChangeListener playBellTollCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
            mHostActivity.tempPrefs.playBellToll = isChecked;
        }
    };
    
    OnClickListener playBellTollCheckBoxOnClickListener = new OnClickListener()
    {
        public void onClick(View v) {
            return;
        }
    };
    
    OnCheckedChangeListener playKerchunkCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
        	mHostActivity.tempPrefs.playKerchunkSound = isChecked;
            updateViewsVisibility();
        }
    };
    
    OnClickListener playKerchunkCheckBoxOnClickListener = new OnClickListener()
    {
        public void onClick(View v) {
            return;
        }
    };
    
    OnItemSelectedListener kerchunkFreqSpinnerOnItemSelectedListener = new OnItemSelectedListener()
    {
        public void onItemSelected(AdapterView<?> arg0, View v, int position, long id)
        {
        	mHostActivity.tempPrefs.kerchunkFrequencyIndex = position;
        }
        public void onNothingSelected(AdapterView<?> arg0) {}
    };
    
    OnCheckedChangeListener enableKerchunkVibrationCheckBoxOnCheckedChangeListener = new OnCheckedChangeListener()
    {        
        @Override
        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked)
        {
        	mHostActivity.tempPrefs.enableKerchunkVibration = isChecked;
            updateViewsVisibility();
        }
    };
    
    OnClickListener enableKerchunkVibrationCheckBoxOnClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v){
            return;
        }
    };
    
    OnItemSelectedListener kerchunkVibrationFreqSpinnerOnItemSelectedListener = new OnItemSelectedListener()
    {

        @Override
        public void onItemSelected(AdapterView<?> arg0, View arg1, int position, long arg3)
        {
        	mHostActivity.tempPrefs.kerchunkVibrationFrequencyIndex = position;
        }
        @Override
        public void onNothingSelected(AdapterView<?> arg0) {}
    };

    OnSeekBarChangeListener kerchunkVibrationStrengthSeekbarOnSeekBarChangeListener = new OnSeekBarChangeListener()
    {
        
        @Override
        public void onStopTrackingTouch(SeekBar seekBar)
        {
            int vibrationStrength = seekBar.getProgress();      //max is 100, but that might be different from the actual vibration duration
            Utils.KerchunkVibrate(getActivity(), vibrationStrength);
            mHostActivity.tempPrefs.kerchunkVibrationStrength = vibrationStrength;
        }
        
        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {}
        @Override
        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {}
    };
    
    OnClickListener okButtonClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            mHostActivity.mainOK(v);
        }
    };

    OnClickListener addSilentTimeButtonClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View view)
        {
            m_AddSilentHoursDialog.show();
            SetAdding();
        }
    };

    View.OnClickListener silentTimeTextViewOnClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View view)
        {
            if(view instanceof TextView)
            {
                m_AddSilentHoursDialog.show();
                SetEditing((TextView) view);
            }
            else
            {
                Log.e(MMCW.LogTag(), "This listener should not be called by anything but a TextView!!");
            }
        }
    };

    DialogInterface.OnClickListener editSilentTimeDialogOKButtonClickListener = new DialogInterface.OnClickListener()
    {
        public void onClick(DialogInterface dialogInterface, int which)
        {
            if (IsEditing())
            {
                //edit the existing SilentTime and View
                m_SilentTimes.set(m_CurrentSilentTimeTextView.getId(), GetSilentTimeFromSilentTimeEditDialog());
                SilentTime thisSilentTime = m_SilentTimes.get(m_CurrentSilentTimeTextView.getId());
                m_CurrentSilentTimeTextView.setText(thisSilentTime.HumanReadableString(mContext.getResources()));
            }
            else
            {
                AddSilentTimeAndSilentTimeTextView(GetSilentTimeFromSilentTimeEditDialog());
            }

            WriteSilentTimesToPreferences();
        }
    };


    //long press (to delete)
    View.OnLongClickListener silentTimeTextViewOnLongClickListener = new View.OnLongClickListener()
    {
        @Override
        public boolean onLongClick(View view)
        {
            SilentTime silentTime = m_SilentTimes.get(view.getId());

            //re-build the preferences

            //remove the corresponding view from the layout
            final LinearLayout parent = (LinearLayout) view.getParent();
            if(parent != null && parent instanceof LinearLayout)
            {
                Log.d(MMCW.LogTag(), "in parent <" + parent.toString() + ">...");

                for(int index = 0; index < parent.getChildCount(); ++index)
                {
                    Log.d(MMCW.LogTag(), "        child " + index + " <" + parent.getChildAt(index) + "> has id: " + parent.getChildAt(index).getId());
                }

                //reshuffle the view ids
                for(int i = view.getId() + 1; i < m_SilentTimes.size(); ++i)
                {
                    TextView textView = (TextView) parent.findViewById(i);

                    if(textView == null)
                    {
                        Log.d(MMCW.LogTag(), "textView is NULL!");
                    }

                    textView.setId(i-1);  //decrease the view id to match its new index in the array
                    SetBackgroundColor(textView, IsGrey(textView.getId()));
                }

                //remove the SilentTime from the array
                m_SilentTimes.remove(view.getId());

                //remove the view
                parent.removeView(view);
            }

            WriteSilentTimesToPreferences();

            return true;
        }
    };

    /**************************************************************
     * Hides/shows various preferences based on other preferences *
     **************************************************************/
    private void updateViewsVisibility()
    {
    	final CheckBox playSoundsCheckBox = (CheckBox) mRootView.findViewById(R.id.playSoundsCheckBox);
        final TextView volumeSeekbarPrompt = (TextView) mRootView.findViewById(R.id.volumeSeekbarPrompt);
        final SeekBar volumeSeekbar = (SeekBar) mRootView.findViewById(R.id.volumeSeekbar);
        final TextView dawnSoundText = (TextView) mRootView.findViewById(R.id.dawnSoundSpinnerPrompt);
        final Spinner dawnSoundSpinner = (Spinner) mRootView.findViewById(R.id.dawnSoundSpinner);
        final TextView duskSoundText = (TextView) mRootView.findViewById(R.id.duskSoundSpinnerPrompt);
        final Spinner duskSoundSpinner = (Spinner) mRootView.findViewById(R.id.duskSoundSpinner);
        final CheckBox playBellTollCheckBox = (CheckBox) mRootView.findViewById(R.id.playBellTollCheckBox);
        final CheckBox playKerchunkCheckBox = (CheckBox) mRootView.findViewById(R.id.playKeychunkCheckBox);
        final CheckBox enableKerchunkVibrationCheckBox = (CheckBox) mRootView.findViewById(R.id.enableVibrationCheckBox);
        final TextView kerchunkFreqSpinnerPrompt = (TextView) mRootView.findViewById(R.id.kerchunkFrequencySpinnerPrompt);
        final Spinner kerchunkFreqSpinner = (Spinner) mRootView.findViewById(R.id.kerchunkFreqSpinner);
        final TextView kerchunkVibrationFreqSpinnerPrompt = (TextView) mRootView.findViewById(R.id.kerchunkVibrationFrequencySpinnerPrompt);
        final Spinner kerchunkVibrationFreqSpinner = (Spinner) mRootView.findViewById(R.id.kerchunkVibrationFreqSpinner);
        final TextView kerchunkVibrationStrengthSeekbarPrompt = (TextView) mRootView.findViewById(R.id.kerchunkVibrationStrengthSeekbarPrompt);
        final SeekBar kerchunkVibrationStrengthSeekbar = (SeekBar) mRootView.findViewById(R.id.kerchunkVibrationSeekbar);
        
        if(!playSoundsCheckBox.isChecked())
        {
            volumeSeekbar.setVisibility(View.GONE);
            volumeSeekbarPrompt.setVisibility(View.GONE);
            dawnSoundText.setVisibility(View.GONE);
            dawnSoundSpinner.setVisibility(View.GONE);
            duskSoundText.setVisibility(View.GONE);
            duskSoundSpinner.setVisibility(View.GONE);
            playBellTollCheckBox.setVisibility(View.GONE);
            playKerchunkCheckBox.setVisibility(View.GONE);
            kerchunkFreqSpinnerPrompt.setVisibility(View.GONE);
            kerchunkFreqSpinner.setVisibility(View.GONE);
        }
        else
        {
            volumeSeekbar.setVisibility(View.VISIBLE);
            volumeSeekbarPrompt.setVisibility(View.VISIBLE);
            dawnSoundText.setVisibility(View.VISIBLE);
            dawnSoundSpinner.setVisibility(View.VISIBLE);
            duskSoundText.setVisibility(View.VISIBLE);
            duskSoundSpinner.setVisibility(View.VISIBLE);
            playBellTollCheckBox.setVisibility(View.VISIBLE);
            playKerchunkCheckBox.setVisibility(View.VISIBLE);
            
            if(playKerchunkCheckBox.isChecked())
            {
                kerchunkFreqSpinnerPrompt.setVisibility(View.VISIBLE);
                kerchunkFreqSpinner.setVisibility(View.VISIBLE);
            }
            else
            {
                kerchunkFreqSpinnerPrompt.setVisibility(View.GONE);
                kerchunkFreqSpinner.setVisibility(View.GONE);
            }
        }
        if(enableKerchunkVibrationCheckBox.isChecked())
        {
            kerchunkVibrationFreqSpinnerPrompt.setVisibility(View.VISIBLE);
            kerchunkVibrationFreqSpinner.setVisibility(View.VISIBLE);
            kerchunkVibrationStrengthSeekbarPrompt.setVisibility(View.VISIBLE);
            kerchunkVibrationStrengthSeekbar.setVisibility(View.VISIBLE);
        }
        else
        {
            kerchunkVibrationFreqSpinnerPrompt.setVisibility(View.GONE);
            kerchunkVibrationFreqSpinner.setVisibility(View.GONE);
            kerchunkVibrationStrengthSeekbarPrompt.setVisibility(View.GONE);
            kerchunkVibrationStrengthSeekbar.setVisibility(View.GONE);
        }
    }
}

package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Spinner;

import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

/**
 * Created by Administrator on 003 03.12.2015.
 */
public class NormalWidgetGraphicsConfigFragment extends GraphicsConfigFragment
{
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        mRootView = super.onCreateView(inflater, container, savedInstanceState);

        //only show what applies to this widget type
        mRootView.findViewById(R.id.clockStyleSpinnerPrompt).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.clockStyleSpinner).setVisibility(View.VISIBLE);

        //set the dialogs to the appropriate settings
        final Spinner clockStyleSpinner = (Spinner) mRootView.findViewById(R.id.clockStyleSpinner);
        clockStyleSpinner.setSelection(Utils.ClockStyleToSpinnerClockStylePosition(preferences.GetClockStyle()));
        clockStyleSpinner.setOnItemSelectedListener(clockStyleSpinnerOnItemSelectedListener);

        return mRootView;
    }

    AdapterView.OnItemSelectedListener clockStyleSpinnerOnItemSelectedListener = new AdapterView.OnItemSelectedListener()
    {
        public void onItemSelected(AdapterView<?> arg0, View v, int position, long id)
        {
            mHostActivity.tempPrefs.clockStyle = Utils.SpinnerClockStylePositionToClockStyle(position);
        }
        public void onNothingSelected(AdapterView<?> arg0) {}
    };
}

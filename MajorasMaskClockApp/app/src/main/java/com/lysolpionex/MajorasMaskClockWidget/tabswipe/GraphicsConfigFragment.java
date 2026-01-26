package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.ColorPanelView;
import com.lysolpionex.MajorasMaskClockWidget.common.ColorPickerView;
import com.lysolpionex.MajorasMaskClockWidget.common.ColorPickerView.OnColorChangedListener;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

public abstract class GraphicsConfigFragment extends Fragment
{
	MMCWPreferences preferences;
	MajorasMaskClockWidgetConfig mHostActivity;
    int mAppWidgetID = 0;
    Context mContext;
    View mRootView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        mRootView = inflater.inflate(R.layout.graphics_config, container, false);
        mContext = mRootView.getContext();

        mHostActivity = (MajorasMaskClockWidgetConfig)getActivity();
        mAppWidgetID = mHostActivity.GetAppWidgetID();
        
        if(mAppWidgetID == 0)
        {
        	Toast.makeText(mContext, "Behavior Widget ID:??", Toast.LENGTH_LONG).show();
        }

        preferences = new MMCWPreferences(mHostActivity, mAppWidgetID);
        
        /****************************************************
         *  set the initial states based on the preferences *
         ****************************************************/
        if(!preferences.GetWidgetSetup())    //if the user is re-opening the config screen, use the widget's preferences
        {
            MajorasMaskClockWidgetConfig.SetThisWidgetsDefaultPreferences(mContext, mAppWidgetID);
        }

        mRootView.findViewById(R.id.diamondDateFontSpinner).setVisibility(View.GONE);
        mRootView.findViewById(R.id.diamondDateFontSpinnerPrompt).setVisibility(View.GONE);

/*        if(preferences.GetWidgetType() == MMCW.WidgetType.Normal.ordinal())
        {
            final Spinner clockStyleSpinner = (Spinner) mRootView.findViewById(R.id.clockStyleSpinner);

            clockStyleSpinner.setSelection(Utils.ClockStyleToSpinnerClockStylePosition(preferences.GetClockStyle()));

            //setup the listeners
            clockStyleSpinner.setOnItemSelectedListener(clockStyleSpinnerOnItemSelectedListener);

            //normal widget doesn't use/need these
//            mRootView.findViewById(R.id.diamondDateFontSpinner).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.diamondDateFontSpinnerPrompt).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.diamondColorSpinner).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.diamondColorSpinnerPrompt).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.color_picker_view).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.old_color_panel).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.color_panel_arrow).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.new_color_panel).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.color_hex_edit_text).setVisibility(View.GONE);
        }
        if(preferences.GetWidgetType() == MMCW.WidgetType.HUD.ordinal())
        {
            final Spinner diamondDateFontSpinner = (Spinner) mRootView.findViewById(R.id.diamondDateFontSpinner);
            diamondDateFontSpinner.setSelection(preferences.GetDiamondDateFont());
            diamondDateFontSpinner.setOnItemSelectedListener(diamondDateFontSpinnerOnItemSelectedListener);

            final Spinner diamondColorSpinner = (Spinner) mRootView.findViewById(R.id.diamondColorSpinner);
            diamondColorSpinner.setSelection(preferences.GetDiamondColor());
            diamondColorSpinner.setOnItemSelectedListener(diamondColorSpinnerOnItemSelectedListener);
            
            final ColorPickerView colorPicker = (ColorPickerView) mRootView.findViewById(R.id.color_picker_view);
            colorPicker.setOnColorChangedListener(customDiamondColorSelectedListener);
            colorPicker.setColor(preferences.GetDiamondCustomColor());
            
            final ColorPanelView oldColorPanel = (ColorPanelView) mRootView.findViewById(R.id.old_color_panel);
            final ColorPanelView newColorPanel = (ColorPanelView) mRootView.findViewById(R.id.new_color_panel);
            final EditText colorHexEditText = (EditText) mRootView.findViewById(R.id.color_hex_edit_text);
            
            oldColorPanel.setColor(preferences.GetDiamondCustomColor());
            newColorPanel.setColor(preferences.GetDiamondCustomColor());
            
            colorHexEditText.setText(Utils.ColorIntToString(preferences.GetDiamondCustomColor()));
            colorHexEditText.addTextChangedListener(hexColorTextWatcher);
            
            if(preferences.GetDiamondColor() != MMCW.DiamondColor.CUSTOM.ordinal())
            {
                mRootView.findViewById(R.id.color_picker_view).setVisibility(View.GONE);
                mRootView.findViewById(R.id.old_color_panel).setVisibility(View.GONE);
                mRootView.findViewById(R.id.color_panel_arrow).setVisibility(View.GONE);
                mRootView.findViewById(R.id.new_color_panel).setVisibility(View.GONE);
                mRootView.findViewById(R.id.color_hex_edit_text).setVisibility(View.GONE);
            }
            else
            {
                mRootView.findViewById(R.id.color_picker_view).setVisibility(View.VISIBLE);
                mRootView.findViewById(R.id.old_color_panel).setVisibility(View.VISIBLE);
                mRootView.findViewById(R.id.color_panel_arrow).setVisibility(View.VISIBLE);
                mRootView.findViewById(R.id.new_color_panel).setVisibility(View.VISIBLE);
                mRootView.findViewById(R.id.color_hex_edit_text).setVisibility(View.VISIBLE);
            }

            //the HUD widget doesn't use/need these
//            mRootView.findViewById(R.id.clockStyleSpinnerPrompt).setVisibility(View.GONE);
//            mRootView.findViewById(R.id.clockStyleSpinner).setVisibility(View.GONE);
        }
*/
        //everyone likes the ok button!
        final Button okButton = (Button) mRootView.findViewById(R.id.okconfig);
        okButton.setOnClickListener(okButtonClickListener);
        
        //update any view that need updating here.  So far none are needed
        
        return mRootView;
    }

    OnClickListener okButtonClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v)
        {
            mHostActivity.mainOK(v);
        }
    };
}

package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;

import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.ColorPanelView;
import com.lysolpionex.MajorasMaskClockWidget.common.ColorPickerView;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;

/**
 * Created by Administrator on 003 03.12.2015.
 */
public class HUDWidgetGraphicsConfigFragment extends GraphicsConfigFragment
{
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        mRootView = super.onCreateView(inflater, container, savedInstanceState);

        //only show what applies to this widget type
//            mRootView.findViewById(R.id.diamondDateFontSpinner).setVisibility(View.VISIBLE);
//            mRootView.findViewById(R.id.diamondDateFontSpinnerPrompt).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.diamondColorSpinner).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.diamondColorSpinnerPrompt).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.color_picker_view).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.old_color_panel).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.color_panel_arrow).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.new_color_panel).setVisibility(View.VISIBLE);
        mRootView.findViewById(R.id.color_hex_edit_text).setVisibility(View.VISIBLE);

        if(preferences.GetDiamondColor() == MMCW.DiamondColor.CUSTOM.ordinal())
        {
            mRootView.findViewById(R.id.color_picker_view).setVisibility(View.VISIBLE);
            mRootView.findViewById(R.id.old_color_panel).setVisibility(View.VISIBLE);
            mRootView.findViewById(R.id.color_panel_arrow).setVisibility(View.VISIBLE);
            mRootView.findViewById(R.id.new_color_panel).setVisibility(View.VISIBLE);
            mRootView.findViewById(R.id.color_hex_edit_text).setVisibility(View.VISIBLE);
        }

        //set the dialogs to the appropriate settings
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

        return mRootView;
    }

    AdapterView.OnItemSelectedListener diamondColorSpinnerOnItemSelectedListener = new AdapterView.OnItemSelectedListener()
    {
        public void onItemSelected(AdapterView<?> arg0, View v, int position, long id)
        {
            mHostActivity.tempPrefs.diamondColor = position;

            if(position != MMCW.DiamondColor.CUSTOM.ordinal())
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
        }
        public void onNothingSelected(AdapterView<?> arg0) {}
    };

    AdapterView.OnItemSelectedListener diamondDateFontSpinnerOnItemSelectedListener = new AdapterView.OnItemSelectedListener()
    {
        public void onItemSelected(AdapterView<?> arg0, View v, int position, long id)
        {
            mHostActivity.tempPrefs.diamondDateFont = position;
        }
        public void onNothingSelected(AdapterView<?> arg0) {}
    };

    ColorPickerView.OnColorChangedListener customDiamondColorSelectedListener = new ColorPickerView.OnColorChangedListener()
    {
        @Override
        public void onColorChanged(int newColor)
        {
            mHostActivity.tempPrefs.diamondCustomColor = newColor;
            ((ColorPanelView)mRootView.findViewById(R.id.new_color_panel)).setColor(newColor);
            ((EditText)mRootView.findViewById(R.id.color_hex_edit_text)).setText(Utils.ColorIntToString(newColor));
        }
    };

    TextWatcher hexColorTextWatcher = new TextWatcher()
    {
        @Override
        public void afterTextChanged(Editable editable)
        {
            String text = editable.toString();

            //for this test, we remove the octothorpe, if it's there
            if(text.length() > 1 && text.charAt(0) == '#')
            {
                text = text.substring(1);
            }

            //then we take the raw hex chars and see if they work as a color string
            boolean isHex = text.matches("[0-9A-Fa-f]+");
            boolean isProperLength = text.length() == 6;

            if(isHex && isProperLength)
            {
                int theColor = Color.parseColor('#' + text);    //add the octothorpe back in
                mHostActivity.tempPrefs.diamondCustomColor = theColor;
                ((ColorPickerView)mRootView.findViewById(R.id.color_picker_view)).setColor(theColor);
                ((ColorPanelView)mRootView.findViewById(R.id.new_color_panel)).setColor(theColor);
            }
        }

        @Override
        public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) { }

        @Override
        public void onTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) { }

    };
}

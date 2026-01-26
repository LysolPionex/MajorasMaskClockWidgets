package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.util.Log;

public class TabsPagerAdapter extends FragmentPagerAdapter
{
    public static final int BehaviorTab = 0;
    public static final int SoundAndVibrateTab = 1;
    public static final int GraphicsTab = 2;
    public static final int DonationsTab = 3;

    protected int widgetType;

    private TabsPagerAdapter(FragmentManager fm)
    {
        super(fm);
    }

	public TabsPagerAdapter(FragmentManager fm, int widgetType)
	{
		super(fm);
        this.widgetType = widgetType;
	}

	@Override
	public Fragment getItem(int index)
	{
        if(widgetType == MMCW.WidgetType.Normal.ordinal())
        {
            switch (index)
            {
                case BehaviorTab:
                    return new BehaviorConfigFragment();
                case SoundAndVibrateTab:
                    return new SoundAndVibrateConfigFragment();
                case GraphicsTab:
                    return new NormalWidgetGraphicsConfigFragment();
                case DonationsTab:
                    return new DonateConfigFragment();
            }
        }
        else if(widgetType == MMCW.WidgetType.HUD.ordinal())
        {
            switch (index)
            {
                case BehaviorTab:
                    return new BehaviorConfigFragment();
                case SoundAndVibrateTab:
                    return new SoundAndVibrateConfigFragment();
                case GraphicsTab:
                    return new HUDWidgetGraphicsConfigFragment();
                case DonationsTab:
                    return new DonateConfigFragment();
            }
        }
        else
        {
            Log.e(MMCW.LogTag(), "Config Fragment Adapter Got a bad widget type (" + widgetType + ")!");
        }
		
		Log.e(MMCW.LogTag(), "Config Fragment Adapter returning null!");
		return null;
	}

	@Override
	public int getCount()
	{
		// TODO Make this a constant!!
		return 4;
	}

}

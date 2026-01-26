package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import android.widget.TimePicker.OnTimeChangedListener;

import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.common.Utils;
import com.lysolpionex.MajorasMaskClockWidget.util.IabHelper;
import com.lysolpionex.MajorasMaskClockWidget.util.IabResult;
import com.lysolpionex.MajorasMaskClockWidget.util.Inventory;
import com.lysolpionex.MajorasMaskClockWidget.util.Purchase;

public class DonateConfigFragment extends Fragment
{
    MMCWPreferences preferences;
    MajorasMaskClockWidgetConfig mHostActivity;
    int mAppWidgetID = 0;
    Context mContext;
    IabHelper mHelper;
    Inventory mInventory;
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)
    {
        View rootView = inflater.inflate(R.layout.donate_config, container, false);
        mContext = rootView.getContext();

        mHostActivity = (MajorasMaskClockWidgetConfig)getActivity();
        mAppWidgetID = ((MajorasMaskClockWidgetConfig)getActivity()).GetAppWidgetID();

        if(mAppWidgetID == 0)
        {
        	Toast.makeText(mContext, "Donate Widget ID:??", Toast.LENGTH_LONG).show();
        }
        
        preferences = new MMCWPreferences(mHostActivity, mAppWidgetID);
        
        /*********
         * in-app billing stuff
         *********/
        mHelper = new IabHelper(mContext, Utils.GetLicenseKey());
        mHelper.enableDebugLogging(true);
        
        //perform service binding
        mHelper.startSetup(new IabHelper.OnIabSetupFinishedListener(){
            public void onIabSetupFinished(IabResult result) {
                if (!result.isSuccess()){}            
                else
                {
                    // Hooray, IAB is fully set up!
                    mHelper.queryInventoryAsync( new IabHelper.QueryInventoryFinishedListener()
                    {
                        @Override
                        public void onQueryInventoryFinished(IabResult result, Inventory inv)
                        {
                            //query failed
                            if(result.isFailure())
                            {
                                Log.e(MMCW.LogTag(), "Query failed:"+result.getMessage());
                                return;
                            }
                            
                            //query succeeded
//                            Purchase adsHiddenPurchase = inv.getPurchase(MMCW.GetHideAdsAppID());
//                            mAdsHiddenPurchased = adsHiddenPurchase != null  && MMCW.VerifyPayload(inv.getPurchase(MMCW.GetHideAdsAppID()));
//                            
//                            if(mAdsHiddenPurchased)
//                            {
//                                setAdVisibility(View.GONE);
//                                preferences.SetAdsHidden(true);
//                            }
                            //TODO: Beedle pic saying "thank you!" 
                            
                            mInventory = inv;
                        }
                    } );
                }
            }
         });

        //donation and ok buttons
        final Button donateOneButton = (Button) rootView.findViewById(R.id.donateonebutton);
        final Button donateThreeButton = (Button) rootView.findViewById(R.id.donatethreebutton);
        final Button donateFiveButton = (Button) rootView.findViewById(R.id.donatefivebutton);
        final Button okButton = (Button) rootView.findViewById(R.id.okconfig);
        
        donateOneButton.setOnClickListener(donateOneButtonOnClickListener);
        donateThreeButton.setOnClickListener(donateThreeButtonOnClickListener);
        donateFiveButton.setOnClickListener(donateFiveButtonOnClickListener);
        okButton.setOnClickListener(okButtonClickListener);

        return rootView;
    }
    
    /*************
     * Listeners *
     *************/
    OnClickListener donateOneButtonOnClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v) 
        {
            donateClicked(v);
        }
    };
    
    OnClickListener donateThreeButtonOnClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v) 
        {
            donateClicked(v);
        }
    };

    OnClickListener donateFiveButtonOnClickListener = new OnClickListener()
    {
        @Override
        public void onClick(View v) 
        {
            donateClicked(v);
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
    
    @Override
    public void onDestroy() {
       super.onDestroy();
       
       if(mHelper != null)          //make sure we don't leave an open connection to the in-app billing service
       {
           try
           {
               mHelper.dispose();
           }
           catch(IllegalArgumentException illegalArgumentException)
           {
               illegalArgumentException.printStackTrace();
           }
           
           mHelper = null;
       }
    }
    
    public void donateClicked(View Source)
    {
//        if(MMCWPreferences.GetAdsHidden(mContext))      //this should never happen - 
//        {
//            Log.e(MMCW.LogTag(), "Ads are hidden, but the donate button was clicked!");
//            return;
//        }
        try
        {
        	if(Source.getId() == R.id.donateonebutton)
        	{
        		mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateOneAppID(), MMCW.RC_REQUEST, mPurchaseFinishedListener, MMCW.GetDonateOnePayload() );
        	}
        	else if(Source.getId() == R.id.donatethreebutton)
        	{
        		mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateThreeAppID(), MMCW.RC_REQUEST, mPurchaseFinishedListener, MMCW.GetDonateThreePayload() );
        	}
        	else if(Source.getId() == R.id.donatefivebutton)
        	{
        		mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateFiveAppID(), MMCW.RC_REQUEST, mPurchaseFinishedListener, MMCW.GetDonateFivePayload() );
        	}
        	else
        	{
        		Toast.makeText(mContext, "That button does not work yet.", Toast.LENGTH_LONG).show();
        	}
        }
        catch(IllegalStateException illegalStateException)
        {
            illegalStateException.printStackTrace();
            Toast.makeText(mContext, "In-app Billing not supported or not setup properly.", Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data)
    {
        //Pass on the activity result to the helper for handling
        if(!mHelper.handleActivityResult(requestCode, resultCode, data))
        {
            //not handled, so handle it ourselves (here's where you'd
            //perform any handling of activity results not related to in-app
            //billing...
            super.onActivityResult(requestCode, resultCode, data);
        }
        else
        {
            Log.i(MMCW.LogTag(), "onActivityResult handled by IABUtil.");
        }
    }
    
 // Callback for when a purchase is finished
    IabHelper.OnIabPurchaseFinishedListener mPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener()
    {
        @Override
        public void onIabPurchaseFinished(IabResult result, Purchase purchase)
        {   
            if(!MMCW.VerifyPayload(purchase))
            {
                Log.d(MMCW.LogTag(), "Verification failed!");
                return;
            }
            
//            if(purchase.getSku() == MMCW.GetHideAdsAppID())
//            {
//                preferences.SetAdsHidden(true);
//                setAdVisibility(View.GONE);
//            }
            
            
        }
    };
}

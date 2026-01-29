package com.lysolpionex.MajorasMaskClockWidget.tabswipe;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.Purchase;
import com.lysolpionex.MajorasMaskClockWidget.common.MajorasMaskClockWidgetConfig;
import com.lysolpionex.MajorasMaskClockWidget.R;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCW;
import com.lysolpionex.MajorasMaskClockWidget.common.MMCWPreferences;
import com.lysolpionex.MajorasMaskClockWidget.util.IabHelper;

import java.util.List;

public class DonateConfigFragment extends Fragment
{
    MMCWPreferences preferences;
    MajorasMaskClockWidgetConfig mHostActivity;
    int mAppWidgetID = 0;
    Context mContext;
    IabHelper mHelper;
    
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
        mHelper = new IabHelper(mContext);

        //perform service binding
        mHelper.startSetup(new IabHelper.OnIabSetupFinishedListener(){
            @Override
            public void onIabSetupFinished(IabHelper.IabResult result) {
                if (!result.isSuccess()){}            
                else
                {
                    // Hooray, IAB is fully set up!
                    mHelper.queryPurchasesAsync(new IabHelper.OnQueryPurchasesFinishedListener() {
                        @Override
                        public void onQueryPurchasesFinished(IabHelper.IabResult result, List<Purchase> purchases) {
                            //query failed
                            if(!result.isSuccess())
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
    
    public void donateClicked(View Source) {
//        if(MMCWPreferences.GetAdsHidden(mContext))      //this should never happen - 
//        {
//            Log.e(MMCW.LogTag(), "Ads are hidden, but the donate button was clicked!");
//            return;
//        }
        try {
            if (Source.getId() == R.id.donateonebutton) {
                mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateOneAppID(), BillingClient.ProductType.INAPP, mPurchaseFinishedListener);
            } else if (Source.getId() == R.id.donatethreebutton) {
                mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateThreeAppID(), BillingClient.ProductType.INAPP, mPurchaseFinishedListener);
            } else if (Source.getId() == R.id.donatefivebutton) {
                mHelper.launchPurchaseFlow(mHostActivity, MMCW.GetDonateFiveAppID(), BillingClient.ProductType.INAPP, mPurchaseFinishedListener);
            } else {
                Toast.makeText(mContext, "That button does not work yet.", Toast.LENGTH_LONG).show();
            }
        } catch (IllegalStateException illegalStateException) {
            illegalStateException.printStackTrace();
            Toast.makeText(mContext, "In-app Billing not supported or not setup properly.", Toast.LENGTH_LONG).show();
        }
    }
    
 // Callback for when a purchase is finished
    IabHelper.OnIabPurchaseFinishedListener mPurchaseFinishedListener = new IabHelper.OnIabPurchaseFinishedListener()
    {
        @Override
        public void onIabPurchaseFinished(IabHelper.IabResult result, @Nullable com.android.billingclient.api.Purchase purchase) {
            if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                Log.d(MMCW.LogTag(), "Purchase failed: " + result.getMessage());
                return;
            }

            if (purchase == null) {
                Log.d(MMCW.LogTag(), "Purchase succeeded but no purchase object returned");
                return;
            }

            // No more manual payload verification needed — Billing Library handles integrity
            // If you still want extra checks (recommended), verify purchase token/order ID server-side later

/*            String sku = purchase.getProducts().get(0);  // Modern: getProducts() returns list

            // Example: handle "hide ads" donation
            if (sku.equals(MMCW.GetHideAdsAppID())) {
                // Grant the feature
                preferences.SetAdsHidden(true);
                setAdVisibility(View.GONE);  // or however you hide ads
                Log.d(MMCW.LogTag(), "Hide ads donation successful: " + sku);
            }
*/
        }
    };
}

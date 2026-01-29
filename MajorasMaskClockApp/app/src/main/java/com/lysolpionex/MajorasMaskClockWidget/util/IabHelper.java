package com.lysolpionex.MajorasMaskClockWidget.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.ArrayList;
import java.util.List;

public class IabHelper {

    private static final String TAG = "IabHelper";

    private final Context context;
    private BillingClient billingClient;
    private boolean setupDone = false;
    private boolean subscriptionsSupported = false;

    private OnIabSetupFinishedListener setupListener;
    private OnIabPurchaseFinishedListener purchaseListener;

    public void queryPurchasesAsync(final OnQueryPurchasesFinishedListener listener) {
        if (!setupDone || billingClient == null || !billingClient.isReady()) {
            listener.onQueryPurchasesFinished(
                    new IabResult(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED, "Billing not ready"),
                    new ArrayList<>()
            );
            return;
        }

        // Query INAPP purchases
        QueryPurchasesParams inappParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build();

        billingClient.queryPurchasesAsync(inappParams, (billingResult, inappPurchases) -> {
            if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                listener.onQueryPurchasesFinished(new IabResult(billingResult), new ArrayList<>());
                return;
            }

            // Also query SUBS (if you support subscriptions)
            QueryPurchasesParams subsParams = QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build();

            billingClient.queryPurchasesAsync(subsParams, (subsResult, subsPurchases) -> {
                List<Purchase> allPurchases = new ArrayList<>(inappPurchases);
                allPurchases.addAll(subsPurchases);

                // Use the first result code (INAPP) for simplicity
                IabResult finalResult = new IabResult(billingResult);
                listener.onQueryPurchasesFinished(finalResult, allPurchases);
            });
        });
    }

    public interface OnIabSetupFinishedListener {
        void onIabSetupFinished(IabResult result);
    }

    public interface OnIabPurchaseFinishedListener {
        void onIabPurchaseFinished(IabResult result, @Nullable Purchase purchase);
    }

    public IabHelper(Context ctx) {
        this.context = ctx.getApplicationContext();
    }

    public void startSetup(OnIabSetupFinishedListener listener) {
        this.setupListener = listener;
        logDebug("Starting setup");

        billingClient = BillingClient.newBuilder(context)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases()
                .build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
                int responseCode = billingResult.getResponseCode();
                logDebug("Setup finished. Response code: " + responseCode);

                setupDone = (responseCode == BillingClient.BillingResponseCode.OK);
                if (setupDone) {
                    // Check subscriptions support
                    billingClient.queryPurchasesAsync(
                            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
                            (result, list) -> subscriptionsSupported = result.getResponseCode() == BillingClient.BillingResponseCode.OK);
                }

                if (setupListener != null) {
                    setupListener.onIabSetupFinished(new IabResult(responseCode, billingResult.getDebugMessage()));
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                logDebug("Billing service disconnected");
                setupDone = false;
            }
        });
    }

    private final PurchasesUpdatedListener purchasesUpdatedListener = (billingResult, purchases) -> {
        if (purchaseListener != null) {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                for (Purchase purchase : purchases) {
                    purchaseListener.onIabPurchaseFinished(new IabResult(billingResult), purchase);
                }
            } else {
                purchaseListener.onIabPurchaseFinished(new IabResult(billingResult), null);
            }
        }
    };

    public void launchPurchaseFlow(Activity act, String productId, String productType, OnIabPurchaseFinishedListener listener) {
        this.purchaseListener = listener;
        if (!setupDone) {
            logError("launchPurchaseFlow: setup not done");
            if (listener != null) listener.onIabPurchaseFinished(new IabResult(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED, "Not setup"), null);
            return;
        }

        // Query product details first (required for launchBillingFlow)
        List<QueryProductDetailsParams.Product> products = new ArrayList<>();
        products.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(productType)
                .build());

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && !productDetailsList.isEmpty()) {
                ProductDetails details = productDetailsList.get(0);

                List<BillingFlowParams.ProductDetailsParams> paramsList = new ArrayList<>();
                paramsList.add(BillingFlowParams.ProductDetailsParams.newBuilder()
                                .setProductDetails(details)
                                .build());

                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(paramsList)
                        .build();

                billingClient.launchBillingFlow(act, flowParams);
            } else {
                if (listener != null) {
                    listener.onIabPurchaseFinished(new IabResult(billingResult), null);
                }
            }
        });
    }

    public void dispose() {
        logDebug("Disposing");
        if (billingClient != null && billingClient.isReady()) {
            billingClient.endConnection();
            billingClient = null;
        }
        setupDone = false;
        setupListener = null;
        purchaseListener = null;
    }

    // Add your own queryInventoryAsync, consumeAsync, etc. as needed later

    private void logDebug(String msg) {
        Log.d(TAG, msg);
    }

    private void logError(String msg) {
        Log.e(TAG, msg);
    }

    public interface OnQueryPurchasesFinishedListener {
        void onQueryPurchasesFinished(IabResult result, List<Purchase> purchases);
    }

    // You will also need a simple IabResult class (copy from old one or make minimal)
    public static class IabResult {
        private final int responseCode;
        private final String message;

        public IabResult(int code, String msg) {
            responseCode = code;
            message = msg;
        }

        public IabResult(@NonNull BillingResult billingResult) {
            this.responseCode = billingResult.getResponseCode();
            this.message = billingResult.getDebugMessage();
        }

        public int getResponseCode() { return responseCode; }
        public String getMessage() { return message; }
        public boolean isSuccess() { return responseCode == BillingClient.BillingResponseCode.OK; }
    }
}
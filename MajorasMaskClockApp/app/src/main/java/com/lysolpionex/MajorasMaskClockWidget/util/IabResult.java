/* Copyright (c) 2012 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.lysolpionex.MajorasMaskClockWidget.util;

import com.android.billingclient.api.BillingClient;

import org.jetbrains.annotations.Nullable;

/**
 * Represents the result of an in-app billing operation.
 * A result is composed of a response code (an integer) and possibly a
 * message (String). You can get those by calling
 * {@link #getResponse} and {@link #getMessage()}, respectively. You
 * can also inquire whether a result is a success or a failure by
 * calling {@link #isSuccess()} and {@link #isFailure()}.
 */
public class IabResult {
    int mResponse;
    String mMessage;

    public IabResult(int response, @Nullable String message) {
        mResponse = response;

        String desc = getBillingResponseDesc(response);  // new helper below

        if (message == null || message.trim().isEmpty()) {
            mMessage = desc;
        } else {
            mMessage = message + " (response: " + desc + ")";
        }
    }

    private static String getBillingResponseDesc(int code) {
        switch (code) {
            case BillingClient.BillingResponseCode.OK:
                return "OK";
            case BillingClient.BillingResponseCode.USER_CANCELED:
                return "User canceled";
            case BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE:
                return "Service unavailable";
            case BillingClient.BillingResponseCode.BILLING_UNAVAILABLE:
                return "Billing unavailable";
            case BillingClient.BillingResponseCode.ITEM_UNAVAILABLE:
                return "Item unavailable";
            case BillingClient.BillingResponseCode.DEVELOPER_ERROR:
                return "Developer error";
            case BillingClient.BillingResponseCode.ERROR:
                return "Error";
            case BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED:
                return "Item already owned";
            case BillingClient.BillingResponseCode.ITEM_NOT_OWNED:
                return "Item not owned";
            case BillingClient.BillingResponseCode.FEATURE_NOT_SUPPORTED:
                return "Feature not supported";
            case BillingClient.BillingResponseCode.SERVICE_DISCONNECTED:
                return "Service disconnected";
            case BillingClient.BillingResponseCode.SERVICE_TIMEOUT:
                return "Service timeout";
            default:
                return "Unknown (" + code + ")";
        }
    }

    public int getResponse() { return mResponse; }
    public String getMessage() { return mMessage; }
    public boolean isSuccess() { return mResponse == BillingClient.BillingResponseCode.OK; }
    public boolean isFailure() { return !isSuccess(); }
    public String toString() { return "IabResult: " + getMessage(); }
}


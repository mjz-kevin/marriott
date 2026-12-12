package com.tc.eo.clientattestation;

import androidx.annotation.Keep;

@Keep
public interface AttestCallback {

    void onSuccess(String token);

    void onError(int errorCode, String msg);
}

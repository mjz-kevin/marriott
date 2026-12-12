package com.marriott.mrt.core.util;

import com.marriott.mrt.core.logging.TLogger;

import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Arrays;

import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/**
 * This class handles all the certificate related stuff. If any API call has to include certificate,
 * it should pass certificateResId, password of keystore, Keystore type based on the certificate
 * type. Eg: PKCS12 for .p12 extension and algorithm based on X509.
 */
public class MarriottCertificateManager {
    private static final String TAG = MarriottCertificateManager.class.getSimpleName();
    public static final String KEYSTORE_TYPE_PKCS12 = "PKCS12";
    public static final String KEY_MANAGER_FACTORY_ALGORITHM_X509 = "X509";

    private static MarriottCertificateManager mInstance = new MarriottCertificateManager();

    public static synchronized MarriottCertificateManager getInstance() {
        return mInstance;
    }

    public X509TrustManager systemDefaultTrustManager() {

        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init((KeyStore) null);
            TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
            if (trustManagers.length != 1 || !(trustManagers[0] instanceof X509TrustManager)) {
                throw new IllegalStateException("Unexpected default trust managers:" + Arrays.toString(trustManagers));
            }
            return (X509TrustManager) trustManagers[0];
        }
        catch (GeneralSecurityException ex) {
            TLogger.e(TAG, ex.getMessage(), ex);
        }
        return null;
    }
}

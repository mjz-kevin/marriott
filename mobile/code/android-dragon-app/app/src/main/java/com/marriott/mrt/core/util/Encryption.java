package com.marriott.mrt.core.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Base64;

import com.marriott.mrt.core.logging.TLogger;
import com.marriott.mrt.core.persistence.SharedPreferencesConstants;

import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Date;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Created by amykich on 8/30/16.
 * <p>
 * An encryption class that securely encrypts and decrypts String data. The keys this class uses for
 * encryption are random and unique to every device. This is based on the Encryption library
 * (https://github.com/simbiose/Encryption).
 */
public class Encryption {

    private static final String TAG = Encryption.class.getSimpleName();

    private static Encryption mEncryption;

    private static final int KEY_LENGTH = 128;
    private static final String KEY_ALGORITHM = "AES";
    private static final String CHARSET_NAME = "UTF8";
    private static final int ITERATION_COUNT = 1001;
    private static final String DIGEST_ALGORITHEM = "SHA1";
    private static final int BASE_64_MODE = Base64.DEFAULT;
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String SECURE_RANDOM_ALGORITHM = "SHA1PRNG";
    private static final String SECRET_KEY_TYPE = "PBKDF2WithHmacSHA1";
    private static final String SALT = "jRia14S0dDlmnWqr";
    private final String mKey;
    private final SecureRandom mSecureRandom;
    private final IvParameterSpec mIvParameterSpec;

    private Encryption(String key, byte[] initializationVector) throws NoSuchAlgorithmException {
        mKey = key;
        mSecureRandom = SecureRandom.getInstance(SECURE_RANDOM_ALGORITHM);
        mIvParameterSpec = new IvParameterSpec(initializationVector);
    }

    public static Encryption getInstance(Context context) {
        if (mEncryption == null) {
            try {
                mEncryption = new Encryption(getKey(context.getApplicationContext()),
                        getInitializationVector(context.getApplicationContext()));
            }
            catch (NoSuchAlgorithmException e) {
                TLogger.e(TAG, e.getMessage(), e);
            }
        }
        return mEncryption;
    }

    /**
     * Encrypt the provided String. If the encryption fails due to an exception, the exception will
     * be thrown and must be caught. To avoid catching exceptions you can instead call
     * encryptOrNull(String), which will return {@code null} if the encryption fails due to an
     * exception. You can also call encryptAsync(String) to perform long running encryption tasks
     * off the main thread.
     *
     * @param data
     *         The String to be encrypted
     *
     * @return The encrypted String or {@code null} if you send the data as {@code null}
     *
     * @throws UnsupportedEncodingException
     *         If the charset name is not supported
     * @throws NoSuchAlgorithmException
     *         If the digest algorithm is not available or if this has no installed provider that
     *         can provide the requested secret key type or it is {@code null}, empty or in an
     *         invalid format
     * @throws NoSuchPaddingException
     *         If no installed provider can provide the padding scheme in the digest algorithm
     * @throws InvalidAlgorithmParameterException
     *         If the specified parameters are inappropriate for the cipher
     * @throws InvalidKeyException
     *         If the specified key can not be used to initialize the cipher instance
     * @throws InvalidKeySpecException
     *         If the specified key specification cannot be used to generate a secret key
     * @throws BadPaddingException
     *         If the padding of the data does not match the padding scheme
     * @throws IllegalBlockSizeException
     *         If the size of the resulting bytes is not a multiple of the cipher block size
     */
    public String encrypt(String data) throws UnsupportedEncodingException,
            NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException,
            InvalidKeyException, InvalidKeySpecException, BadPaddingException,
            IllegalBlockSizeException {
        if (data == null) {
            return null;
        }

        SecretKey secretKey = getSecretKey(hashTheKey(mKey));
        byte[] dataBytes = data.getBytes(CHARSET_NAME);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, mIvParameterSpec,
                mSecureRandom);
        return Base64.encodeToString(cipher.doFinal(dataBytes), BASE_64_MODE);
    }

    /**
     * Decrypt the provided String. If the decryption fails due to an exception, the exception will
     * be thrown and must be caught. To avoid catching exceptions you can instead call
     * decryptOrNull(String), which will return {@code null} if the decryption fails due to an
     * exception. You can also call decryptAsync(String) to perform long running decryption tasks
     * off the main thread.
     *
     * @param data
     *         The String to be decrypted
     *
     * @return The decrypted String or {@code null} if you send the data as {@code null}
     *
     * @throws UnsupportedEncodingException
     *         If the charset name is not supported
     * @throws NoSuchAlgorithmException
     *         If the digest algorithm is not available or if this has no installed provider that
     *         can provide the requested by the secret key type or it is {@code null}, empty or in
     *         an invalid format
     * @throws NoSuchPaddingException
     *         If no installed provider can provide the padding scheme in the digest algorithm
     * @throws InvalidAlgorithmParameterException
     *         If the specified parameters are inappropriate for the cipher
     * @throws InvalidKeyException
     *         If the specified key can not be used to initialize the cipher instance
     * @throws InvalidKeySpecException
     *         If the specified key specification cannot be used to generate a secret key
     * @throws BadPaddingException
     *         If the padding of the data does not match the padding scheme
     * @throws IllegalBlockSizeException
     *         If the size of the resulting bytes is not a multiple of the cipher block size
     */
    public String decrypt(String data) throws UnsupportedEncodingException,
            NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException,
            InvalidAlgorithmParameterException, InvalidKeyException, BadPaddingException,
            IllegalBlockSizeException {
        if (data == null) {
            return null;
        }

        byte[] dataBytes = Base64.decode(data, BASE_64_MODE);
        SecretKey secretKey = getSecretKey(hashTheKey(mKey));
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey, mIvParameterSpec,
                mSecureRandom);
        byte[] dataBytesDecrypted = (cipher.doFinal(dataBytes));
        return new String(dataBytesDecrypted);
    }

    /**
     * Retrieve the secret key used to encrypt and decrypt values. On first call the key will be
     * securely generated and stored privately.
     *
     * @param context
     *         The calling context, used to access Shared Preferences.
     *
     * @return The random unique key used to encrypt and decrypt values.
     */
    private static String getKey(Context context) {
        final SharedPreferences sharedPrefs = context.getSharedPreferences(
                SharedPreferencesConstants.EncryptionPrefs.NAME, Context.MODE_PRIVATE);

        String sharedPreferencesSegment = sharedPrefs.getString(
                SharedPreferencesConstants.EncryptionPrefs.Keys.ENCRYPTION_KEY, null);

        if (TextUtils.isEmpty(sharedPreferencesSegment)) {
            final Long value = new Date().getTime() * (new Date().getTime() + new Date().getTime());
            sharedPreferencesSegment = Long.toHexString(value);

            final SharedPreferences.Editor editor = sharedPrefs.edit();
            editor.putString(SharedPreferencesConstants.EncryptionPrefs.Keys.ENCRYPTION_KEY,
                    sharedPreferencesSegment);
            editor.commit();
        }

        return sharedPreferencesSegment;
    }

    /**
     * Retrieve the initialization vector used to encrypt and decrypt values. On first call the IV
     * will be securely generated and stored privately as a String.
     *
     * @param context
     *         The calling context, used to access Shared Preferences.
     *
     * @return The random unique initialization vector byte array used to encrypt and decrypt
     * values.
     */
    private static byte[] getInitializationVector(Context context) {
        final SharedPreferences sharedPrefs = context.getSharedPreferences(
                SharedPreferencesConstants.EncryptionPrefs.NAME, Context.MODE_PRIVATE);

        String ivString = sharedPrefs.getString(
                SharedPreferencesConstants.EncryptionPrefs.Keys.ENCRYPTION_IV, null);

        byte[] initializationVector;
        if (TextUtils.isEmpty(ivString)) {
            initializationVector = new byte[16];
            new SecureRandom().nextBytes(initializationVector);

            final SharedPreferences.Editor editor = sharedPrefs.edit();
            editor.putString(SharedPreferencesConstants.EncryptionPrefs.Keys.ENCRYPTION_IV,
                    Base64.encodeToString(initializationVector, Base64.DEFAULT));
            editor.commit();

        }
        else {
            initializationVector = Base64.decode(ivString, Base64.DEFAULT);
        }

        return initializationVector;
    }

    /**
     * Creates a 128-bit salted AES {@code SecretKey}.
     *
     * @param key
     *         Encoded input key
     *
     * @return AES 128-bit salted {@code SecretKey}
     *
     * @throws NoSuchAlgorithmException
     *         If no installed provider that can provide secret key type
     * @throws UnsupportedEncodingException
     *         If the charset name is not supported
     * @throws InvalidKeySpecException
     *         If the specified key specification cannot be used to generate a secret key
     */
    private SecretKey getSecretKey(char[] key) throws NoSuchAlgorithmException,
            UnsupportedEncodingException, InvalidKeySpecException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(SECRET_KEY_TYPE);
        KeySpec spec = new PBEKeySpec(key, SALT.getBytes(CHARSET_NAME),
                ITERATION_COUNT, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), KEY_ALGORITHM);
    }

    /**
     * Takes in a simple string and performs an sha1 hash that is 128-bits long. We then base64
     * encode it and return the char array.
     *
     * @param key
     *         Securely generated key to be hashed
     *
     * @return sha1 base64 encoded representation
     *
     * @throws UnsupportedEncodingException
     *         If the charset name is not supported
     * @throws NoSuchAlgorithmException
     *         If the digest algorithm is not available
     */
    private char[] hashTheKey(String key) throws UnsupportedEncodingException,
            NoSuchAlgorithmException {
        MessageDigest messageDigest = MessageDigest.getInstance(DIGEST_ALGORITHEM);
        messageDigest.update(key.getBytes(CHARSET_NAME));
        return Base64.encodeToString(messageDigest.digest(), Base64.NO_PADDING).toCharArray();
    }

    /**
     * This listener is used as a callback when performing encryption or decryption tasks off of the
     * main thread.
     */
    public interface EncryptionListener {

        /**
         * Called when the encrypt or decrypt task ends and the process was a success.
         *
         * @param result
         *         The encrypted or decrypted String
         */
        void onSuccess(String result);

        /**
         * Called when the encrypt or decrypt task ends and an exception occurred in the process.
         *
         * @param exception
         *         The Exception related to the error
         */
        void onError(Exception exception);

    }
}

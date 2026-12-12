package com.marriott.mrt.core.network;

import android.util.Log;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.marriott.mrt.core.logging.TLogger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The base class for all Gson objects, which use annotations to denote their JSON formats and field
 * names.
 *
 * @author Steven Byle
 */
public abstract class GsonObject {

    // Logging Tag
    private static final String TAG = GsonObject.class.getSimpleName();

    @Override
    public String toString() {
        try {
            return toJsonString(true);
        }
        catch (Exception ex) {
            return super.toString();
        }
    }

    /**
     * Gets a basic implementation of Gson with the app's common naming policy, type factories,
     * etc.
     *
     * @return a new basic instance of Gson.
     */
    public static Gson getGson() {
        return getGson(false, false);
    }

    /**
     * Get a common Gson implementation. This ensure the app can use the same naming policy, type
     * adapters, etc. everywhere.
     *
     * @param serializeNulls
     *         true if the instance of Gson should serialize nulls
     * @param prettyPrint
     *         true if the instance of Gson should format JSON for reading
     *
     * @return a new instance of Gson
     */
    public static Gson getGson(boolean serializeNulls, boolean prettyPrint) {
        GsonBuilder gsonBuilder = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.IDENTITY)
                .registerTypeAdapterFactory(new BundleTypeAdapterFactory());

        if (serializeNulls) {
            gsonBuilder.serializeNulls();
        }

        if (prettyPrint) {
            gsonBuilder.setPrettyPrinting();
        }

        return gsonBuilder.create();
    }

    /**
     * Convenience method to parse a JSON {@link java.lang.String} into a an {@link
     * java.lang.Object}.
     *
     * @param jsonString
     *         JSON string to be parsed
     * @param classType
     *         the class type that represents the JSON string
     * @param <T>
     *         the specific class type that represents the JSON string, usually extended from {@link
     *         com.marriott.mrt.core.network.GsonObject}
     *
     * @return the parsed {@link java.lang.Object}, or {@code null} if the object could not be
     * parsed
     */
    public static <T> T fromJson(String jsonString, Class<T> classType) {
        if (jsonString != null) {
            try {
                return getGson(false, false).fromJson(jsonString, classType);
            }
            catch (JsonSyntaxException e) {
                TLogger.e(TAG, "fromJson: invalid json entered ", e);
            }
        }
        return null;
    }

    /**
     * Convert this object to JSON.
     *
     * @param prettyPrint
     *         if the JSON should be formatted in a human readable format
     * @param objectToConvert
     *         the object to be converted to JSON
     *
     * @return the object as JSON
     */
    public static String convertObjectToJsonString(Object objectToConvert, boolean prettyPrint) {
        return getGson(true, prettyPrint).toJson(objectToConvert);
    }

    /**
     * Convert this object to JSON.
     *
     * @param objectToConvert
     *         the object to be converted to JSON
     *
     * @return the object as JSON
     */
    public static String convertObjectToJson(Object objectToConvert) {
        return convertObjectToJsonString(objectToConvert, false);
    }

    /**
     * Convert this object to JSON.
     *
     * @param prettyPrint
     *         if the JSON should be formatted in a human readable format
     *
     * @return the object as JSON
     */
    public String toJsonString(boolean prettyPrint) {
        return convertObjectToJsonString(this, prettyPrint);
    }

    /**
     * Convert this object to "raw" JSON, without pretty print formatting.
     *
     * @return the object as JSON
     */
    public String toJson() {
        return toJsonString(false);
    }

    /**
     * Method is used to check the valid json...
     *
     * @param json
     *
     * @return
     */

    public static boolean isJSONValid(String json) {
        try {
            new JSONObject(json);
        }
        catch (JSONException exception) {
            try {
                new JSONArray(json);
            }
            catch (JSONException arrayException) {
                return false;
            }
        }
        return true;
    }

}

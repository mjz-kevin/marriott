package com.marriott.mrt.core.network.common.models;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 8/2/16.
 */
public class Field extends GsonObject {

    @SerializedName("id")
    private String id;

    @SerializedName("description")
    private String description;

    @SerializedName("type")
    private String type;

    @SerializedName("multiValues")
    private Boolean multiValues;

    @SerializedName("isRequired")
    private Boolean isRequired;

    @SerializedName("lookup")
    private String lookup;

    @SerializedName("defaultValue")
    private String defaultValue;

    @SerializedName("min")
    private String min;

    @SerializedName("max")
    private String max;

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public Boolean getMultiValues() {
        return multiValues;
    }

    public Boolean getRequired() {
        return isRequired;
    }

    public String getLookup() {
        return lookup;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public String getMin() {
        return min;
    }

    public String getMax() {
        return max;
    }
}

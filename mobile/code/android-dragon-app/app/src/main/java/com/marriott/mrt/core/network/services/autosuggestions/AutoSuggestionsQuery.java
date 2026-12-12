package com.marriott.mrt.core.network.services.autosuggestions;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.services.common.models.Query;

import java.util.ArrayList;

/**
 * Created by Vimal Joy on 9/12/2017.
 */

public class AutoSuggestionsQuery extends Query {

    @SerializedName("maxPerValue")
    private int maxPerValue;

    public AutoSuggestionsQuery(ArrayList<String> valuesArray, String id, int maximumPerValue) {
        super(valuesArray, id);
        this.maxPerValue = maximumPerValue;
    }
}

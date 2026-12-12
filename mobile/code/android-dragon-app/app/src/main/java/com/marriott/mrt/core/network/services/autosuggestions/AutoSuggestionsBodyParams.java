package com.marriott.mrt.core.network.services.autosuggestions;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Query;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 1/5/16.
 */
public class AutoSuggestionsBodyParams extends GsonObject {

    public static final String SUGGESTION_TYPE_AIRPORT = "airport";
    public static final String SUGGESTION_TYPE_CITY = "city";
    public static final String SUGGESTION_TYPE_COUNTRY = "country";
    public static final String SUGGESTION_TYPE_POI = "poi";
    public static final String SUGGESTION_TYPE_PROPERTY = "property";

    private static final String KEY_SUGGESTION_TYPE = "suggestion-types";
    private static final String KEY_QUERY = "q";
    private static final int MAXIMUM_PER_SUGGESTION_TYPE_VALUE = 8;

    @SerializedName("queries")
    private List<Query> queries;

    private String query;

    private String location;

    private String radius;

    private String placeId;

    private String sessionId;

    public AutoSuggestionsBodyParams() {
        super();
        queries = new ArrayList<>();
    }

    /**
     * This Builder is responsible for building the SuggestionsRequestBodyParams. These params are
     * needed to send a proper search for suggestions.
     * <p/>
     * We have created a CreateCustomerSRRequestHelper to build these requests more easily
     * <p/>
     * This is used in Marriott DSAP services
     */
    public static class Builder {
        public AutoSuggestionsBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new AutoSuggestionsBodyParams();
        }

        /**
         * REQUIRED Sets characters using Queries object.
         *
         * @param characters
         *
         * @return this
         */
        public Builder setCharacters(String characters) {
            if (StringUtils.isNotEmpty(characters)) {
                bodyParams.queries.add(new Query(KEY_QUERY, characters));
            }
            return this;
        }

        /**
         * REQUIRED Sets suggestion types using Queries object. As of 1/5/15, the user has no option
         * to change what they want to search by, so this will be a static list city, airport, poi,
         * and property. poi is place of interest such as "Statue of Liberty". Address is not
         * currently handled by the API so that won't be added here.
         *
         * @return this
         */
        public Builder setSuggestionTypes(ArrayList<String> suggestionTypes) {
            bodyParams.queries.add(new AutoSuggestionsQuery(suggestionTypes, KEY_SUGGESTION_TYPE, MAXIMUM_PER_SUGGESTION_TYPE_VALUE));
            return this;
        }

        public Builder setQuery(String query) {
            this.bodyParams.query = query;
            return this;
        }

        public Builder setLocation(String location) {
            this.bodyParams.location = location;
            return this;
        }

        public Builder setRadius(String radius) {
            this.bodyParams.radius = radius;
            return this;
        }

        public Builder setPlaceId(String placeId) {
            this.bodyParams.placeId = placeId;
            return this;
        }

        public Builder setSessionId(String sessionId) {
            this.bodyParams.sessionId = sessionId;
            return this;
        }

        public AutoSuggestionsBodyParams build() {
            return bodyParams;
        }

    }

    public String getQuery() {
        return query;
    }

    public String getPlaceId() {
        return placeId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getLocation() {
        return location;
    }

    public String getRadius() {
        return radius;
    }
}
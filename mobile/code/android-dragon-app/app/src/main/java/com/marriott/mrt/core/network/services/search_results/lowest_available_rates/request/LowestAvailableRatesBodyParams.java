package com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.model_requests.search_result_model.RateType;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Facet;
import com.marriott.mrt.core.network.services.common.models.Query;
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 10/27/16.
 */

public class LowestAvailableRatesBodyParams extends GsonObject {

    private static final String QUERY_ID_QUANTITY = "quantity";
    private static final String QUERY_ID_NUMBER_IN_PARTY = "number-in-party";
    private static final String QUERY_ID_DISTANCE = "distance";
    private static final String QUERY_ID_LATITUDE = "latitude";
    private static final String QUERY_ID_LONGITUDE = "longitude";
    private static final String QUERY_ID_START_DATE = "start-date";
    private static final String QUERY_ID_END_DATE = "end-date";
    private static final String QUERY_ID_LENGTH_OF_STAY = "length-of-stay";
    private static final String QUERY_ID_CONSUMER = "consumer";
    private static final String QUERY_ID_CHILD_AGES = "child-ages";
    private static final String QUERY_ID_INCLUDE_UNAVAILABLE_PROPERTIES = "include-unavailable-properties";
    private static final String QUERY_ID_INCLUDE_TAX_AND_FEES = "include-taxes-and-fees";
    private static final String QUERY_ID_INCLUDE_MANDATORY_FEES = "include-mandatory-fees";

    @SerializedName("queries")
    private List<Query> queries;

    @SerializedName("facets")
    private Facet facets;

    public LowestAvailableRatesBodyParams() {
        super();
        this.queries = new ArrayList<>();
    }


    public String getQuantity() {
        return getQueryValueString(QUERY_ID_QUANTITY);
    }

    public String getNumberInParty() {
        return getQueryValueString(QUERY_ID_NUMBER_IN_PARTY);
    }

    public String getDistance() {
        return getQueryValueString(QUERY_ID_DISTANCE);
    }

    public String getLatitude() {
        return getQueryValueString(QUERY_ID_LATITUDE);
    }

    public String getLongitude() {
        return getQueryValueString(QUERY_ID_LONGITUDE);
    }

    public String getStartDate() {
        return getQueryValueString(QUERY_ID_START_DATE);
    }

    public String getEndDate() {
        return getQueryValueString(QUERY_ID_END_DATE);
    }

    private String getQueryValueString(String queryId) {
        for (Query query : queries) {
            if (query != null) {
                if (StringUtils.equals(queryId, query.getId())) {
                    if (query.getValues() != null && !query.getValues().isEmpty()) {
                        return (String) query.getValues().get(0);
                    }
                }
            }
        }

        return null;
    }

    public static class Builder {
        public LowestAvailableRatesBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new LowestAvailableRatesBodyParams();
        }

        public Builder setRateTypes(List<RateType> rateTypes) {
            if (rateTypes != null) {
                List<String> rateTypeCodes = new ArrayList<>();
                for (RateType rateType : rateTypes) {
                    if (rateType != null && StringUtils.isNotEmpty(rateType.getRateTypeCode())) {
                        rateTypeCodes.add(rateType.getRateTypeCode());
                    }
                }

                if (!rateTypeCodes.isEmpty()) {
                    bodyParams.queries.add(new Query(rateTypeCodes, RateTypeRequest.RATE_REQUEST_TYPES));
                }
            }
            return this;
        }

        public Builder setQuantity(String quantity) {
            bodyParams.queries.add(new Query(QUERY_ID_QUANTITY, quantity));
            return this;
        }

        public Builder setNumberInParty(String numberInParty) {
            bodyParams.queries.add(new Query(QUERY_ID_NUMBER_IN_PARTY, numberInParty));
            return this;
        }

        public Builder setDistance(String distance) {
            if (StringUtils.isNotEmpty(distance)) {
                bodyParams.queries.add(new Query(QUERY_ID_DISTANCE, distance));
            }
            return this;
        }

        public Builder setLatitude(String latitude) {
            bodyParams.queries.add(new Query(QUERY_ID_LATITUDE, latitude));
            return this;
        }

        public Builder setLongitude(String longitude) {
            bodyParams.queries.add(new Query(QUERY_ID_LONGITUDE, longitude));
            return this;
        }

        public Builder setStartDate(String startDate) {
            bodyParams.queries.add(new Query(QUERY_ID_START_DATE, startDate));
            return this;
        }

        public Builder setEndDate(String endDate) {
            bodyParams.queries.add(new Query(QUERY_ID_END_DATE, endDate));
            return this;
        }

        public Builder setLengthOfStay(String lengthOfStay) {
            bodyParams.queries.add(new Query(QUERY_ID_LENGTH_OF_STAY, lengthOfStay));
            return this;
        }

        public Builder setConsumerId(String consumer) {
            bodyParams.queries.add(new Query(QUERY_ID_CONSUMER, consumer));
            return this;
        }

        public Builder setChildAges(String childAges) {
            bodyParams.queries.add(new Query(QUERY_ID_CHILD_AGES, childAges));
            return this;
        }

        public Builder setIncludeTaxAndFees(boolean includeTaxAndFees) {
            bodyParams.queries.add(new Query(QUERY_ID_INCLUDE_TAX_AND_FEES,
                    String.valueOf(includeTaxAndFees)));
            return this;
        }

        public Builder setIncludeMandatoryFees(boolean includeMandatoryFees) {
            bodyParams.queries.add(new Query(QUERY_ID_INCLUDE_MANDATORY_FEES,
                    String.valueOf(includeMandatoryFees)));
            return this;
        }

        public Builder setIncludeUnavailableProperties(boolean includeUnavailableProperties) {
            bodyParams.queries.add(new Query(QUERY_ID_INCLUDE_UNAVAILABLE_PROPERTIES,
                    String.valueOf(includeUnavailableProperties)));
            return this;
        }

        public Builder setIncludeUnavailableProperties(String includeUnavailableProperties) {
            bodyParams.queries.add(new Query(QUERY_ID_INCLUDE_UNAVAILABLE_PROPERTIES,
                    includeUnavailableProperties));
            return this;
        }

        public LowestAvailableRatesBodyParams build() {
            return bodyParams;
        }
    }
}

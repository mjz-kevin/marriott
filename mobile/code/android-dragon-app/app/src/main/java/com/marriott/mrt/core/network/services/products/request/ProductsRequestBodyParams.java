package com.marriott.mrt.core.network.services.products.request;

import static com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_EXCLUSIVE;
import static com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES;
import static com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.model_requests.search_result_model.RateType;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Query;
import com.marriott.mrt.core.network.services.common.models.rate_types.RateRequestTypes;
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by abarb345 on 1/23/17.
 */

public class ProductsRequestBodyParams extends GsonObject {

    private static final String QUERY_ID_QUANTITY = "quantity";
    private static final String QUERY_ID_NUMBER_IN_PARTY = "number-in-party";
    private static final String QUERY_ID_CHILD_AGES = "child-ages";
    private static final String QUERY_ID_LATITUDE = "latitude";
    private static final String QUERY_ID_LONGITUDE = "longitude";
    private static final String QUERY_ID_START_DATE = "start-date";
    private static final String QUERY_ID_END_DATE = "end-date";
    private static final String QUERY_ID_END_DATE_RANGE = "end-date-range";
    private static final String QUERY_ID_LENGTH_OF_STAY = "length-of-stay";
    private static final String QUERY_ID_CONSUMER = "consumer";
    private static final String QUERY_ID_PROPERTIES = "properties";
    private static final String QUERY_ID_PRODUCT_ROOM_TYPE = "product-room-type";
    public static final String VALUE_ROOM_TYPE_ALL_ROOMS = "all-rooms";

    @SerializedName("queries")
    private List<Query> queries;

    public ProductsRequestBodyParams() {
        super();
        this.queries = new ArrayList<>();
    }

    public static class Builder {
        public ProductsRequestBodyParams bodyParams;

        public Builder() {
            super();
            bodyParams = new ProductsRequestBodyParams();
        }

        public Builder setProperties(String property) {
            bodyParams.queries.add(new Query(QUERY_ID_PROPERTIES, property));
            return this;
        }

        public Builder setRateTypes(List<RateType> rateTypes, Boolean groupSearch) {
            if (rateTypes != null) {
                List<String> rateTypeCodes = new ArrayList<>();
                for (RateType rateType : rateTypes) {
                    if (rateType != null && StringUtils.isNotEmpty(rateType.getRateTypeCode())) {
                        rateTypeCodes.add(rateType.getRateTypeCode());
                    }
                }

                if (!rateTypeCodes.isEmpty()) {
                    if (groupSearch) {
                        bodyParams.queries.add(new Query(rateTypes));
                    } else {
                        bodyParams.queries.add(new Query(rateTypeCodes, RateTypeRequest.RATE_REQUEST_TYPES));
                    }
                }
            }
            return this;
        }

        public Builder setProductRoomType(String roomType) {
            bodyParams.queries.add(new Query(QUERY_ID_PRODUCT_ROOM_TYPE, new RateRequestTypes(StringConstants.EMPTY_STRING, roomType)));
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

        public Builder setChildAges(List<Integer> childAges) {
            bodyParams.queries.add(new Query(QUERY_ID_CHILD_AGES, childAges));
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

        public Builder setEndDateRange(String endDateRange) {
            bodyParams.queries.add(new Query(QUERY_ID_END_DATE_RANGE, endDateRange));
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

        public ProductsRequestBodyParams build() {
            return bodyParams;
        }
    }

    public String getPropertyMarshaCode() {
        return getQueryValueString(QUERY_ID_PROPERTIES);
    }

    public String getQuantity() {
        return getQueryValueString(QUERY_ID_QUANTITY);
    }

    public String getNumberInParty() {
        return getQueryValueString(QUERY_ID_NUMBER_IN_PARTY);
    }

    public List<Integer> getChildAges() {
        return getQueryValueIntArray(QUERY_ID_CHILD_AGES);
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

    private List<Integer> getQueryValueIntArray(String queryId) {
        for (Query query : queries) {
            if (query != null) {
                if (StringUtils.equals(queryId, query.getId())) {
                    if (query.getValues() != null && !query.getValues().isEmpty()) {
                        return query.getValues().stream().map(obj -> (Integer) obj).collect(Collectors.toList());
                    }
                }
            }
        }

        return null;
    }

    /**
     * Get the cluster code specified in the body params.
     *
     * @return the cluster code specified in the params or the none value if not found
     */
    public String getRateType() {
        // get rate-request-types out of the queries params
        Query query;
        List<Object> values = null;
        for (int x = 0; x < queries.size(); x++) {
            query = queries.get(x);
            if (query != null) {
                if (StringUtils.equals(RateTypeRequest.RATE_REQUEST_TYPES, query.getId())) {
                    values = query.getValues();
                    break;
                }
            }
        }

        // get cluster code type out of rate request types
        if (values != null) {
            RateRequestTypes rateRequestTypes;
            for (Object object : values) {
                if (object instanceof RateRequestTypes) {
                    rateRequestTypes = (RateRequestTypes) object;

                    if (rateRequestTypes.getType() != null &&
                            StringUtils.equals(rateRequestTypes.getType().getCode(),
                                    RateTypeRequest.CLUSTER_RATE_TYPE)) {
                        // found "cluster" code type - return the code
                        return rateRequestTypes.getValue();
                    }
                }
            }
        }

        // no cluster code found - return none
        return StringConstants.RATE_TYPE_NONE;
    }

    public void setRateType(String rateType) {
        Query query;
        for (int x = 0; x < queries.size(); x++) {
            query = queries.get(x);
            if (query != null) {
                if (StringUtils.equals(RateTypeRequest.RATE_REQUEST_TYPES, query.getId())) {
                    queries.remove(x);
                    break;
                }
            }
        }

        if (rateType != null) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(CODE_STANDARD);
            arrayList.add(CODE_PACKAGES);
            arrayList.add(CODE_EXCLUSIVE);
            arrayList.add(rateType);

            queries.add(new Query(arrayList, RateTypeRequest.RATE_REQUEST_TYPES));
        }
    }

    public void setConsumerId(String consumerId) {
        Query query;
        for (int x = 0; x < queries.size(); x++) {
            query = queries.get(x);
            if (query != null) {
                if (StringUtils.equals(QUERY_ID_CONSUMER, query.getId())) {
                    queries.remove(x);
                    break;
                }
            }
        }

        if (consumerId != null) {
            queries.add(new Query(QUERY_ID_CONSUMER, consumerId));
        }
    }
}

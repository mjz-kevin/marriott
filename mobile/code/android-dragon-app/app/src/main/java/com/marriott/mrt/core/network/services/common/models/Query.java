package com.marriott.mrt.core.network.services.common.models;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.model_requests.search_result_model.RateType;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.rate_types.RateRequestTypes;
import com.marriott.mrt.core.network.services.rate_types.request.RateTypeRequest;
import com.marriott.mrt.core.util.StringConstants;
import com.marriott.mrt.v10.features.booking.common.RateTypeCode;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Created by abarb345 on 1/5/16.
 */
public class Query extends GsonObject {

    @SerializedName("id")
    private String id;

    /**
     * It's of type Object because the rate-request-types needs a list of objects whereas for all
     * other Queries object, it is a list of String. Design is still being discussed by API. Await
     * changes.
     */
    @SerializedName("values")
    private List<Object> values;

    public Query(String id, Object value) {
        if (values == null) {
            values = new ArrayList<>();
        }
        this.id = id;
        if (value instanceof Collection) {
            values.addAll((Collection<?>) value);
        }
        else {
            values.add(value);
        }
    }

    /**
     * Add query parameters. If this is a rate request, they will be added as a cluster code or one
     * of the default codes (standard, package, exclusive) depending on the rate code.
     *
     * @param valuesArray
     * @param id
     */
    public Query(List<String> valuesArray, String id) {
        this.id = id;
        values = new ArrayList<>();

        if (id.equalsIgnoreCase(RateTypeRequest.RATE_REQUEST_TYPES)) {
            for (String s : valuesArray) {
                if (StringUtils.isNotEmpty(s)) {
                    switch (s) {
                        case RateTypeCode.CODE_STANDARD: {
                            values.add(new RateRequestTypes(
                                    StringConstants.EMPTY_STRING, RateTypeCode.CODE_STANDARD));
                            break;
                        }

                        case RateTypeCode.CODE_PACKAGES: {
                            values.add(new RateRequestTypes(
                                    StringConstants.EMPTY_STRING, RateTypeCode.CODE_PACKAGES));
                            break;
                        }

                        case RateTypeCode.CODE_EXCLUSIVE: {
                            values.add(new RateRequestTypes(
                                    StringConstants.EMPTY_STRING, RateTypeCode.CODE_EXCLUSIVE));
                            break;
                        }

                        //Added this case to use "redemption" code instead of MRW while requesting for
                        //Rates in Flexible dates calendar
                        case RateTypeCode.CODE_REDEMPTION: {
                            values.add(new RateRequestTypes(
                                    StringConstants.EMPTY_STRING, RateTypeCode.CODE_REDEMPTION));
                            break;
                        }

                        default: {
                            values.add(new RateRequestTypes(s, RateTypeRequest.CLUSTER_RATE_TYPE));
                            break;
                        }
                    }
                }
            }
        }
        else {
            values.addAll(valuesArray);
        }
    }

    /**
     * Adds query parameters for a provided list of [RateType]s. Each [RateType] code and name
     * will be converted to a `RateRequestType` for the query with no default values being
     * applied.  Ideal for a scenario like a groups rate request, where we want to avoid the
     * default "cluster" code.
     *
     * @param rateTypeList - the list of rates to add to the query parameters.
     */
    public Query(List<RateType> rateTypeList) {
        this.id = RateTypeRequest.RATE_REQUEST_TYPES;
        values = new ArrayList<>();

        for (RateType r : rateTypeList) {
            values.add(new RateRequestTypes(r.getRateTypeCode(), r.getRateTypeName()));
        }
    }

    public String getId() {
        return id;
    }

    public List<Object> getValues() {
        return values;
    }
}

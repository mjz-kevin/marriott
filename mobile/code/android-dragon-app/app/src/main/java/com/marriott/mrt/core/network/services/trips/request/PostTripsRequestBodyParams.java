package com.marriott.mrt.core.network.services.trips.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Query;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by abarb345 on 7/21/16.
 */
public class PostTripsRequestBodyParams extends GsonObject {
    private static final String QUERY_STATUS = "status";
    private static final String QUERY_ID_RESERVATIONS = "reservations";
    private static final String QUERY_ID_FIRST_NAME = "first-name";
    private static final String QUERY_ID_LAST_NAME = "last-name";
    private static final String QUERY_ID_START_DATE = "start-date";

    @SerializedName("queries")
    private List<Query> queries;

    public PostTripsRequestBodyParams() {
        super();
        queries = new ArrayList<>();
    }

    /**
     * Method to set the rewards number by adding it to the List of Queries
     *
     * @param rewardsNumber
     *         The 9 digit rewards number
     */
    public void setRewardsNumber(String rewardsNumber) {
        if (StringUtils.isNotEmpty(rewardsNumber) && queries != null) {
            this.queries.add(new Query(StringConstants.TRIPS_REQUEST_REWARDS_NUMBER, rewardsNumber));
        }
    }

    public void seStatus(String status) {
        if (StringUtils.isNotEmpty(status) && queries != null) {
            this.queries.add(new Query(StringConstants.TRIPS_REQUEST_STATUS, status));
        }
    }

    public void setReservation(String reservation) {
        if (StringUtils.isNotEmpty(reservation) && queries != null) {
            this.queries.add(new Query(QUERY_ID_RESERVATIONS, reservation));
        }
    }

    public void setFirstName(String firstName) {
        if (StringUtils.isNotEmpty(firstName) && queries != null) {
            this.queries.add(new Query(QUERY_ID_FIRST_NAME, firstName));
        }
    }

    public void setLastName(String lastName) {
        if (StringUtils.isNotEmpty(lastName) && queries != null) {
            this.queries.add(new Query(QUERY_ID_LAST_NAME, lastName));
        }
    }

    public void setStartDate(String startDate) {
        if (StringUtils.isNotEmpty(startDate) && queries != null) {
            this.queries.add(new Query(QUERY_ID_START_DATE, startDate));
        }
    }

    public String getStatus() {
        if (queries != null) {
            for (Query q : queries) {
                if (StringUtils.equalsIgnoreCase(q.getId(), StringConstants.TRIPS_REQUEST_STATUS)) {
                    if (q.getValues() != null && !q.getValues().isEmpty()) {
                        return (String) q.getValues().get(0);
                    }
                }
            }
        }
        return null;
    }

    public List<Query> getQueries() {
        return queries;
    }

    public String getRewardsNumber() {
        if (queries != null) {
            for (Query q : queries) {
                if (StringUtils.equalsIgnoreCase(q.getId(), StringConstants.TRIPS_REQUEST_REWARDS_NUMBER)) {
                    if (q.getValues() != null && !q.getValues().isEmpty()) {
                        return (String) q.getValues().get(0);
                    }

                }
            }
        }
        return null;
    }
}

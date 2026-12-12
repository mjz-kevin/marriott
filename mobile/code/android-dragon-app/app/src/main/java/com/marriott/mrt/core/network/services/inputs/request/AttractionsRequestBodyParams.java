package com.marriott.mrt.core.network.services.inputs.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.common.models.Query;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 8/11/16.
 */
public class AttractionsRequestBodyParams extends GsonObject {

    @SerializedName("queries")
    private List<Query> queries;

    public AttractionsRequestBodyParams() {
        super();
        queries = new ArrayList<>();
    }

    public void setProperty(String marshaCode) {
        if (!StringUtils.isEmpty(marshaCode) && queries != null) {
            this.queries.add(new Query("property", marshaCode));
        }
    }

    // TODO: request payload is still being worked on by API team
/*    public void setCategoryTypes(ArrayList<String> categoryTypes) {
        if (queries != null && categoryTypes != null) {
            ArrayList<String> catTypes = new ArrayList<String>;
            for (String item : categoryTypes) {
                catTypes.add(item);
            }
            this.queries.add(new Query("category-types", catTypes));
        }
    }*/
}

package com.marriott.mrt.core.network.common.models;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;

/**
 * Created by jmcbride on 8/8/16.
 */
public class ExternalLink extends GsonObject {

    @SerializedName("rel")
    private String rel;

    @SerializedName("externalLink")
    private String externalLink;

    public ExternalLink(String desc, String link){
        rel = desc;
        externalLink = link;
    }

    public String getRel() {
        return rel;
    }

    public String getExternalLink() {
        return externalLink;
    }

    public void setRel(String rel) {
        this.rel = rel;
    }

    public void setExternalLink(String externalLink) {
        this.externalLink = externalLink;
    }
}

package com.marriott.mrt.core.network.services.consumers.request;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.services.consumers.common.models.communication_preferences.CommunicationOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by bkott174 on 5/24/2018.
 */

public class PostCommunicationOptionsBodyParams extends GsonObject {

    @SerializedName("communicationOptions")
    private List<CommunicationOptions> mCommunicationOptionsList;

    public PostCommunicationOptionsBodyParams() {
        super();
        mCommunicationOptionsList = new ArrayList<>();
    }

    public void setCommunicationOptionsList(List<CommunicationOptions> communicationOptionsList) {
        mCommunicationOptionsList = communicationOptionsList;
    }
}

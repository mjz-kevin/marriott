package com.marriott.mrt.core.network.services.consumers.common.models.saved_properties;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.util.StringConstants;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/25/16.
 */
public class SavedProperties extends IncludeResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>(0);

    protected SavedProperties(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(id);
        dest.writeString(href);
        dest.writeList(links);
    }

    public static final Creator<SavedProperties> CREATOR = new Creator<SavedProperties>() {
        @Override
        public SavedProperties createFromParcel(Parcel in) {
            return new SavedProperties(in);
        }

        @Override
        public SavedProperties[] newArray(int size) {
            return new SavedProperties[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    @NonNull
    public List<String> getPropertyCodes() {
        List<String> savedPropertyCodes = new ArrayList<>();
        if (links != null) {
            for (InternalLink link : links) {
                if (link != null
                    && StringUtils.equalsIgnoreCase(link.getRel(), StringConstants.REL_CODE_PROPERTIES)
                    && StringUtils.isNotEmpty(link.getMarshaCode())) {
                    savedPropertyCodes.add(StringUtils.upperCase(link.getMarshaCode()));
                }
            }
        }
        return savedPropertyCodes;
    }
}

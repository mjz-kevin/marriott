package com.marriott.mrt.core.network.services.autosuggestions;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.common.models.Type;

import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by abarb345 on 1/5/16.
 */
public class AutoSuggestionsResult extends GsonObject implements Parcelable {

    private static final int PRIME = 31;
    private static final int MAX_SIZE = 10;

    @SerializedName("type")
    private Type type;

    @SerializedName("suggestion")
    private Suggestion suggestion;

    @SerializedName("location")
    private Location location;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName("description")
    private String description;

    @SerializedName("primaryDescription")
    private String primaryDescription;

    @SerializedName("secondaryDescription")
    private String secondaryDescription;

    @SerializedName("placeId")
    private String placeId;

    @SerializedName("details")
    private AutoSuggestionDetails autoSuggestionDetails;

    private boolean useSmartDestination;

    protected AutoSuggestionsResult(Parcel in) {
        links = new ArrayList<>();
        this.type = in.readParcelable(Type.class.getClassLoader());
        this.suggestion = in.readParcelable(Suggestion.class.getClassLoader());
        this.location = in.readParcelable(Location.class.getClassLoader());
        in.readList(links, InternalLink.class.getClassLoader());

        this.description = in.readString();
        this.primaryDescription = in.readString();
        this.secondaryDescription = in.readString();
        this.placeId = in.readString();
        this.autoSuggestionDetails = in.readParcelable(AutoSuggestionDetails.class.getClassLoader());
        this.useSmartDestination = in.readInt() == 1;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeParcelable(suggestion, flags);
        dest.writeParcelable(location, flags);
        dest.writeList(links);
        dest.writeString(description);
        dest.writeString(primaryDescription);
        dest.writeString(secondaryDescription);
        dest.writeString(placeId);
        dest.writeParcelable(autoSuggestionDetails, flags);
        dest.writeInt(useSmartDestination ? 1 : 0);
    }

    public static final Creator<AutoSuggestionsResult> CREATOR = new Creator<AutoSuggestionsResult>() {
        @Override
        public AutoSuggestionsResult createFromParcel(Parcel in) {
            return new AutoSuggestionsResult(in);
        }

        @Override
        public AutoSuggestionsResult[] newArray(int size) {
            return new AutoSuggestionsResult[size];
        }
    };

    public Type getType() {
        return type;
    }

    /**
     * Returns suggestion for {@link AutoSuggestionsResult} which is the text to display to user
     * upon typing in search query
     *
     * @return
     */
    public Suggestion getSuggestion() {
        return suggestion;
    }

    /**
     * Contains all the location data: lat, long, city, region, country. Does not contain radius
     *
     * @return
     */
    public Location getLocation() {
        return location;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    @Override
    public boolean equals(Object obj) {
        boolean result = false;
        if (obj instanceof AutoSuggestionsResult) {
            if (this.location != null && this.location.getLatitude() != null && this.location.getLongitude() != null
                && ((AutoSuggestionsResult) obj).location != null && ((AutoSuggestionsResult) obj).location.getLatitude() != null && ((AutoSuggestionsResult) obj).location.getLongitude() != null) {
                result = this.location.getLatitude().equals(((AutoSuggestionsResult) obj).location.getLatitude()) && this.location.getLongitude().equals(((AutoSuggestionsResult) obj).location.getLongitude());
            }
            // if lat, long are not available
            // For Smart destination result type is always null
            else if ((this.type != null && this.type.getCode() != null) || this.isUseSmartDestination()) {
                if (this.location != null && ((AutoSuggestionsResult) obj).location != null) {
                    if (StringUtils.isNotEmpty(((AutoSuggestionsResult) obj).description)
                        && StringUtils.isNotEmpty(this.description)) {
                        result = StringUtils.equals(((AutoSuggestionsResult) obj).description, this.description);
                    }
                    else {
                        if (this.location.getCountry() != null && this.location.getCountry().getCode() != null
                            && ((AutoSuggestionsResult) obj).location.getCountry() != null) {
                            result = this.location.getCountry().getCode().equals(((AutoSuggestionsResult) obj).location.getCountry().getCode());
                        }
                        if (this.location.getCity() != null) {
                            result = this.location.getCity().equals(((AutoSuggestionsResult) obj).location.getCity());
                        }
                    }
                }
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = PRIME * result + (type == null ? 0 : type.hashCode());
        result = PRIME * result + (suggestion == null ? 0 : suggestion.hashCode());
        result = PRIME * result + (location == null ? 0 : location.hashCode());
        return result;
    }

    /**
     * We're inserting an AutoSuggestionResult into the given list.
     * Rules:
     * 1. We only want unique AutoSuggestionResults.
     * 2. We only will keep the 10 most recent.
     *
     * @return
     */
    public static List<AutoSuggestionsResult> insertAndMaintainRSOList
    (List<AutoSuggestionsResult> recentSearchObjectList, AutoSuggestionsResult
            recentSearchObject) {
        if (recentSearchObjectList != null) {
            if (!recentSearchObjectList.isEmpty()) {
                Collections.reverse(recentSearchObjectList);
                // Removes older entry for this LatLng
                if (recentSearchObjectList.contains(recentSearchObject)) {
                    recentSearchObjectList.remove(recentSearchObjectList.indexOf(recentSearchObject));
                }

                recentSearchObjectList.add(recentSearchObject);
                Collections.reverse(recentSearchObjectList);

                // Max size is 10
                if (recentSearchObjectList.size() > MAX_SIZE) {
                    recentSearchObjectList.remove(MAX_SIZE);
                }
            }
            else {
                // adds itself to list on the 1st time this list is made
                recentSearchObjectList.add(recentSearchObject);
            }
        }
        return recentSearchObjectList;
    }

    public String getDescription() {
        return description;
    }

    public String getPrimaryDescription() {
        return primaryDescription;
    }

    public String getSecondaryDescription() {
        return secondaryDescription;
    }

    public String getPlaceId() {
        return placeId;
    }

    public AutoSuggestionDetails getAutoSuggestionDetails() {
        return autoSuggestionDetails;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public boolean isUseSmartDestination() {
        return useSmartDestination;
    }

    public void setUseSmartDestination(boolean useSmartDestination) {
        this.useSmartDestination = useSmartDestination;
    }
}
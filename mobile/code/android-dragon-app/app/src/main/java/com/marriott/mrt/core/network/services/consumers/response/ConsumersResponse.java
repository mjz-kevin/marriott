package com.marriott.mrt.core.network.services.consumers.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.network.services.consumers.common.models.combine_accounts.Accounts;
import com.marriott.mrt.core.network.services.consumers.common.models.contact_information.ContactInformation;
import com.marriott.mrt.core.network.services.consumers.common.models.contact_information.Name;
import com.marriott.mrt.core.network.services.consumers.common.models.destinations.Destinations;
import com.marriott.mrt.core.network.services.consumers.common.models.interests.Interests;
import com.marriott.mrt.core.network.services.consumers.common.models.payment_methods.PaymentMethods;
import com.marriott.mrt.core.network.services.consumers.common.models.personal_information.PersonalInformation;
import com.marriott.mrt.core.network.services.consumers.common.models.promotions.Promotions;
import com.marriott.mrt.core.network.services.consumers.common.models.rewards.Rewards;
import com.marriott.mrt.core.network.services.consumers.common.models.rewards_summary.RewardsSummary;
import com.marriott.mrt.core.network.services.consumers.common.models.room_preferences.RoomPreferences;
import com.marriott.mrt.core.network.services.consumers.common.models.saved_properties.SavedProperties;
import com.marriott.mrt.core.network.services.consumers.common.models.sna_rewards.SuiteNightAwards;
import com.marriott.mrt.core.network.services.consumers.common.models.subscriptions.Subscriptions;
import com.marriott.mrt.core.network.services.consumers.request.ConsumersRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by jmcbride on 7/20/16.
 */
public class ConsumersResponse extends NetworkResponse implements Parcelable {

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("associate")
    private boolean associate;

    @SerializedName("links")
    private List<InternalLink> links = new ArrayList<>();

    @SerializedName(ConsumersRequest.INCLUDE_CONTACT_INFORMATION)
    private ContactInformation contactInformation;

    @SerializedName(ConsumersRequest.INCLUDE_NAMES)
    private Name names;

    @SerializedName(ConsumersRequest.INCLUDE_REWARDS)
    private Rewards rewards;

    @SerializedName(ConsumersRequest.INCLUDE_PAYMENT_METHODS)
    private PaymentMethods paymentMethods;

    @SerializedName(ConsumersRequest.INCLUDE_PREFERENCES)
    private RoomPreferences roomPreferences;

    @SerializedName(ConsumersRequest.INCLUDE_SAVED_PROPERTIES)
    private SavedProperties savedProperties;

    @SerializedName(ConsumersRequest.INCLUDE_PERSONAL_INFORMATION)
    private PersonalInformation personalInformation;

    @SerializedName(ConsumersRequest.INCLUDE_SUBSCRIPTIONS)
    private Subscriptions subscriptions;

    @SerializedName(ConsumersRequest.INCLUDE_INTERESTS)
    private Interests interests;

    @SerializedName(ConsumersRequest.INCLUDE_DESTINATIONS)
    private Destinations destinations;

    @SerializedName(ConsumersRequest.INCLUDE_PROMOTIONS)
    private Promotions promotions;

    @SerializedName(ConsumersRequest.INCLUDE_REWARDS_SUMMARY)
    private List<RewardsSummary> rewardsSummary;

    @SerializedName(ConsumersRequest.INCLUDE_SUITE_NIGHT_AWARD)
    private SuiteNightAwards suiteNightAwards;

    @SerializedName(ConsumersRequest.INCLUDE_ACCOUNT)
    private Accounts accounts;

    public ConsumersResponse() {
    }

    private ConsumersResponse(Parcel in) {
        super(in);
        // initialize IncludeResponse Lists
        rewardsSummary = new ArrayList<>();

        this.id = in.readString();
        this.href = in.readString();
        this.associate = (in.readInt() == 1);
        in.readList(links, InternalLink.class.getClassLoader());
        this.contactInformation = in.readParcelable(ContactInformation.class.getClassLoader());
        this.names = in.readParcelable(Name.class.getClassLoader());
        this.rewards = in.readParcelable(Rewards.class.getClassLoader());
        this.paymentMethods = in.readParcelable(PaymentMethods.class.getClassLoader());
        this.roomPreferences = in.readParcelable(RoomPreferences.class.getClassLoader());
        this.savedProperties = in.readParcelable(SavedProperties.class.getClassLoader());
        this.personalInformation = in.readParcelable(PersonalInformation.class.getClassLoader());
        this.subscriptions = in.readParcelable(Subscriptions.class.getClassLoader());
        this.interests = in.readParcelable(Interests.class.getClassLoader());
        this.destinations = in.readParcelable(Destinations.class.getClassLoader());
        this.promotions = in.readParcelable(Promotions.class.getClassLoader());
        in.readList(rewardsSummary, RewardsSummary.class.getClassLoader());
        this.suiteNightAwards = in.readParcelable(SuiteNightAwards.class.getClassLoader());
        this.accounts = in.readParcelable(Accounts.class.getClassLoader());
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
        dest.writeInt(associate ? 1 : 0);
        dest.writeList(links);
        dest.writeParcelable(contactInformation, flags);
        dest.writeParcelable(names, flags);
        dest.writeParcelable(rewards, flags);
        dest.writeParcelable(paymentMethods, flags);
        dest.writeParcelable(roomPreferences, flags);
        dest.writeParcelable(savedProperties, flags);
        dest.writeParcelable(personalInformation, flags);
        dest.writeParcelable(subscriptions, flags);
        dest.writeParcelable(interests, flags);
        dest.writeParcelable(destinations, flags);
        dest.writeParcelable(promotions, flags);
        dest.writeList(rewardsSummary);
        dest.writeParcelable(suiteNightAwards, flags);
        dest.writeParcelable(accounts, flags);
    }

    public static final Creator<ConsumersResponse> CREATOR = new Creator<ConsumersResponse>() {
        @Override
        public ConsumersResponse createFromParcel(Parcel in) {
            return new ConsumersResponse(in);
        }

        @Override
        public ConsumersResponse[] newArray(int size) {
            return new ConsumersResponse[size];
        }
    };

    @Override
    public IncludeResponse[] getIncludeResponses() {
        List<IncludeResponse> includeResponses = new ArrayList<>();
        if (rewardsSummary != null) {
            includeResponses.addAll(rewardsSummary);
        }

        includeResponses.add(contactInformation);
        includeResponses.add(names);
        includeResponses.add(rewards);
        includeResponses.add(paymentMethods);
        includeResponses.add(roomPreferences);
        includeResponses.add(savedProperties);
        includeResponses.add(personalInformation);
        includeResponses.add(subscriptions);
        includeResponses.add(interests);
        includeResponses.add(destinations);
        includeResponses.add(promotions);
        includeResponses.add(suiteNightAwards);
        includeResponses.add(accounts);

        return includeResponses.toArray(new IncludeResponse[includeResponses.size()]);
    }

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public boolean isAssociate() {
        return associate;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public ContactInformation getContactInformation() {
        return contactInformation;
    }

    public Name getNames() {
        return names;
    }

    public Rewards getRewards() {
        return rewards;
    }

    public PaymentMethods getPaymentMethods() {
        return paymentMethods;
    }

    public RoomPreferences getRoomPreferences() {
        return roomPreferences;
    }

    public SavedProperties getSavedProperties() {
        return savedProperties;
    }

    public PersonalInformation getPersonalInformation() {
        return personalInformation;
    }

    public Subscriptions getSubscriptions() {
        return subscriptions;
    }

    public Interests getInterests() {
        return interests;
    }

    public Destinations getDestinations() {
        return destinations;
    }

    public Promotions getPromotions() {
        return promotions;
    }

    public List<RewardsSummary> getRewardsSummary() {
        return rewardsSummary;
    }

    public SuiteNightAwards getSuiteNightAwards() {
        return suiteNightAwards;
    }

    public Accounts getAccounts() {
        return accounts;
    }
}

package com.marriott.mrt.core.network.services.consumers.common.models.rewards;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.common.models.InternalLink;
import com.marriott.mrt.core.network.response.IncludeResponse;
import com.marriott.mrt.core.util.IntegerConstants;
import com.marriott.mrt.core.util.StringConstants;
import com.marriott.mrt.features.join.model.Type;

import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created by jmcbride on 7/23/16.
 */
public class Rewards extends IncludeResponse implements Parcelable {

    private static final String TAG = Rewards.class.getSimpleName();

    private static final String CODE_RITZ = "RCR";
    public static final String REWARDS_MEMBER = "R";
    public static final String SILVER_MEMBER = "S";
    public static final String GOLD_MEMBER = "G";
    public static final String PLATINUM_MEMBER = "P";
    public static final String TITANIUM_MEMBER = "T";
    public static final String AMBASSADOR_MEMBER = "A";

    //Rewards State Codes
    public static final String ACTIVE_STATE = "A";
    public static final String ACTIVE_STATE_LABEL = "Active";

    //lifetime card codes
    public static final String SILVER_LIFETIME_MEMBER = "SLR";
    public static final String GOLD_LIFETIME_MEMBER = "GLR";
    public static final String PLATINUM_LIFETIME_MEMBER = "PLR";
    public static final String PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER = "PL7";

    //member card codes
    public static final String BASIC_MRD_MEMBER = "MRD";
    public static final String BASIC_MGD_MEMBER = "MGD";
    public static final String SILVER_ACHIEVER_MEMBER = "SAC";
    public static final String SILVER_REFERRAL_MEMBER = "SAR";
    public static final String GOLD_ACHIEVER_MEMBER = "GAC";
    public static final String GOLD_REFERRAL_MEMBER = "GAR";

    public static final String PLATINUM_ACHIEVER_MEMBER = "PAC";
    public static final String PLATINUM_REFERRAL_MEMBER = "PAR";
    public static final String PLATINUM_PREMIER_ACHIEVER_MEMBER = "PPC";
    public static final String PLATINUM_PREMIER_REFERRAL_MEMBER = "PPR";
    public static final String PLATINUM_PREMIER_AMBASSADOR_ACHIEVER_MEMBER = "PFS";
    public static final String PLATINUM_PREMIER_AMBASSADOR_REFERRAL_MEMBER = "PFR";

    public static final String REWARDS_PROGRAM_TYPE_MARRIOTT = "HGA";
    private static final String X_ELITE_STATUS_PLATINUM = "X-Elite-Status=platinum";
    private static final String X_ELITE_STATUS_GOLD = "X-Elite-Status=gold";
    private static final String X_ELITE_STATUS_SILVER = "X-Elite-Status=silver";
    private static final String X_ELITE_STATUS_BASIC = "X-Elite-Status=basic";

    public static final String ELITE_SILVER_TENURE = "elite-silver-tenure";
    public static final String ELITE_GOLD_TENURE = "elite-gold-tenure";
    public static final String ELITE_PLATINUM_TENURE = "elite-platinum-tenure";

    public static final String VISTANA_OWNER_CODE_VSEO = "VSEO";

    //nightsAtCurrentLevel
    public static final int REWARDS_MIN_VALUE = 0;

    //nightsToNextLevel
    public static final ArrayMap<String, Integer> REWARDS_MAX_VALUES = createRewardsMap();

    private static ArrayMap<String, Integer> createRewardsMap() {

        ArrayMap<String, Integer> map = new ArrayMap<>();
        map.put(REWARDS_MEMBER, 10);
        map.put(SILVER_MEMBER, 25);
        map.put(GOLD_MEMBER, 50);
        map.put(PLATINUM_MEMBER, 75);
        map.put(PLATINUM_ACHIEVER_MEMBER, 75);
        map.put(PLATINUM_REFERRAL_MEMBER, 75);
        map.put(PLATINUM_PREMIER_ACHIEVER_MEMBER, 100);
        map.put(PLATINUM_PREMIER_REFERRAL_MEMBER, 100);
        map.put(PLATINUM_LIFETIME_MEMBER, 100);
        map.put(PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER, 100);

        return map;
    }

    @SerializedName("id")
    private String id;

    @SerializedName("href")
    private String href;

    @SerializedName("number")
    private String number;

    @SerializedName("currency")
    private Type currency;

    @SerializedName("state")
    private Type state;

    @SerializedName("level")
    private Type level;

    @SerializedName("nextLevel")
    private Type nextLevel;

    @SerializedName("levelType")
    private Type levelType;

    @SerializedName("nextLevelType")
    private Type nextLevelType;

    @SerializedName("eliteLifetimeLevel")
    private Type eliteLifetimeLevel;

    @SerializedName("enrollmentDate")
    private String enrollmentDate;

    @SerializedName("levelChangeDate")
    private String levelChangeDate;

    @SerializedName("currentPointBalance")
    private String currentPointBalance;

    @SerializedName("totalRevenue")
    private Integer totalRevenue;

    @SerializedName("lastQualifyingActivityDate")
    private String lastQualifyingActivityDate;

    @SerializedName("datePointsExpire")
    private String datePointsExpire;

    @SerializedName("isExempt")
    private Boolean isExempt;

    @SerializedName("eliteNightsToRenewCurrent")
    private Integer eliteNightsToRenewCurrent;

    @SerializedName("eliteNightsToAchieveNext")
    private Integer eliteNightsToAchieveNext;

    @SerializedName("eliteLifetimeNights")
    private String eliteLifetimeNights;

    @SerializedName("eliteLifetimePoints")
    private String eliteLifetimePoints;

    @SerializedName("partners")
    private final List<Type> partners = new ArrayList<>();

    @SerializedName("program")
    private List<Type> program = new ArrayList<>();

    @SerializedName("enrollmentSource")
    private String enrollmentSource;

    @SerializedName("links")
    private final List<InternalLink> links = new ArrayList<>();
    @SerializedName("ownership")
    private final List<Type> ownership = new ArrayList<>();

    @SerializedName("vistanaPointsExpired")
    private Boolean vistanaPointsExpired;
    @SerializedName("eliteTenure")
    @Nullable
    private EliteTenure eliteTenure;

    @SerializedName("spgLegacyNumber")
    private String spgLegacyNumber;

    @SerializedName("encryptedNumber")
    private String encryptedNumber;

    @SerializedName("currentLevelExpirationDate")
    private String currentLevelExpirationDate;

    private Integer nextLifetimeLevelNights;

    public Rewards(Type currency, List<Type> program, String enrollmentSource) {
        this.currency = currency;
        this.program = program;
        this.enrollmentSource = enrollmentSource;
    }

    protected Rewards(Parcel in) {
        super(in);
        this.id = in.readString();
        this.href = in.readString();
        this.number = in.readString();
        this.currency = in.readParcelable(Type.class.getClassLoader());
        this.state = in.readParcelable(Type.class.getClassLoader());
        this.level = in.readParcelable(Type.class.getClassLoader());
        this.nextLevel = in.readParcelable(Type.class.getClassLoader());
        this.levelType = in.readParcelable(Type.class.getClassLoader());
        this.nextLevelType = in.readParcelable(Type.class.getClassLoader());
        this.eliteLifetimeLevel = in.readParcelable(Type.class.getClassLoader());
        this.eliteTenure = in.readParcelable(EliteTenure.class.getClassLoader());
        this.nextLifetimeLevelNights = (Integer) in.readValue(Integer.class.getClassLoader());
        this.enrollmentDate = in.readString();
        this.levelChangeDate = in.readString();
        this.currentPointBalance = in.readString();
        this.totalRevenue = (Integer) in.readValue(Integer.class.getClassLoader());
        this.lastQualifyingActivityDate = in.readString();
        this.datePointsExpire = in.readString();
        this.isExempt = (Boolean) in.readValue(Boolean.class.getClassLoader());
        this.eliteNightsToRenewCurrent = (Integer) in.readValue(Integer.class.getClassLoader());
        this.eliteNightsToAchieveNext = (Integer) in.readValue(Integer.class.getClassLoader());
        this.eliteLifetimeNights = in.readString();
        this.eliteLifetimePoints = in.readString();
        in.readList(partners, Type.class.getClassLoader());
        in.readList(program, Type.class.getClassLoader());
        this.enrollmentSource = in.readString();
        in.readList(links, InternalLink.class.getClassLoader());
        this.vistanaPointsExpired = (Boolean) in.readValue(Boolean.class.getClassLoader());
        in.readList(ownership, Type.class.getClassLoader());
        spgLegacyNumber = in.readString();
        encryptedNumber = in.readString();
        this.currentLevelExpirationDate = in.readString();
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
        dest.writeString(number);
        dest.writeParcelable(currency, flags);
        dest.writeParcelable(state, flags);
        dest.writeParcelable(level, flags);
        dest.writeParcelable(nextLevel, flags);
        dest.writeParcelable(levelType, flags);
        dest.writeParcelable(nextLevelType, flags);
        dest.writeParcelable(eliteLifetimeLevel, flags);
        dest.writeParcelable(eliteTenure, flags);
        dest.writeValue(nextLifetimeLevelNights);
        dest.writeString(enrollmentDate);
        dest.writeString(levelChangeDate);
        dest.writeString(currentPointBalance);
        dest.writeValue(totalRevenue);
        dest.writeString(lastQualifyingActivityDate);
        dest.writeString(datePointsExpire);
        dest.writeValue(isExempt);
        dest.writeValue(eliteNightsToRenewCurrent);
        dest.writeValue(eliteNightsToAchieveNext);
        dest.writeString(eliteLifetimeNights);
        dest.writeString(eliteLifetimePoints);
        dest.writeList(partners);
        dest.writeList(program);
        dest.writeString(enrollmentSource);
        dest.writeList(links);
        dest.writeValue(vistanaPointsExpired);
        dest.writeList(ownership);
        dest.writeString(spgLegacyNumber);
        dest.writeString(encryptedNumber);
        dest.writeString(currentLevelExpirationDate);
    }

    public static final Creator<Rewards> CREATOR = new Creator<Rewards>() {
        @Override
        public Rewards createFromParcel(Parcel in) {
            return new Rewards(in);
        }

        @Override
        public Rewards[] newArray(int size) {
            return new Rewards[size];
        }
    };

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getNumber() {
        return number;
    }

    public Type getCurrency() {
        return currency;
    }

    public Type getState() {
        return state;
    }

    public Type getLevel() {
        return level;
    }

    public Type getNextLevel() {
        return nextLevel;
    }

    public Type getLevelType() {
        return levelType;
    }

    public String getEnrollmentDate() {
        return enrollmentDate;
    }

    public String getLevelChangeDate() {
        return levelChangeDate;
    }

    public String getCurrentPointBalance() {
        return currentPointBalance;
    }

    public Integer getNextLifetimeLevelNights() {
        return nextLifetimeLevelNights;
    }

    public void setNextLifetimeLevelNights(int nextLifetimeLevelNights) {
        this.nextLifetimeLevelNights = nextLifetimeLevelNights;
    }

    public int getCurrentPointBalanceNumber() {
        try {
            return Integer.parseInt(currentPointBalance);
        }
        catch (NumberFormatException nfe) {
            return 0;
        }
    }

    public String getFormattedCurrentPointBalance() {
        String rewardsPoints = StringConstants.EMPTY_STRING;

        if (currentPointBalance != null && !TextUtils.isEmpty(currentPointBalance)) {
            rewardsPoints = NumberFormat.getInstance(Locale.getDefault())
                    .format(Long.parseLong(currentPointBalance));
        }
        return rewardsPoints;
    }

    public Integer getTotalRevenue() {
        return totalRevenue;
    }

    public String getLastQualifyingActivityDate() {
        return lastQualifyingActivityDate;
    }

    public String getDatePointsExpire() {
        return datePointsExpire;
    }

    public Boolean getExempt() {
        return isExempt;
    }

    public Integer getEliteNightsToRenewCurrent() {
        return eliteNightsToRenewCurrent;
    }

    public Integer getEliteNightsToAchieveNext() {
        return eliteNightsToAchieveNext;
    }

    public String getEliteLifetimeNights() {
        return eliteLifetimeNights;
    }

    public String getEliteLifetimePoints() {
        return eliteLifetimePoints;
    }

    /**
     * @return if list not empty, will contain one value, the user's preferred miles partner.
     */
    public List<Type> getPartners() {
        return partners;
    }

    public List<Type> getProgram() {
        return program;
    }

    public String getEnrollmentSource() {
        return enrollmentSource;
    }

    public List<InternalLink> getLinks() {
        return links;
    }

    public EliteTenure getEliteTenure() {
        return eliteTenure;
    }

    public void setCurrency(Type currency) {
        this.currency = currency;
    }

    public void setProgram(List<Type> program) {
        this.program = program;
    }

    public void setEnrollmentSource(String enrollmentSource) {
        this.enrollmentSource = enrollmentSource;
    }

    public Boolean getVistanaPointsExpired() {
        return vistanaPointsExpired;
    }

    public List<Type> getOwnership() {
        return ownership;
    }

    public String getSpgLegacyNumber() {
        return spgLegacyNumber;
    }

    public String getEncryptedNumber() {
        return encryptedNumber;
    }

    public String getCurrentLevelExpirationDate() {
        return currentLevelExpirationDate;
    }

    public boolean isMemberPlatinumEliteAchiever() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_ACHIEVER_MEMBER);
        }
        return false;
    }

    public boolean isMemberPlatinumEliteReferral() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_REFERRAL_MEMBER);
        }
        return false;
    }

    /**
     * Checks the level type to determine if this is a platinum lifetime member.
     *
     * @return true if this is a platinum lifetime member
     */
    public boolean isMemberPlatinumLifetime() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_LIFETIME_MEMBER);
        }
        return false;
    }

    /**
     * Checks the level type to determine if this is a platinum premier lifetime elite member.
     *
     * @return true if this is a platinum premier lifetime elite member
     */
    public boolean isPlatinumPremierLifetimeElite() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(),
                    PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER);
        }
        return false;
    }

    /**
     * Checks the level type to determine if this is a platinum five star member.
     *
     * @return true if this is a platinum five star member
     */
    public boolean isMemberPlatinumFiveStar() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_AMBASSADOR_ACHIEVER_MEMBER);
        }
        return false;
    }

    /**
     * Checks the level type to determine if this is a platinum premiere member.
     *
     * @return true if this is a platinum premiere member
     */
    public boolean isMemberPlatinumPremier() {
        if (getLevelType() != null) {
            return StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_REFERRAL_MEMBER);
        }
        return false;
    }

    /**
     * Checks the level type to determine if this is a platinum premier achiever member.
     *
     * @return true if this is a platinum premiere achiever member
     */
    public boolean isPlatinumPremierAchieverMember() {
        return (getLevelType() != null
                && StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_ACHIEVER_MEMBER));
    }

    /**
     * Checks the level type to determine if this is a platinum premiere lifetime elite member.
     *
     * @return true if this is a platinum premiere lifetime elite member
     */
    public boolean isPlatinumPremierLifetimeEliteMember() {
        return (getLevelType() != null
                && StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER));
    }

    /**
     * Checks the level type to determine if this is a platinum premiere ambassador referral
     * member.
     *
     * @return true if this is a platinum premiere ambassador referral member
     */
    public boolean isPlatinumPremierAmbassadorReferralMember() {
        return (getLevelType() != null
                && StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_AMBASSADOR_REFERRAL_MEMBER));
    }

    public boolean isPlatinumPremierAmbassadorAchieverMember() {
        return (getLevelType() != null
                && StringUtils.equalsIgnoreCase(getLevelType().getCode(), PLATINUM_PREMIER_AMBASSADOR_ACHIEVER_MEMBER));
    }

    public boolean isBasicMember() {
        if (getLevel() != null) {
            return StringUtils.equalsIgnoreCase(getLevel().getCode(), REWARDS_MEMBER);
        }
        return false;
    }

    public boolean isSilverMember() {
        if (getLevel() != null) {
            return StringUtils.equalsIgnoreCase(getLevel().getCode(), SILVER_MEMBER);
        }
        return false;
    }

    public boolean isGoldMember() {
        if (getLevel() != null) {
            return StringUtils.equalsIgnoreCase(getLevel().getCode(), GOLD_MEMBER);
        }
        return false;
    }

    public boolean isPlatinumMember() {
        if (getLevel() != null) {
            return StringUtils.equalsIgnoreCase(getLevel().getCode(), PLATINUM_MEMBER);
        }
        return false;
    }

    public String getXEliteStatus() {
        if (isPlatinumMember()) {
            return X_ELITE_STATUS_PLATINUM;
        }
        else if (isGoldMember()) {
            return X_ELITE_STATUS_GOLD;
        }
        else if (isSilverMember()) {
            return X_ELITE_STATUS_SILVER;
        }
        else {
            return X_ELITE_STATUS_BASIC;
        }
    }

    public Type getNextLevelType() {
        return nextLevelType;
    }

    public Type getEliteLifetimeLevel() {
        if (eliteLifetimeLevel != null) {
            return eliteLifetimeLevel;
        }
        return new Type(BASIC_MRD_MEMBER);
    }

    public String getNextLifetimeLevel(String currentLifetimeLevel) {
        switch (currentLifetimeLevel) {
            case BASIC_MRD_MEMBER:
            case BASIC_MGD_MEMBER:
                return SILVER_LIFETIME_MEMBER;
            case SILVER_LIFETIME_MEMBER:
                return GOLD_LIFETIME_MEMBER;
            case GOLD_LIFETIME_MEMBER:
                return PLATINUM_LIFETIME_MEMBER;
            case PLATINUM_LIFETIME_MEMBER:
                return PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER;
            case PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER:
                return PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER;
            default:
                return SILVER_LIFETIME_MEMBER;
        }
    }

    public Integer getNextLevelTenure(String currentLifetimeLevel) {
        switch (currentLifetimeLevel) {
            case BASIC_MRD_MEMBER:
            case BASIC_MGD_MEMBER:
                return IntegerConstants.INDEX_FIVE;
            case SILVER_LIFETIME_MEMBER:
                return IntegerConstants.INDEX_SEVEN;
            case GOLD_LIFETIME_MEMBER:
                return IntegerConstants.INDEX_TEN;
            case PLATINUM_LIFETIME_MEMBER:
                return IntegerConstants.INDEX_ZERO;
            case PLATINUM_PREMIER_LIFETIME_ELITE_MEMBER:
                return IntegerConstants.INDEX_ZERO;
            default:
                return IntegerConstants.INDEX_ZERO;
        }
    }

    public String getMemberLevel() {
        if (isSilverMember()) {
            return Rewards.SILVER_MEMBER;
        }
        else if (isGoldMember()) {
            return Rewards.GOLD_MEMBER;
        }
        else if (isMemberPlatinumFiveStar() || isPlatinumPremierAmbassadorReferralMember()) {
            return Rewards.AMBASSADOR_MEMBER;
        }
        else if (isMemberPlatinumPremier() || isPlatinumPremierAchieverMember()) {
            return Rewards.TITANIUM_MEMBER;
        }
        else if (isPlatinumMember()) {
            return Rewards.PLATINUM_MEMBER;
        }
        return Rewards.REWARDS_MEMBER;
    }
}

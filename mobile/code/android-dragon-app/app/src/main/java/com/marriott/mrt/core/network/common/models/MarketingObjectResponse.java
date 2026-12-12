package com.marriott.mrt.core.network.common.models;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.response.NetworkResponse;
import com.marriott.mrt.core.util.IntegerConstants;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import androidx.annotation.NonNull;

public class MarketingObjectResponse extends NetworkResponse implements Parcelable {
    @SerializedName("keyColorHexString")
    private String keyColorHexString;

    @SerializedName("secondaryKeyColorHexString")
    private String secondaryKeyColorHexString;

    @SerializedName("gradientColorHexString")
    private String gradientColorHexString;

    @SerializedName("gradientOpacity")
    private Float gradientOpacity;

    @SerializedName("imageURL")
    private String imageURL;

    @SerializedName("imageWidth")
    private Integer imageWidth;

    @SerializedName("imageHeight")
    private Integer imageHeight;

    @SerializedName("imageFocalPointX")
    private Integer imageFocalPointX;

    @SerializedName("imageFocalPointY")
    private Integer imageFocalPointY;

    @SerializedName("promoBoxPositionLandscape")
    private String promoBoxPositionLandscape;

    @SerializedName("promoBoxPositionPortrait")
    private String promoBoxPositionPortrait;

    @SerializedName("promoBoxWidthRatioLandscape")
    private float promoBoxWidthRatioLandscape;

    @SerializedName("promoBoxWidthRatioPortrait")
    private float promoBoxWidthRatioPortrait;

    @SerializedName("Category")
    private String category;

    @SerializedName("headlineText")
    private String headlineText;

    @SerializedName("bodyText")
    private String bodyText;

    @SerializedName("callToActionText")
    private String callToActionText;

    @SerializedName("destinationURL")
    private String destinationURL;

    @SerializedName("accessibilityLabel")
    private String accessibilityLabel;

    @SerializedName("analyticsName")
    private String analyticsName;

    @SerializedName("usageRightsExpirationDate")
    private String usageRightsExpirationDate;

    @SerializedName("offerExpirationDate")
    private String offerExpirationDate;

    @SerializedName("domainName")
    private String domainName;

    @SerializedName("lookupName")
    private String lookupName;

    @SerializedName("imagePropertyIdentifier")
    private String imagePropertyIdentifier;

    @SerializedName("marriottURL")
    private String marriottURL;

    @SerializedName("isMVP")
    private Boolean shouldDisplayMVPContent;

    @SerializedName("isChasePreQualificationEnabled")
    private boolean isChasePreQualificationEnabled = true;

    private transient boolean mIsTracked;

    public MarketingObjectResponse() {
        super();
    }

    protected MarketingObjectResponse(String imageURL, Integer imageFocalPointX, Integer imageFocalPointY,
            Integer sourceWidth, Integer sourceHeight, String headlineText) {

        this.imageURL = imageURL;
        this.imageFocalPointX = imageFocalPointX;
        this.imageFocalPointY = imageFocalPointY;
        this.imageWidth = sourceWidth;
        this.imageHeight = sourceHeight;
        this.headlineText = headlineText;
    }

    protected MarketingObjectResponse(Parcel in) {
        super(in);
        keyColorHexString = in.readString();
        secondaryKeyColorHexString = in.readString();
        gradientColorHexString = in.readString();
        gradientOpacity = (Float) in.readValue(Float.class.getClassLoader());
        imageURL = in.readString();
        imageWidth = (Integer) in.readValue(Integer.class.getClassLoader());
        imageHeight = (Integer) in.readValue(Integer.class.getClassLoader());
        imageFocalPointX = (Integer) in.readValue(Integer.class.getClassLoader());
        imageFocalPointY = (Integer) in.readValue(Integer.class.getClassLoader());
        promoBoxPositionLandscape = in.readString();
        promoBoxPositionPortrait = in.readString();
        promoBoxWidthRatioLandscape = in.readFloat();
        promoBoxWidthRatioPortrait = in.readFloat();
        category = in.readString();
        headlineText = in.readString();
        bodyText = in.readString();
        callToActionText = in.readString();
        destinationURL = in.readString();
        accessibilityLabel = in.readString();
        analyticsName = in.readString();
        usageRightsExpirationDate = in.readString();
        offerExpirationDate = in.readString();
        lookupName = in.readString();
        mIsTracked = in.readByte() != 0;
        domainName = in.readString();
        imagePropertyIdentifier = in.readString();
        marriottURL = in.readString();
        shouldDisplayMVPContent = in.readByte() == -1 ? null : in.readByte() != 0;
        isChasePreQualificationEnabled = in.readByte() != 0;
    }

    @Override
    public int describeContents() {
        super.describeContents();
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        super.writeToParcel(dest, flags);
        dest.writeString(keyColorHexString);
        dest.writeString(secondaryKeyColorHexString);
        dest.writeString(gradientColorHexString);
        dest.writeValue(gradientOpacity);
        dest.writeString(imageURL);
        dest.writeValue(imageWidth);
        dest.writeValue(imageHeight);
        dest.writeValue(imageFocalPointX);
        dest.writeValue(imageFocalPointY);
        dest.writeString(promoBoxPositionLandscape);
        dest.writeString(promoBoxPositionPortrait);
        dest.writeFloat(promoBoxWidthRatioLandscape);
        dest.writeFloat(promoBoxWidthRatioPortrait);
        dest.writeString(category);
        dest.writeString(headlineText);
        dest.writeString(bodyText);
        dest.writeString(callToActionText);
        dest.writeString(destinationURL);
        dest.writeString(accessibilityLabel);
        dest.writeString(analyticsName);
        dest.writeString(usageRightsExpirationDate);
        dest.writeString(offerExpirationDate);
        dest.writeString(lookupName);
        dest.writeValue(mIsTracked ? 1 : 0);
        dest.writeString(domainName);
        dest.writeString(imagePropertyIdentifier);
        dest.writeString(marriottURL);
        dest.writeByte((byte) (shouldDisplayMVPContent == null ? -1 : (shouldDisplayMVPContent ? 1 : 0)));
        dest.writeByte((byte)  (isChasePreQualificationEnabled ? 1 : 0));
    }

    public static final Creator<MarketingObjectResponse> CREATOR = new Creator<MarketingObjectResponse>() {
        @Override
        public MarketingObjectResponse createFromParcel(Parcel in) {
            return new MarketingObjectResponse(in);
        }

        @Override
        public MarketingObjectResponse[] newArray(int size) {
            return new MarketingObjectResponse[size];
        }
    };

    public String getKeyColorHexString() {
        return keyColorHexString;
    }

    public String getSecondaryKeyColorHexString() {
        return secondaryKeyColorHexString;
    }

    public String getGradientColorHexString() {
        return gradientColorHexString;
    }

    public Float getGradientOpacity() {
        return gradientOpacity;
    }

    public String getImageURL() {
        return imageURL;
    }

    public Integer getImageWidth() {
        return imageWidth;
    }

    public Integer getImageHeight() {
        return imageHeight;
    }

    public Integer getImageFocalPointX() {
        return imageFocalPointX;
    }

    public Integer getImageFocalPointY() {
        return imageFocalPointY;
    }

    public String getPromoBoxPositionLandscape() {
        return promoBoxPositionLandscape;
    }

    public String getPromoBoxPositionPortrait() {
        return promoBoxPositionPortrait;
    }

    public String getHeadlineText() {
        return headlineText;
    }

    public String getBodyText() {
        return bodyText;
    }

    public String getCallToActionText() {
        return callToActionText;
    }

    public String getDestinationURL() {
        return destinationURL;
    }

    public String getAccessibilityLabel() {
        return accessibilityLabel;
    }

    public String getUsageRightsExpirationDate() {
        return usageRightsExpirationDate;
    }

    public String getOfferExpirationDate() {
        return offerExpirationDate;
    }

    public float getPromoBoxWidthRatioLandscape() {
        return promoBoxWidthRatioLandscape;
    }

    public float getPromoBoxWidthRatioPortrait() {
        return promoBoxWidthRatioPortrait;
    }

    public String getCategory() {
        return category;
    }

    public String getAnalyticsName() {
        return analyticsName;
    }

    public String getImagePropertyIdentifier() {
        return imagePropertyIdentifier;
    }

    public String getMarriottURL() {
        return marriottURL;
    }

    public void setKeyColorHexString(String keyColorHexString) {
        this.keyColorHexString = keyColorHexString;
    }

    public void setSecondaryKeyColorHexString(String secondaryKeyColorHexString) {
        this.secondaryKeyColorHexString = secondaryKeyColorHexString;
    }

    public void setGradientColorHexString(String gradientColorHexString) {
        this.gradientColorHexString = gradientColorHexString;
    }

    public void setGradientOpacity(Float gradientOpacity) {
        this.gradientOpacity = gradientOpacity;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public void setImageWidth(Integer imageWidth) {
        this.imageWidth = imageWidth;
    }

    public void setImageHeight(Integer imageHeight) {
        this.imageHeight = imageHeight;
    }

    public void setImageFocalPointX(Integer imageFocalPointX) {
        this.imageFocalPointX = imageFocalPointX;
    }

    public void setImageFocalPointY(Integer imageFocalPointY) {
        this.imageFocalPointY = imageFocalPointY;
    }

    public void setPromoBoxPositionLandscape(String promoBoxPositionLandscape) {
        this.promoBoxPositionLandscape = promoBoxPositionLandscape;
    }

    public void setPromoBoxPositionPortrait(String promoBoxPositionPortrait) {
        this.promoBoxPositionPortrait = promoBoxPositionPortrait;
    }

    public void setHeadlineText(String headlineText) {
        this.headlineText = headlineText;
    }

    public void setBodyText(String bodyText) {
        this.bodyText = bodyText;
    }

    public void setCallToActionText(String callToActionText) {
        this.callToActionText = callToActionText;
    }

    public void setDestinationURL(String destinationURL) {
        this.destinationURL = destinationURL;
    }

    public void setAccessibilityLabel(String accessibilityLabel) {
        this.accessibilityLabel = accessibilityLabel;
    }

    public void setUsageRightsExpirationDate(String usageRightsExpirationDate) {
        this.usageRightsExpirationDate = usageRightsExpirationDate;
    }

    public void setOfferExpirationDate(String offerExpirationDate) {
        this.offerExpirationDate = offerExpirationDate;
    }

    public String getLookupName() {
        return lookupName;
    }

    public void setLookupName(String lookupName) {
        this.lookupName = lookupName;
    }

    public boolean isTracked() {
        return mIsTracked;
    }

    public void setTracked(boolean tracked) {
        mIsTracked = tracked;
    }

    public String getDomainName() {
        return domainName;
    }

    public void setDomainName(String domainName) {
        this.domainName = domainName;
    }

    public void setPromoBoxWidthRatioLandscape(float promoBoxWidthRatioLandscape) {
        this.promoBoxWidthRatioLandscape = promoBoxWidthRatioLandscape;
    }

    public void setPromoBoxWidthRatioPortrait(float promoBoxWidthRatioPortrait) {
        this.promoBoxWidthRatioPortrait = promoBoxWidthRatioPortrait;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setAnalyticsName(String analyticsName) {
        this.analyticsName = analyticsName;
    }

    public void setImagePropertyIdentifier(String imagePropertyIdentifier) {
        this.imagePropertyIdentifier = imagePropertyIdentifier;
    }

    public void setMarriottURL(String marriottURL) {
        this.marriottURL = marriottURL;
    }

    public Boolean shouldDisplayMVPContent() {
        return shouldDisplayMVPContent;
    }

    public boolean isNotEmpty() {
        return StringUtils.isNotEmpty(headlineText)
               && StringUtils.isNotEmpty(callToActionText)
               && StringUtils.isNotEmpty(bodyText);
    }

    public boolean isChasePreQualificationEnabled() {
        return isChasePreQualificationEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        MarketingObjectResponse that = (MarketingObjectResponse) o;

        return new EqualsBuilder()
                .append(promoBoxWidthRatioLandscape, that.promoBoxWidthRatioLandscape)
                .append(promoBoxWidthRatioPortrait, that.promoBoxWidthRatioPortrait)
                .append(mIsTracked, that.mIsTracked)
                .append(keyColorHexString, that.keyColorHexString)
                .append(secondaryKeyColorHexString, that.secondaryKeyColorHexString)
                .append(gradientColorHexString, that.gradientColorHexString)
                .append(gradientOpacity, that.gradientOpacity)
                .append(imageURL, that.imageURL)
                .append(imageWidth, that.imageWidth)
                .append(imageHeight, that.imageHeight)
                .append(imageFocalPointX, that.imageFocalPointX)
                .append(imageFocalPointY, that.imageFocalPointY)
                .append(promoBoxPositionLandscape, that.promoBoxPositionLandscape)
                .append(promoBoxPositionPortrait, that.promoBoxPositionPortrait)
                .append(category, that.category)
                .append(headlineText, that.headlineText)
                .append(bodyText, that.bodyText)
                .append(callToActionText, that.callToActionText)
                .append(destinationURL, that.destinationURL)
                .append(accessibilityLabel, that.accessibilityLabel)
                .append(analyticsName, that.analyticsName)
                .append(usageRightsExpirationDate, that.usageRightsExpirationDate)
                .append(offerExpirationDate, that.offerExpirationDate)
                .append(domainName, that.domainName)
                .append(lookupName, that.lookupName)
                .append(imagePropertyIdentifier, that.imagePropertyIdentifier)
                .append(marriottURL, that.marriottURL)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(IntegerConstants.INITIAL_ODD_NUMBER, IntegerConstants.MULTIPLIER_ODD_NUMBER)
                .append(keyColorHexString)
                .append(secondaryKeyColorHexString)
                .append(gradientColorHexString)
                .append(gradientOpacity)
                .append(imageURL)
                .append(imageWidth)
                .append(imageHeight)
                .append(imageFocalPointX)
                .append(imageFocalPointY)
                .append(promoBoxPositionLandscape)
                .append(promoBoxPositionPortrait)
                .append(promoBoxWidthRatioLandscape)
                .append(promoBoxWidthRatioPortrait)
                .append(category)
                .append(headlineText)
                .append(bodyText)
                .append(callToActionText)
                .append(destinationURL)
                .append(accessibilityLabel)
                .append(analyticsName)
                .append(usageRightsExpirationDate)
                .append(offerExpirationDate)
                .append(domainName)
                .append(lookupName)
                .append(mIsTracked)
                .append(imagePropertyIdentifier)
                .append(marriottURL)
                .toHashCode();
    }

    @Override
    public String toString() {
        return analyticsName == null || analyticsName.trim().isEmpty() ? new ToStringBuilder(this)
                .append("keyColorHexString", keyColorHexString)
                .append("secondaryKeyColorHexString", secondaryKeyColorHexString)
                .append("gradientColorHexString", gradientColorHexString)
                .append("gradientOpacity", gradientOpacity)
                .append("imageURL", imageURL)
                .append("imageWidth", imageWidth)
                .append("imageHeight", imageHeight)
                .append("imageFocalPointX", imageFocalPointX)
                .append("imageFocalPointY", imageFocalPointY)
                .append("promoBoxPositionLandscape", promoBoxPositionLandscape)
                .append("promoBoxPositionPortrait", promoBoxPositionPortrait)
                .append("promoBoxWidthRatioLandscape", promoBoxWidthRatioLandscape)
                .append("promoBoxWidthRatioPortrait", promoBoxWidthRatioPortrait)
                .append("category", category)
                .append("headlineText", headlineText)
                .append("bodyText", bodyText)
                .append("callToActionText", callToActionText)
                .append("destinationURL", destinationURL)
                .append("accessibilityLabel", accessibilityLabel)
                .append("analyticsName", analyticsName)
                .append("usageRightsExpirationDate", usageRightsExpirationDate)
                .append("offerExpirationDate", offerExpirationDate)
                .append("domainlookupNameName", domainName)
                .append("lookupName", lookupName)
                .append("mIsTracked", mIsTracked)
                .append("imagePropertyIdentifier", imagePropertyIdentifier)
                .append("marriottURL", marriottURL)
                .toString() : analyticsName;
    }
}

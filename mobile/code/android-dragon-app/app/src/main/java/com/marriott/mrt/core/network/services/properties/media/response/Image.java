package com.marriott.mrt.core.network.services.properties.media.response;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;
import com.marriott.mrt.core.network.GsonObject;
import com.marriott.mrt.core.network.common.models.Type;

/**
 * Created by abarb345 on 7/21/16.
 */
public class Image extends GsonObject implements Parcelable {

    public static final String CODE_IMAGE = "image";
    public static final String CODE_STANDARD = "standard";

    @SerializedName("type")
    private Type type;

    @SerializedName("name")
    private String name;

    @SerializedName("url")
    private String url;

    @SerializedName("height")
    private String height;

    @SerializedName("width")
    private String width;

    @SerializedName("alternateText")
    private String alternateText;

    @SerializedName("author")
    private String author;

    @SerializedName("copyrightStatus")
    private String copyrightStatus;

    @SerializedName("copyrightNotice")
    private String copyrightNotice;

    @SerializedName("keywords")
    private String keywords;

    @SerializedName("altImageUrl")
    private String altImageUrl;

    public Image() {
    }

    private Image(Parcel in) {
        type = in.readParcelable(Type.class.getClassLoader());
        name = in.readString();
        url = in.readString();
        altImageUrl = in.readString();
        height = in.readString();
        width = in.readString();
        alternateText = in.readString();
        author = in.readString();
        copyrightStatus = in.readString();
        copyrightNotice = in.readString();
        keywords = in.readString();
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeParcelable(type, flags);
        dest.writeString(name);
        dest.writeString(url);
        dest.writeString(altImageUrl);
        dest.writeString(height);
        dest.writeString(width);
        dest.writeString(alternateText);
        dest.writeString(author);
        dest.writeString(copyrightStatus);
        dest.writeString(copyrightNotice);
        dest.writeString(keywords);
    }

    public static final Creator<Image> CREATOR = new Creator<Image>() {
        @Override
        public Image createFromParcel(Parcel in) {
            return new Image(in);
        }

        @Override
        public Image[] newArray(int size) {
            return new Image[size];
        }
    };

    public Type getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public String getAltImageUrl() {
        return altImageUrl;
    }

    public String getHeight() {
        return height;
    }

    public String getWidth() {
        return width;
    }

    public String getAlternateText() {
        return alternateText;
    }

    public String getAuthor() {
        return author;
    }

    public String getCopyrightStatus() {
        return copyrightStatus;
    }

    public String getCopyrightNotice() {
        return copyrightNotice;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setAltImageUrl(String altImageUrl) {
        this.altImageUrl = altImageUrl;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public void setWidth(String width) {
        this.width = width;
    }

    public void setAlternateText(String alternateText) {
        this.alternateText = alternateText;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setCopyrightStatus(String copyrightStatus) {
        this.copyrightStatus = copyrightStatus;
    }

    public void setCopyrightNotice(String copyrightNotice) {
        this.copyrightNotice = copyrightNotice;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }
}

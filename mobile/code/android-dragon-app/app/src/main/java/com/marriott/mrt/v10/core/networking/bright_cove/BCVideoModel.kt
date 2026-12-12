package com.marriott.mrt.v10.core.networking.bright_cove

import androidx.media3.common.MimeTypes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.StringConstants.SCHEME_HTTPS

@Entity
data class BCVideoModel(
        @PrimaryKey @SerializedName("id") val id: String,
        @SerializedName("poster") val posterImageUrl: String? = null,
        @SerializedName("thumbnail") val thumbImageUrl: String? = null,
        @SerializedName("sources") val videoContent: List<BCVideoContent> = emptyList(),
) : BaseModel(currentModelVersion = 1) {
    data class BCVideoContent(
            @SerializedName("src") val videoUrl: String,
            @SerializedName("type") val mediaType: String? = null,
    )

    /**
     * Returns the video url and type for the preferred Video. Defaults to Dash and
     * returns MP4 if nothing else is present. null only if model is empty
     *
     * Pair<URL, MimeType>
     */
    fun getPreferredVideo(type: String = MimeTypes.APPLICATION_MPD): Pair<String, String>? {
        var preferred = videoContent.firstOrNull {
            it.mediaType.equals(type, true) && it.videoUrl.startsWith(SCHEME_HTTPS)
        }
        var foundType = type
        if (preferred == null) {
            //look for null/empty which should be MP4
            preferred = videoContent.firstOrNull {
                it.mediaType.isNullOrEmpty() && it.videoUrl.startsWith(SCHEME_HTTPS)
            }
            foundType = MimeTypes.APPLICATION_MP4
        }

        return preferred?.let {
            Pair(preferred.videoUrl, foundType)
        }
    }
}

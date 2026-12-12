package com.marriott.mrt.v10.core.repositories.dem

import android.content.Context
import androidx.annotation.RawRes
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.readResourceFile
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.dem.DEMRequestHelper
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.CustomizeTargetResponse
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.lang.reflect.Type
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DEMCustomizeContentRepository @Inject constructor(
        @ApplicationContext private val context: Context,
        private val demRepository: DEMContentRepository,
        private val dateResolver: MRTDateResolver,
        private val demRequestHelper: DEMRequestHelper
) {
    val tag: String? by lazy { DEMCustomizeContentRepository::class.simpleName }

    /**
     * Method to call a single Mbox and return customize response data structure
     */
    fun fetchCustomizeSourceContent(
            demList: List<DEMParameter>,
            mboxMap: Map<String, Type>,
            hasExpired: ExpiryPolicy<List<BaseModel>>,
            shouldRefresh: ExpiryPolicy<List<BaseModel>>
    ) = flow {
        demRepository.getDynamicContent(demList)
                .observe(hasExpired, shouldRefresh)
                .filterTerminalValues()
                .collect {
                    val state = when (it) {
                        is LoadingState.Error -> LoadingState.Error(error = it.getApiError())
                        else -> LoadingState.Success(
                                value = ArrayList(processDEMModels(it, mboxMap).values)
                        )
                    }
                    emit(state)
                }
    }

    private suspend fun processDEMModels(
            demModels: LoadingState<List<DEMModel>>,
            mboxMap: Map<String, Type>,
    ): Map<String, CustomizeTargetResponse> = withContext(Dispatchers.Default) {
        val map = LinkedHashMap<String, CustomizeTargetResponse>()
        val currentTime = System.currentTimeMillis()
        demModels.value()?.forEach { demModel ->
            TLogger.d(tag, "TARGET KEY ${demModel.adobeTargetKey}")
            mboxMap[demModel.adobeTargetKey]?.let { type ->
                with(CustomizeTargetResponse.parse(demModel, type)) {
                    copy(contentList = contentList?.filterNot { content ->
                        val expirationDate = content.fetchExpirationDate().parseExpirationDate(dateResolver)
                        expirationDate != null && expirationDate < currentTime
                    })
                }
            }?.addModelToMap(map)
        }
        map
    }

    fun loadSourceContent(@RawRes localResourceId: Int): JsonElement? {
        val json = context.readResourceFile(localResourceId)
        if (json.isNullOrEmpty()) return null

        return demRequestHelper.processCustomizeSourceContent(json)
                .lineUpItems?.firstOrNull()?.customizeSourceContent
    }

    inline fun <reified T> parseSourceContent(jsonElement: JsonElement?): List<T>? {
        jsonElement ?: return null

        return jsonElement.takeIf { it.isJsonArray }?.toString()?.let {
            try {
                Gson().fromJson<List<T>>(it, object : TypeToken<List<T>>() {}.type)
            } catch (_: Exception) {
                null
            }
        }
    }
}

private fun String?.parseExpirationDate(dateResolver: MRTDateResolver): Long? {
    return this?.let {
        try {
            dateResolver.getDateFormatter(R.string.DEM_CONTENT_EXPIRATION_TIMESTAMP)
                    .parse(it)?.time
        } catch (e: Exception) {
            null
        }
    }
}
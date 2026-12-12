package com.marriott.mrt.v10.core.repositories.kill_switch

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.Either.Failure
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.network.services.config.ConfigService
import com.marriott.mrt.core.network.services.config.response.KillSwitchResponse
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule.DSAPCONFIG_ENDPOINT
import com.marriott.mrt.v10.core.networking.fetchRequestWithDefault
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillFlagKeys
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillSwitchModel
import com.marriott.mrt.v10.core.util.RuleKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

class KillSwitchBuilder @Inject constructor(
        @Named(DSAPCONFIG_ENDPOINT) val endpoint: RetrofitEndpoint
) {

    suspend fun build(existingModel: KillSwitchModel?): Either<KillSwitchModel, ApiError> =
            withContext(Dispatchers.IO) {
                // check if we have a last known model
                val checkLastModified = existingModel?.lastModified
                val response = fetchRequestWithDefault<KillSwitchResponse, KillSwitchResponse>(
                        executeNetworkRequest = {
                            endpoint.service<ConfigService>().checkKillSwitch(checkLastModified)
                        },
                        shouldUseDefault = { false }
                )
                when {
                    response?.isHttpStatusCodeSuccess() == true -> {
                        // successful response - build new model
                        Either.Success(populateKillSwitchModel(response))
                    }

                    existingModel != null -> {
                        // failed response - keep last-known model
                        Either.Success(existingModel)
                    }

                    else -> {
                        Failure(reason = ApiError(message = "Failed to check app status."))
                    }
                }
            }

    private fun populateKillSwitchModel(killSwitchResponse: KillSwitchResponse?): KillSwitchModel =
            KillSwitchModel(
                    lastModified = killSwitchResponse?.lastModified,
                    killSwitch = killSwitchResponse?.isSwitchEnabled ?: false,
                    killSwitchByLanguage = killSwitchResponse?.killAndroidByLanguage?.mapValues {
                        it.value.killValue
                    } ?: emptyMap(),
                    killTiers = killSwitchResponse?.killAndroidTiers ?: emptyList(),
                    killFlags = killSwitchResponse?.killFlags
                            ?.filterKeys {
                                it == KillFlagKeys.KEY_KILL || it.startsWith("${KillFlagKeys.KEY_KILL}_")
                            }?.mapValues {
                                if (it.value is Boolean) {
                                    listOf(mapOf(RuleKeys.KEY_VALUE to it.value as Boolean))
                                } else if ((it.value as? String)?.toBooleanStrictOrNull() != null) {
                                    listOf(mapOf(RuleKeys.KEY_VALUE to (it.value as String).toBooleanStrict()))
                                } else {
                                    try {
                                        // treating the values in the Map as an Any to support
                                        // multiple value types and to ensure backwards compatibility
                                        // as these change in the future
                                        Gson().fromJson(
                                                Gson().toJson(it.value),
                                                object : TypeToken<List<Map<String, Any?>>>() {}.type
                                        )
                                    } catch (e: JsonParseException) {
                                        emptyList()
                                    }
                                }
                            }
                            ?: emptyMap(),
                    killFlagsTiers = killSwitchResponse?.killFlags
                            ?.filterKeys { it.startsWith(KillFlagKeys.KEY_KILL_TIER) }
                            ?.mapValues { it.value.toString() }
                            ?: emptyMap(),
                    killFlagsMessages = killSwitchResponse?.killFlags
                            ?.filterKeys { it.startsWith(KillFlagKeys.KEY_MESSAGE) }
                            ?.filterValues { (it as? String) != null }
                            ?.mapValues { it.value as String }
                            ?: emptyMap()

            )

}

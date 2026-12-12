package com.marriott.mrt.v10.core.persistence.models.kill_switch

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.extensions.toBooleanStrictOrNullIgnoreCase
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillFlagKeys.KEY_KILL
import java.util.Locale

@Entity
data class KillSwitchModel(
        @PrimaryKey
        val primaryKey: String = "KillSwitchPrimaryKey",
        val lastModified: String?,
        val killSwitch: Boolean,
        val killSwitchByLanguage: Map<String, Boolean>,
        val killTiers: List<String>,
        // below this are new kill values added in 10.13.0
        val killFlags: Map<String, List<Map<String, Any?>>>,
        val killFlagsTiers: Map<String, String>,
        val killFlagsMessages: Map<String, String>
) : BaseModel(currentModelVersion = 1) {

    /**
     * Check if the kill switch is on. This will first check the [killFlags] that were added in
     * version 10.13.0. If no value is found in those flags, this will fall back to checking the
     * original [killSwitch] and [killSwitchByLanguage] values.
     *
     * @return True if the kill switch is on.
     */
    fun isKillSwitchOn(): Boolean {
        val keyFlagUtils = MainApplication.instance.keyFlagUtils
        return keyFlagUtils.getValueWithRules(keyFlagUtils.getValue<List<Map<String, Any?>>?>(KEY_KILL, killFlags))?.toBooleanStrictOrNullIgnoreCase()
                ?: run {
                    // no usable value from new kill flags - fall back to old kill switches
                    killSwitch || killSwitchByLanguage.getOrDefault(Locale.getDefault().language, false)
                }
    }
}

object KillFlagKeys {
    const val KEY_KILL = "Kill"
    const val KEY_KILL_TIER = "KillTier"
    const val KEY_MESSAGE = "Message"
}

package com.marriott.mrt.v10.core.persistence.models

import androidx.room.Ignore
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.util.LocaleUtils

/**
 * Base class that should be extended by all [androidx.room.Room] models in
 * the app. These implementing classes will be annotated with [@Entity] so Room can use them.
 * This base class provides common values that are needed by all models. These include values like
 * the language of the model, the time the model was last updated, etc.
 */
abstract class BaseModel(
        /**
         * Current model version in codebase. Make sure return value is a constant at runtime.
         *
         * **NOTE:** Ignore for Room persistence.
         *
         * This value is used at runtime to check version saved to disk versus model object version in codebase.
         * Idea is that if model object structure changes, we can discard old data read from disk
         * if the persisted data isn't at the latest version. This way we won't be reading invalid data.
         * If persisted, the check would be meaningless.
         *
         * @see [modelVersion]
         */
        @Ignore
        val currentModelVersion: Int,

        /**
         * The version of this model as persisted, can be compared against the value returned by [currentModelVersion].
         * Versions older than [currentModelVersion] should be most likely ignored from database.
         */
        var modelVersion: ModelVersion = ModelVersion.invalid(),

        /**
         * The language of this model, can be compared against current device language.
         * Most likely we shouldn't be displaying data from disk that is in different language than the
         * current language.
         */
        var modelLanguage: String? = null,

        /**
         * The time when this model was cached, can be compared against current time to determine how old.
         * We can refresh old data, but still display or used it while refresh is happening.
         * Very old data can be deemed so old it shouldn't be used or displayed at all.
         */
        var modelUpdateTime: ModelUpdateTime = ModelUpdateTime.invalid(),
)

/**
 * Copies [BaseModel] fields from one object to the receiver.
 * This is useful when updating a model object with new information coming from server,
 * which can be done by using Kotlin data class [copy()] method which allows you to make a copy,
 * but override some properties. That method won't copy these super class value, which is why
 * this method exists.
 *
 * For example, when updating a single property in a model object, the pattern to use is this:
 * ```
 *     val new = existing.copy(someProperty = newValue).copyModelInfo(existing)
 * ```
 *
 * If these [BaseModel] fields haven't been copied to the new object, saving to Room will cause a
 * runtime exception.
 */
fun <T : BaseModel> T.copyModelInfo(other: T): T {
    modelUpdateTime = other.modelUpdateTime
    modelLanguage = other.modelLanguage
    modelVersion = other.modelVersion
    return this
}

class ModelUpdateTime(
        val time: Long?
) {
    companion object {
        fun invalid() = ModelUpdateTime(time = null)
        fun now() = ModelUpdateTime(time = System.currentTimeMillis())
    }
}

class ModelVersion(
        val version: Int
) {
    companion object {
        fun invalid() = ModelVersion(version = 0)
        fun latest(currentModelVersion: Int) = ModelVersion(version = currentModelVersion)
    }
}

fun populateDefaultModelData(model: BaseModel) {
    model.modelUpdateTime = ModelUpdateTime.now()
    model.modelLanguage = LocaleUtils.getDeviceLanguageOrTag()
    model.modelVersion = ModelVersion.latest(model.currentModelVersion)
}

/**
 * Like PopulateDefaultModelData function but easier access.
 */
fun <T : BaseModel> T.addDefaultModelData() = apply {
    populateDefaultModelData(this)
}

/**
 * Convenience method for checking if a model has expired based on the [ExpiryPolicy] provided.
 */
fun <T : BaseModel> T.hasExpired(expirePolicy: ExpiryPolicy<T>) = expirePolicy(this)

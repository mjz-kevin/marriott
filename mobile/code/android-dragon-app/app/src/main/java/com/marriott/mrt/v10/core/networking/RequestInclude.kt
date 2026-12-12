package com.marriott.mrt.v10.core.networking

import com.marriott.mrt.core.network.request.IncludeParam

/**
 * Interface for request includes used by EAPIs.
 * The point of this interface is that each EAPI has an associated enum for it's includes.
 * This way we don't deal with raw strings. That helps catch errors where someone would be accidentally
 * be passing wrong include to a network request aggregator. Type system would catch that.
 * When using strings, anything goes, and the compiler cannot help us catch errors.
 */
interface RequestInclude {
    val paramName: String
}

/**
 * Creates an [IncludeParam] instance from given list of [RequestInclude]s.
 */
fun <T : RequestInclude> buildIncludes(includes: List<T>): IncludeParam {
    return IncludeParam.Builder()
            .setIncludeParamList(includes.map { it.paramName })
            .build()
}

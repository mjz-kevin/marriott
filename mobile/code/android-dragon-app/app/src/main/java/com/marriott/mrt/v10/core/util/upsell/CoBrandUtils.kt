package com.marriott.mrt.v10.core.util.upsell

object CoBrandUtils {

    /**
     * Apply Regex to identify(first match only) start/end indices within input string.
     * Match & replace all occurrences of string.
     *
     * @param input String to format
     * @param regex Regular Expression to apply to input String
     * @param stringMatch Substring to match on
     * @param stringReplacement Replacement for Substring match
     *
     * @return Triple<Int, Int, String>?
     *              Int - start index
     *              Int - end index
     *              String - string result
     */
    fun getFormatParams(
            input: String,
            regex: Regex,
            stringMatch: String? = null,
            stringReplacement: String? = null
    ): Triple<Int, Int, String>? {
        regex.find(input)?.let { match ->
            if (match.groupValues.isNotEmpty()) {
                var targetStr = match.groupValues[0]

                // stringReplacement can be an empty string
                if (!stringMatch.isNullOrEmpty() && stringReplacement != null) {
                    targetStr = targetStr.replace(stringMatch, stringReplacement, true)
                }

                val stringLen = targetStr.length
                val subStrings = regex.split(input)

                // looks for first match only, so there will be at most 2 substrings
                if (subStrings.isNotEmpty() && subStrings.size == 2) {
                    val start = subStrings[0].length
                    val end = start + stringLen

                    val strToFormat = "${subStrings[0]}$targetStr${subStrings[1]}"
                    return Triple(start, end, strToFormat)
                }
            }
        }
        return null
    }

}

package com.marriott.mrt.core_test

object Tools {

    /**
     * Generates a Random String with the provided length. Defaults to a length of 8.
     */
    fun generateString(length: Int = 8): String {
        val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..length)
                .map { allowedChars.random() }
                .joinToString("")
    }

}

package com.marriott.mrt.core_test

import com.google.common.truth.Truth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals

/**
 * Extension function for asserting an object is an instance of a specific class.
 * Allows you to write
 * someObject isInstanceOf someOtherObject::class.java
 */
infix fun Any?.isInstanceOf(clazz: Class<*>) {
    Truth.assertThat(this).isInstanceOf(clazz)
}

/**
 * Extension function for asserting an object is NOT an instance of a specific class.
 * Allows you to write
 * someObject isNotInstanceOf someOtherObject::class.java
 */
infix fun Any?.isNotInstanceOf(clazz: Class<*>) {
    Truth.assertThat(this).isNotInstanceOf(clazz)
}

/**
 * Extension function for asserting items are equal. Allows you to write
 * someObject isEqualTo someOtherObject
 */
infix fun Any?.isEqualTo(other: Any?) {
    assertEquals(other, this)
}

/**
 * Extension function for asserting items are not equal. Allows you to write
 * someObject isEqualNotTo someOtherObject
 */
infix fun Any?.isNotEqualTo(other: Any?) {
    assertNotEquals(other, this)
}

/**
 * Extension function to assert that an object is not null
 */
fun Any?.isNotNull() {
    assert(this != null)
}

/**
 * Extension function to assert that an object is null
 */
fun Any?.isNull() {
    assert(this == null)
}

/**
 * Extension function to assert that a boolean is true
 */
fun Boolean?.isTrue() {
    assert(this == true)
}

/**
 * Extension function to assert that a boolean is false
 */
fun Boolean?.isFalse() {
    assert(this == false)
}

fun String.isNotEmptyString() {
    assert(this.isNotEmpty())
}

fun String.isEmptyString() {
    assert(this.isEmpty())
}

/**
 * Extension that asserts a value is less than another
 */
infix fun Int.isLessThan(other: Int) {
    assert(this < other)
}

/**
 * Extension that asserts a value is less than or equal to another
 */
infix fun Int.isAtMost(other: Int) {
    assert(this <= other)
}

/**
 * Extension that asserts a value is greater than another
 */
infix fun Int.isMoreThan(other: Int) {
    assert(this > other)
}

/**
 * Extension that asserts a value is greater than or equal to another
 */
infix fun Int.isAtLeast(other: Int) {
    assert(this >= other)
}

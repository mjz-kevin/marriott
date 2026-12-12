package com.marriott.mrt

import androidx.test.runner.AndroidJUnit4
import com.google.gson.JsonParser
import com.marriott.mrt.v10.core.persistence.DateConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class DateConverterTest {

    @Test
    fun testAllFormatsConversion() {
        // Test data: format string to test date string pairs
        val testCases = listOf(
            // Format 1: "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
            Pair("2023-10-25T14:30:45.123Z", Date(1698244245123)),

            // Format 2: "yyyy-MM-dd'T'HH:mm:ss'Z'"
            Pair("2023-10-25T14:30:45Z", Date(1698244245000)),

            // Format 3: "dd-MMM-yyyy HH:mm:ss"
            Pair("25-Oct-2023 14:30:45", Date(1698244245000)),

            // Format 4: "dd-MMM-yyyy"
            Pair("25-Oct-2023", Date(1698192000000)), // Time should be 00:00:00 UTC

            // Format 5: "MMM dd, yyyy"
            Pair("Oct 25, 2023", Date(1698192000000)), // Time should be 00:00:00 UTC

            // Format 6: "yyyy-MM-dd HH:mm:ss"
            Pair("2023-10-25 14:30:45", Date(1698244245000)),

            // Format 7: "yyyy-MM-dd"
            Pair("2023-10-25", Date(1698192000000)), // Time should be 00:00:00 UTC
        )

        testCases.forEachIndexed { index, (dateString, expectedDate) ->
            // Test string to date conversion
            val convertedDate = DateConverter.fromTimestampNullable(dateString)
            assertNotNull("Format ${index + 1} should parse successfully: $dateString", convertedDate)

            // Test date to string conversion (should use ISO format)
            val convertedBack = DateConverter.dateToTimestamp(convertedDate)
            assertNotNull("Converted date should not be null", convertedBack)

            // Test that the converted date matches expected date (within 1 second tolerance for formats without milliseconds)
            val tolerance = if (index == 0) 1L else 1000L // First format has milliseconds, others don't
            assertTrue(
                "Format ${index + 1} date should be close to expected: $convertedDate vs $expectedDate",
                abs(convertedDate!!.time - expectedDate.time) <= tolerance
            )
        }
    }

    @Test
    fun testNumericTimestamp() {
        // Test numeric timestamp conversion
        val timestamp = "1698244245123"
        val expectedDate = Date(1698244245123)

        val convertedDate = DateConverter.fromTimestampNullable(timestamp)
        assertNotNull("Numeric timestamp should parse successfully", convertedDate)
        assertEquals(expectedDate, convertedDate)

        // Test conversion back to string
        val convertedBack = DateConverter.dateToTimestamp(convertedDate)
        assertNotNull("Converted timestamp should not be null", convertedBack)
    }

    @Test
    fun testDateComparisons() {
        // Test dates for before/after/equals comparisons
        val earlierDateStr = "2023-10-25T10:00:00Z"
        val laterDateStr = "2023-10-25T14:30:45Z"
        val sameDateStr1 = "2023-10-25T14:30:45Z"
        val sameDateStr2 = "25-Oct-2023 14:30:45" // Different format, same time

        val earlierDate = DateConverter.fromTimestampNullable(earlierDateStr)
        val laterDate = DateConverter.fromTimestampNullable(laterDateStr)
        val sameDate1 = DateConverter.fromTimestampNullable(sameDateStr1)
        val sameDate2 = DateConverter.fromTimestampNullable(sameDateStr2)

        assertNotNull(earlierDate)
        assertNotNull(laterDate)
        assertNotNull(sameDate1)
        assertNotNull(sameDate2)

        // Test before/after relationships
        assertTrue("Earlier date should be before later date", earlierDate!!.before(laterDate))
        assertTrue("Later date should be after earlier date", laterDate!!.after(earlierDate))
        assertFalse("Earlier date should not be after later date", earlierDate.after(laterDate))
        assertFalse("Later date should not be before earlier date", laterDate.before(earlierDate))

        // Test equality (different formats, same timestamp)
        assertEquals("Same dates in different formats should be equal", sameDate1, sameDate2)
        assertTrue("Same dates should be equal via equals", sameDate1!!.equals(sameDate2))
        assertFalse("Same date should not be before itself", sameDate1.before(sameDate2))
        assertFalse("Same date should not be after itself", sameDate1.after(sameDate2))
    }

    @Test
    fun testNullAndEmptyHandling() {
        // Test null input
        assertNull("Null input should return null", DateConverter.fromTimestampNullable(null))

        // Test empty string
        assertNull("Empty string should return null", DateConverter.fromTimestampNullable(""))

        // Test blank string
        assertNull("Blank string should return null", DateConverter.fromTimestampNullable("   "))

        // Test null date to string conversion
        assertNull("Null date should return null string", DateConverter.dateToTimestamp(null))
    }

    @Test
    fun testInvalidFormat() {
        // Test invalid date format
        val invalidDateStr = "Invalid Date String"
        assertNull("Invalid date format should return null", DateConverter.fromTimestampNullable(invalidDateStr))
    }

    @Test
    fun testGsonSerialization() {
        // Test Gson serialization/deserialization
        val testDate = Date(1698244245123)

        // Test serialization
        val jsonElement = DateConverter.serialize(testDate, null, null)
        assertNotNull("Serialization should not return null", jsonElement)
        assertTrue("Should return JsonPrimitive", jsonElement!!.isJsonPrimitive)

        val jsonString = jsonElement.asString
        assertNotNull("JSON string should not be null", jsonString)

        // Test deserialization
        val jsonParser = JsonParser.parseString("\"$jsonString\"")
        val deserializedDate = DateConverter.deserialize(jsonParser, null, null)
        assertNotNull("Deserialized date should not be null", deserializedDate)

        // Should be equal (within millisecond precision)
        assertEquals(testDate, deserializedDate)
    }

    @Test
    fun testGsonNullHandling() {
        // Test Gson with null values
        val nullJsonElement = DateConverter.serialize(null, null, null)
        assertNull("Serializing null should return null", nullJsonElement)

        val nullDeserialized = DateConverter.deserialize(null, null, null)
        assertNull("Deserializing null should return null", nullDeserialized)
    }

    @Test
    fun testRoundTripConsistency() {
        // Test that date -> string -> date round trip is consistent
        val originalDate = Date()

        // Convert to string and back
        val dateString = DateConverter.dateToTimestamp(originalDate)
        assertNotNull("Date to string conversion should not return null", dateString)

        val roundTripDate = DateConverter.fromTimestampNullable(dateString)
        assertNotNull("String to date conversion should not return null", roundTripDate)

        // Should be equal (ISO format preserves full precision)
        assertEquals("Round trip should preserve date", originalDate, roundTripDate)
    }

    @Test
    fun testMultipleFormatsSameDate() {
        // Test that different formats representing the same date produce equal Date objects
        val testCases = listOf(
            // Test case 1: Same timestamp with different formats
            listOf(
                "2023-10-25T14:30:45.123Z", // Format 1 with milliseconds
                "2023-10-25T14:30:45Z", // Format 2 without milliseconds
                "25-Oct-2023 14:30:45", // Format 3
                "2023-10-25 14:30:45", // Format 6
            ) to 1698244245123L, // Use the timestamp WITH milliseconds for comparison

            // Test case 2: Midnight with different formats
            listOf(
                "2023-12-31T00:00:00.000Z", // Midnight with milliseconds
                "2023-12-31T00:00:00Z", // Midnight without milliseconds
                "31-Dec-2023 00:00:00", // Midnight format 3
                "31-Dec-2023", // Date only format 4
                "Dec 31, 2023", // Format 5
                "2023-12-31 00:00:00", // Format 6
                "2023-12-31", // Format 7
            ) to 1703980800000L, // Correct UTC timestamp for 2023-12-31 00:00:00
        )

        testCases.forEachIndexed { caseIndex, (formats, expectedTimestamp) ->
            val dates = formats.map { format ->
                DateConverter.fromTimestampNullable(format).also {
                    assertNotNull("Case $caseIndex, Format should parse: $format", it)
                }!!
            }

            // All should represent the same moment in time (within appropriate tolerance)
            dates.forEachIndexed { index, date ->
                val tolerance = if (formats[index].contains(".")) 1L else 1000L
                assertTrue(
                    "Case $caseIndex, Format ${formats[index]} should be close to expected: ${date.time} vs $expectedTimestamp",
                    abs(date.time - expectedTimestamp) <= tolerance
                )
            }

            // Test that all dates are equal to each other (within tolerance)
            val firstDate = dates.first()
            dates.forEach { date ->
                val maxTolerance = formats.maxOf { if (it.contains(".")) 1L else 1000L }
                assertTrue(
                    "Case $caseIndex, All formats should represent similar time: ${date.time} vs ${firstDate.time}",
                    abs(date.time - firstDate.time) <= maxTolerance
                )
            }
        }
    }

    @Test
    fun testEdgeCasesAndBoundaries() {
        // Test edge cases and boundary conditions
        val edgeCases = listOf(
            // Year boundaries
            "2023-12-31T23:59:59.999Z" to 1704067199999L,
            "2024-01-01T00:00:00.000Z" to 1704067200000L,

            // Month boundaries
            "2023-01-31T23:59:59Z" to 1675209599000L,
            "2023-02-01T00:00:00Z" to 1675209600000L,

            // Time boundaries for a specific day (2023-10-25)
            "2023-10-25T00:00:00.000Z" to 1698192000000L,
            "2023-10-25T23:59:59.999Z" to 1698278399999L,
        )

        edgeCases.forEach { (dateString, expectedTimestamp) ->
            val convertedDate = DateConverter.fromTimestampNullable(dateString)
            assertNotNull("Edge case should parse: $dateString", convertedDate)

            val tolerance = if (dateString.contains(".")) 1L else 1000L
            val timeDifference = abs(convertedDate!!.time - expectedTimestamp)
            assertTrue(
                "Edge case $dateString should match expected: ${convertedDate.time} vs $expectedTimestamp (diff: $timeDifference)",
                timeDifference <= tolerance
            )
        }

        // Test that truly invalid formats return null
        val invalidFormats = listOf(
            "Invalid Date String", // Should not parse
            "2023-13-45T99:99:99Z", // Invalid date components
            "2023-02-30T00:00:00Z", // Invalid date (February 30)
        )

        invalidFormats.forEach { dateString ->
            val convertedDate = DateConverter.fromTimestampNullable(dateString)
            assertNull("Invalid format should return null: $dateString", convertedDate)
        }
    }

    @Test
    fun testDateOrderingAcrossFormats() {
        // Test that date ordering is preserved across different formats
        // Use clearly distinct times to avoid timezone confusion
        val dateSequences = listOf(
            // Sequence 1: Same day, clearly different times (ensure at least 1 hour apart)
            listOf(
                "2023-10-25T06:00:00Z" to "25-Oct-2023 06:00:00", // 6:00 AM UTC
                "2023-10-25T12:00:00Z" to "25-Oct-2023 12:00:00", // 12:00 PM UTC
                "2023-10-25T18:00:00Z" to "25-Oct-2023 18:00:00", // 6:00 PM UTC
            ),

            // Sequence 2: Consecutive days with same time
            listOf(
                "2023-10-24T14:30:45Z" to "24-Oct-2023 14:30:45", // Oct 24
                "2023-10-25T14:30:45Z" to "25-Oct-2023 14:30:45", // Oct 25
                "2023-10-26T14:30:45Z" to "26-Oct-2023 14:30:45", // Oct 26
            ),

            // Sequence 3: Month boundaries with clear time difference
            listOf(
                "2023-09-30T22:00:00Z" to "30-Sep-2023 22:00:00", // Sep 30, 10 PM UTC
                "2023-10-01T02:00:00Z" to "01-Oct-2023 02:00:00", // Oct 1, 2 AM UTC
            )
        )

        dateSequences.forEachIndexed { seqIndex, sequence ->
            val allDates = mutableListOf<Pair<Date, String>>()

            // Parse all dates first
            sequence.forEach { (format1, format2) ->
                val date1 = DateConverter.fromTimestampNullable(format1)
                val date2 = DateConverter.fromTimestampNullable(format2)

                assertNotNull("Sequence $seqIndex, Date should parse: $format1", date1)
                assertNotNull("Sequence $seqIndex, Date should parse: $format2", date2)

                allDates.add(date1!! to format1)
                allDates.add(date2!! to format2)
            }

            // Test ordering: each date should be before the next one
            for (i in 0 until allDates.size - 1) {
                val current = allDates[i].first
                val next = allDates[i + 1].first
                val currentOriginal = allDates[i].second
                val nextOriginal = allDates[i + 1].second

                // Allow same time for different formats
                val isBefore = current.before(next)
                val isEqual = current == next

                assertTrue(
                    "Sequence $seqIndex: $currentOriginal (${current.time}) should be before or equal to $nextOriginal (${next.time})",
                    isBefore || isEqual
                )
            }
        }
    }

    @Test
    fun testSameTimeDifferentFormatsAreEqual() {
        // Specifically test that the same time in different formats produces equal Date objects
        val sameTimeFormats = listOf(
            "2023-10-25T08:00:00Z", // UTC time
            "25-Oct-2023 08:00:00", // UTC time
        )

        val dates = sameTimeFormats.map { format ->
            DateConverter.fromTimestampNullable(format).also {
                assertNotNull("Format should parse: $format", it)
            }!!
        }

        // These should be equal since they represent the same UTC time
        val tolerance = 1000L // 1 second tolerance
        assertTrue(
            "Same time in different formats should be equal or very close: ${dates[0].time} vs ${dates[1].time}",
            abs(dates[0].time - dates[1].time) <= tolerance
        )

        // Also verify they are considered equal
        assertEquals("Dates should be equal", dates[0], dates[1])
    }

    @Test
    fun testTimezoneOffsetSupport() {
        // Test various timezone offsets
        val timezoneTestCases = listOf(
            "2023-10-25T14:30:45+00:00" to 1698244245000L, // UTC
            "2023-10-25T14:30:45+08:00" to 1698215445000L, // UTC+8 (8 hours behind UTC)
            "2023-10-25T14:30:45-05:00" to 1698262245000L, // UTC-5 (5 hours ahead of UTC)
            "2023-10-25T14:30:45+05:30" to 1698224445000L, // UTC+5:30 (5.5 hours behind UTC) - CORRECTED
            "2023-10-25T14:30:45-08:00" to 1698273045000L, // UTC-8
        )

        timezoneTestCases.forEach { (dateString, expectedUtcTimestamp) ->
            val convertedDate = DateConverter.fromTimestampNullable(dateString)
            assertNotNull("Timezone offset format should parse: $dateString", convertedDate)

            val tolerance = 1000L
            val timeDifference = abs(convertedDate!!.time - expectedUtcTimestamp)
            assertTrue(
                "Timezone offset $dateString should convert to correct UTC time: ${convertedDate.time} vs $expectedUtcTimestamp (diff: $timeDifference)",
                timeDifference <= tolerance
            )
        }
    }
}

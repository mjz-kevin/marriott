package com.marriott.mrt.v10.core.persistence.models.user

import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import org.junit.Test

class MyProgramPartnersTest : MarriottBaseTest() {

    @Test
    fun `given uber relationship is present when checking if uber is linked then true is returned`() {
        // given
        val relationships = listOf(
                defaultData<Relationship>().copy(
                        relationshipTypeCode = "UBER"
                )
        )

        // when
        val myProgramPartners = MyProgramPartners(
                altCustomerId = "",
                relationships = relationships,
                cobrandPartners = emptyList()
        )

        // then
        myProgramPartners.isUberLinked().isTrue()
        myProgramPartners.isStarbucksLinked().isFalse()
    }

    @Test
    fun `given starbucks relationship is present when checking if starbucks is linked then true is returned`() {
        // given
        val relationships = listOf(
                defaultData<Relationship>().copy(
                        relationshipTypeCode = "USSBUX"
                )
        )

        // when
        val myProgramPartners = MyProgramPartners(
                altCustomerId = "",
                relationships = relationships,
                cobrandPartners = emptyList()
        )

        // then
        myProgramPartners.isUberLinked().isFalse()
        myProgramPartners.isStarbucksLinked().isTrue()
    }

    @Test
    fun `given uber and starbucks relationship are present when checking if user is linked then true is returned`() {
        // given
        val relationships = listOf(
                defaultData<Relationship>().copy(
                        relationshipTypeCode = "UBER"
                ),
                defaultData<Relationship>().copy(
                        relationshipTypeCode = "USSBUX"
                )
        )

        // when
        val myProgramPartners = MyProgramPartners(
                altCustomerId = "",
                relationships = relationships,
                cobrandPartners = emptyList()
        )

        // then
        myProgramPartners.isUberLinked().isTrue()
        myProgramPartners.isStarbucksLinked().isTrue()
    }

    @Test
    fun `given no relationship is present when checking if user is linked then false is returned`() {
        // given
        val relationships = emptyList<Relationship>()

        // when
        val myProgramPartners = MyProgramPartners(
                altCustomerId = "",
                relationships = relationships,
                cobrandPartners = emptyList()
        )

        // then
        myProgramPartners.isUberLinked().isFalse()
        myProgramPartners.isStarbucksLinked().isFalse()
    }
}

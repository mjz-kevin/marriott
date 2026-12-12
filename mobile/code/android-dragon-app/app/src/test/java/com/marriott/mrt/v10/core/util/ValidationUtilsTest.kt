package com.marriott.mrt.v10.core.util

import com.google.gson.GsonBuilder
import com.marriott.mrt.R
import com.marriott.mrt.core.network.services.contents.common.models.Rules
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.util.ValidationUtils.REGEX_NAME_VALIDATION
import com.marriott.mrt.v10.core.util.ValidationUtils.REGEX_WISHLIST_NAME_VALIDATION
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesListWrapper
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view.PasswordRulesTileListItem
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class ValidationUtilsTest : MarriottBaseTest() {

    @Test
    fun `isEmailValidFormat - blank`() {
        val test = ""
        val result = ValidationUtils.isEmailValidFormat(test)
        result.isFalse()
    }

    @Test
    fun `isEmailValidFormat - valid`() {
        val test = "test@gmail.com"
        val result = ValidationUtils.isEmailValidFormat(test)
        result.isTrue()
    }

    @Test
    fun `isEmailValidFormat - invalid`() {
        val test = "test@.com"
        val result = ValidationUtils.isEmailValidFormat(test)
        result.isFalse()
    }

    @Test
    fun `isInputValid - name valid`() {
        val test = "John"
        val result = ValidationUtils.isInputValid(test, REGEX_NAME_VALIDATION)
        result.isTrue()
    }

    @Test
    fun `isInputValid - wishlist name valid`() {
        val test = "New York 2"
        val result = ValidationUtils.isInputValid(test, REGEX_WISHLIST_NAME_VALIDATION)
        result.isTrue()
    }

    @Test
    fun `isInputsLatinScript - isLatin`() {
        val test: List<String> = listOf(
                "firstName",
                "lastName",
                "1028 South Walter Read Drive",
                "Unit 532",
                "Arlington",
                "VA",
                "22003"
        )
        val result = ValidationUtils.isInputsLatinScript(test)
        result.isTrue()
    }

    @Test
    fun `isInputsLatinScript - blank`() {
        val test: List<String> = listOf(
                "",
                ""
        )
        val result = ValidationUtils.isInputsLatinScript(test)
        result.isTrue()
    }

    @Test
    fun `isInputsLatinScript - chinese`() {
        val test: List<String> = listOf(
                "test",
                "请重试"
        )
        val result = ValidationUtils.isInputsLatinScript(test)
        result.isFalse()
    }

    @Test
    fun `isInputsLatinScript - korean`() {
        val test: List<String> = listOf(
                "test",
                "확인"
        )
        val result = ValidationUtils.isInputsLatinScript(test)
        result.isFalse()
    }

    @Test
    fun `isInputsLatinScript - japanese`() {
        val test: List<String> = listOf(
                "test",
                "はい"
        )
        val result = ValidationUtils.isInputsLatinScript(test)
        result.isFalse()
    }

    @Test
    fun `isChineseInput - chinese`() {
        val test = "请重试"
        val result = ValidationUtils.isChineseInput(test)
        result.isTrue()
    }

    @Test
    fun `isChineseInput - not chinese`() {
        val test = "english"
        val result = ValidationUtils.isChineseInput(test)
        result.isFalse()
    }

    @Test
    fun `isJapaneseInput - japanese`() {
        val test = "はい"
        val result = ValidationUtils.isJapaneseInput(test)
        result.isTrue()
    }

    @Test
    fun `isJapaneseInput - not japanese`() {
        val test = "english"
        val result = ValidationUtils.isJapaneseInput(test)
        result.isFalse()
    }

    @Test
    fun `isKoreanInput - korean`() {
        val test = "확인"
        val result = ValidationUtils.isKoreanInput(test)
        result.isTrue()
    }

    @Test
    fun `isKoreanInput - not korean`() {
        val test = "english"
        val result = ValidationUtils.isKoreanInput(test)
        result.isFalse()
    }

    @Test
    fun `extractPasswordRules - 4 rule set`() {
        val json = "{\n" +
                "            \"character.requirement.form.text\" : \"^.{8,20}\$\",\n" +
                "            \"upper.case.required.form.text\": \"^(?=.*[A-Z]).*\$\",\n" +
                "            \"lower.case.required.form.text\": \"^(?=.*[a-z]).*\$\",\n" +
                "            \"number.special.character.required.form.text\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\",\n" +
                "            \"password.matches.number.special.character.required.form.textwith.history\": \"^(?=.*[0-9\$!#&@?%=_-])[A-Za-z0-9\$!#&@?%=_-]*\$\"\n" +
                "        }"
        val gson = GsonBuilder().serializeNulls().create()
        val test = gson.fromJson(json, Rules::class.java)
        val result = ValidationUtils.extractPasswordRules(test)
        result.size isEqualTo 4
    }

    @Test
    fun `extractPasswordRules - empty rule set`() {
        val test = null
        val result = ValidationUtils.extractPasswordRules(test)
        result.size isEqualTo 0
    }

    @Test
    fun `validatePassword - empty rules`() {
        val rules = PasswordRulesListWrapper()
        val test = "Password123"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)

        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), false)
        }
    }

    @Test
    fun `validatePassword - valid`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Password123"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), true)
        }
    }

    @Test
    fun `validatePassword - invalid length`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Pd1!"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), false)
        }
    }

    @Test
    fun `validatePassword - no lower case`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "PASSWORD123"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), false)
        }
    }

    @Test
    fun `given password rules, test password without lower case when validatePassword called then validate Password is invalid`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "PASSWORD123"
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules
        ) {
            list, valid ->
            assert(
                list.passwordRulesList.any { it.passwordCriteriaMatchIcon == R.drawable.ic_password_criteria_match_invalid_10 }
            )
            assert(valid.not())
        }
    }

    @Test
    fun `given password rules, valid test password when validatePassword called then Password is valid`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Password123"
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules
        ) {
            list, valid ->
            assert(
                list.passwordRulesList.any { it.passwordCriteriaMatchIcon == R.drawable.ic_password_criteria_match_valid_10 }
            )
            assert(valid)
        }
    }

    @Test
    fun `Given password rules, with special characters that are not allowed when validatePassword called then Password should be invalid`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Password1."
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules
        ) {
            list, valid ->
            assert(
                    list.passwordRulesList.any { it.passwordCriteriaMatchIcon == R.drawable.ic_password_criteria_match_invalid_10 }
            )
            assert(valid.not())
        }
    }

    @Test
    fun `Given password rules, with special characters that are allowed when validatePassword called then Password should be valid`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Password1#"
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules
        ) {
            list, valid ->
            assert(
                    list.passwordRulesList.any { it.passwordCriteriaMatchIcon == R.drawable.ic_password_criteria_match_valid_10 }
            )
            assert(valid)
        }
    }

    @Test
    fun `validatePassword - no upper case`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "password123"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), false)
        }
    }

    @Test
    fun `validatePassword - no special character or number`() {
        val rules = PasswordRulesListWrapper(passwordRulesList = List(4) { PasswordRulesTileListItem(title = "rule") })
        val test = "Passworddddddd"
        val callback = mockk<(PasswordRulesListWrapper, Boolean) -> Unit>(relaxed = true)
        ValidationUtils.validatePassword(
                password = test,
                passwordRuleListWrapper = rules,
                callback = callback
        )

        verify {
            callback.invoke(any(), false)
        }
    }

    @Test
    fun `allAreNull - some null`() {
        val result = ValidationUtils.allAreNull("tst", "test", null, "some")
        result.isFalse()
    }

    @Test
    fun `allAreNull - all null`() {
        val result = ValidationUtils.allAreNull(null, null, null)
        result.isTrue()
    }
}

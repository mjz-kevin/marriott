package com.marriott.mrt.v10.features.loyalty.account_hub.common

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.marriott.mrt.MainApplication
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.isChineseLocal
import com.marriott.mrt.v10.core.util.DeviceUtils.isJapaneseLocal
import com.marriott.mrt.v10.core.util.DeviceUtils.isKoreanLocal
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.copyToClipboard
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils.userNameFormat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AccountHubUtilsTest : MarriottBaseTest() {

    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val activity: FragmentActivity = mockk(relaxed = true)
    private val clipboardManager: ClipboardManager = mockk(relaxed = true)
    private val clipData: ClipData = mockk(relaxed = true)

    override fun setup() {
        super.setup()
        mockkStatic(MainApplication::class)
        MainApplication.instance = mainApplication
        mockkStatic(FragmentActivity::class)
        mockkObject(DeviceUtils)
        mockkObject(AccountHubUtils)
        mockkStatic(ClipData::class)
    }

    override fun tearDown() {
        unmockkStatic(MainApplication::class)
        unmockkStatic(FragmentActivity::class)
        unmockkObject(DeviceUtils)
        unmockkObject(AccountHubUtils)
        unmockkStatic(ClipData::class)
        super.tearDown()
    }

    @Test
    fun `given content when copy content to clipboard then verify the copy to clipboard function call`() {
        //given
        val copyContent = "John Doe"

        //when
        every { activity.getSystemService(Context.CLIPBOARD_SERVICE) } returns clipboardManager
        every { ClipData.newPlainText("text", copyContent) } returns clipData
        copyToClipboard(activity, copyContent)

        //then
        verify { copyToClipboard(activity, copyContent) }
    }

    @Test
    fun `given first & last name (case1 - JOHN DOE) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case2 - John DOE) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case3 - JOHN doe) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case4 - john doe) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case5 - jOHN dOE) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "jOHN", lastName = "dOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first name (case6 - John) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "")
                ) isEqualTo "John"
            }

    @Test
    fun `given last name (case7 - Doe) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "", lastName = "Doe")
                ) isEqualTo "Doe"
            }

    @Test
    fun `given first & last name (case8 - AMIT ROY) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case9 - john DOE) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case10 - JOHN doe) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case11 - john doe) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case12 - jOHN dOE) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "jOHN", lastName = "dOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first name (case13 - John) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "")
                ) isEqualTo "John"
            }

    @Test
    fun `given last name (case14 - Doe) when locale is KR then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "", lastName = "Doe")
                ) isEqualTo "Doe"
            }

    @Test
    fun `given first & last name (case15 - JOHN DOE) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case16 - john DOE) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case17 - JOHN doe) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case18 - john doe) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case19 - jOHN dOE) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "jOHN", lastName = "dOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first name (case20 - John) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "")
                ) isEqualTo "John"
            }

    @Test
    fun `given last name (case21 - Doe) when locale is CN KR JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "", lastName = "Doe")
                ) isEqualTo "Doe"
            }

    @Test
    fun `given first & last name (case22 - JOHN DOE) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "DOE")
                ) isEqualTo "John Doe"
            }

    @Test
    fun `given first & last name (case23 - john DOE) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "DOE")
                ) isEqualTo "John Doe"
            }

    @Test
    fun `given first & last name (case24 - JOHN doe) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "doe")
                ) isEqualTo "John Doe"
            }

    @Test
    fun `given first & last name (case25 - john doe) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "doe")
                ) isEqualTo "John Doe"
            }

    @Test
    fun `given first & last name (case26 - jOHN dOE) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "jOHN", lastName = "dOE")
                ) isEqualTo "John Doe"
            }

    @Test
    fun `given first name (case27 - John) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "")
                ) isEqualTo "John"
            }

    @Test
    fun `given last name (case28 - Doe) when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "", lastName = "Doe")
                ) isEqualTo "Doe"
            }

    @Test
    fun `given CN first & last name (case29 - Ming Li) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "明", lastName = "李")
                ) isEqualTo "李 明"
            }

    @Test
    fun `given CN localized first & last name (case30 - Ming Li) when locale is CN then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(
                                givenName = "MING", lastName = "LI", localizedGivenName = "明",
                                localizedLastName = "李"
                        )
                ) isEqualTo "李 明"
            }

    @Test
    fun `given first & last name (case31 - JOHN DOE) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case32 - John DOE) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "DOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case33 - JOHN doe) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "JOHN", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case34 - john doe) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "john", lastName = "doe")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first & last name (case35 - jOHN dOE) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "jOHN", lastName = "dOE")
                ) isEqualTo "Doe John"
            }

    @Test
    fun `given first name (case36 - John) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "")
                ) isEqualTo "John"
            }

    @Test
    fun `given last name (case37 - Doe) when locale is JP then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "", lastName = "Doe")
                ) isEqualTo "Doe"
            }

    @Test
    fun `given multiple first names & last name when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John Jane", lastName = "Doe")
                ) isEqualTo "John Jane Doe"
            }

    @Test
    fun `given multiple first names & multiple last names when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John Jane", lastName = "Doe Dee")
                ) isEqualTo "John Jane Doe Dee"
            }

    @Test
    fun `given multiple first names & last name when is CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John Jane", lastName = "Doe")
                ) isEqualTo "Doe John Jane"
            }

    @Test
    fun `given multiple first names & multiple last names when is CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John Jane", lastName = "Doe Dee")
                ) isEqualTo "Doe Dee John Jane"
            }

    @Test
    fun `given first name & multiple last names when not CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "Doe Dee")
                ) isEqualTo "John Doe Dee"
            }

    @Test
    fun `given first name & multiple last names when is CN KR JP locale then check user name correctly formatted`() =
            runTest {
                every { isChineseLocal() } returns true
                every { isKoreanLocal() } returns true
                every { isJapaneseLocal() } returns true

                userNameFormat(
                        buildUserInfoModel(givenName = "John", lastName = "Doe Dee")
                ) isEqualTo "Doe Dee John"
            }

    @Test
    fun `given no names when not CN KR JP locale then expect empty`() = runTest {
        every { isChineseLocal() } returns false
        every { isKoreanLocal() } returns false
        every { isJapaneseLocal() } returns false

        userNameFormat(
                buildUserInfoModel(givenName = "", lastName = "")
        ) isEqualTo ""
    }

    @Test
    fun `given 1 char first and last name when not CN KR JP locale then expect first and last name`() =
            runTest {
                every { isChineseLocal() } returns false
                every { isKoreanLocal() } returns false
                every { isJapaneseLocal() } returns false

                userNameFormat(
                        buildUserInfoModel(givenName = "A", lastName = "B")
                ) isEqualTo "A B"
            }

    private fun buildUserInfoModel(
            givenName: String,
            lastName: String,
            localizedGivenName: String? = null,
            localizedLastName: String? = null
    ) = defaultData<UserInfoModel>().copy(
            givenName = givenName,
            lastName = lastName,
            localizedGivenName = localizedGivenName,
            localizedLastName = localizedLastName
    )

}

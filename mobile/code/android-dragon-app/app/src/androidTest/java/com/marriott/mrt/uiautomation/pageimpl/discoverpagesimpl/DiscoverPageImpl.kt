package com.marriott.mrt.uiautomation.pageimpl.discoverpagesimpl

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiScrollable
import com.marriott.mrt.uiautomation.helper.findElementByRId
import com.marriott.mrt.uiautomation.helper.findElementByRIdAndInstance
import com.marriott.mrt.uiautomation.helper.findElementByResourceId
import com.marriott.mrt.uiautomation.helper.findElementByText
import com.marriott.mrt.uiautomation.helper.findScrollableElementByRId
import com.marriott.mrt.uiautomation.pages.discoverpages.DiscoverPage

class DiscoverPageImpl : DiscoverPage {
    override fun pageTitle(): UiObject {
        return findElementByText("探索")
    }

    override fun inspirationTab(): UiObject {
        return findElementByText("旅途灵感")
    }

    override fun brandsTab(): UiObject {
        return findElementByText("品牌之家")
    }

    override fun todayInspirationButton(): UiObject {
        return findElementByText("下拉获取今日灵感")
    }

    override fun inspirationCardTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("merchCardTitle", instance)
    }

    override fun inspirationCardSubTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("merchCardSubtitle", instance)
    }

    override fun destinationSectionTitle(): UiObject {
        return findElementByText("值得探索的目的地")
    }

    override fun destinationSectionViewSwitch(): UiObject {
        return findElementByText("换一换")
    }

    override fun destinationCardTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("destinationCardTitle", instance)
    }

    override fun destinationCardSubTitle(instance: Int): UiObject {
        return findElementByRIdAndInstance("destinationCardSubTitle", instance)
    }

    override fun pageScroll(): UiScrollable {
        return findScrollableElementByRId("pagerScroll")
    }

    override fun learnAboutBrandsLabel(): UiObject {
        return findElementByText("了解我们的品牌")
    }

    override fun brandsPageDescription(): UiObject {
        return findElementByText(
                "我们拥有非凡卓越的品牌组合，超30个品牌旗下9,000多家酒店覆盖141个国家和地区，为宾客呈现更加丰富的选择，去感受、体验并探索世界。"
        )
    }

    override fun brandSectionTypeLabel(text: String): UiObject {
        return findElementByText(text)
    }

    override fun findBrandNearByButton(): UiObject {
        return findElementByRId("findNearbyHotelButton")
    }

    override fun brandCarouselLogo(): UiObject {
        return findElementByRId("brandCarouselLogoImage")
    }

    override fun brandCardHotelName(): UiObject {
        return findElementByRId("brandCardHotelName")
    }

    override fun brandCardKnowTheBrandButton(): UiObject {
        return findElementByRId("brandCardTextButton")
    }

    override fun brandCardDescription(): UiObject {
        return findElementByRId("brandCardDescription")
    }

    override fun brandCardExploreBrandButton(): UiObject {
        return findElementByRId("exploreBrandButton")
    }


    override fun bottomSheetCloseButton(): UiObject {
        return findElementByResourceId("action_dialog_close_textview")
    }

    override fun bottomSheetCtaButton(): UiObject {
        return findElementByResourceId("confirm_action_dialog_button")
    }

    override fun bottomSheetImage(): UiObject {
        return findElementByResourceId("action_dialog_header_image_view")
    }

    override fun bottomSheetTitle(): UiObject {
        return findElementByResourceId("action_dialog_title_textview")
    }

    override fun bottomSheetDescription(): UiObject {
        return findElementByResourceId("action_dialog_subtitle_textview")
    }

    override fun systemDialog(text: String): UiObject {
        return findElementByText(text)
    }
}
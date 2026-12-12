package com.marriott.mrt.uiautomation.helper

import androidx.test.uiautomator.UiObject
import androidx.test.uiautomator.UiObjectNotFoundException
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector

open class BasePage {

}

@Throws(UiObjectNotFoundException::class)
fun findElementByText(text: String): UiObject {
    return device.findObject(UiSelector().text(text))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByTextAndInstance(text: String, instance: Int): UiObject {
    return device.findObject(UiSelector().text(text).instance(instance))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByClassNameAndInstance(className: String, instance: Int): UiObject {
    return device.findObject(UiSelector().className(className).instance(instance))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByContentDescription(contentDescription: String): UiObject {
    return device.findObject(UiSelector().descriptionContains(contentDescription))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByContentDescriptionAndInstance(
        contentDescription: String, instance: Int
): UiObject {
    return device.findObject(
            UiSelector().descriptionContains(contentDescription).instance(instance)
    )
}

@Throws(UiObjectNotFoundException::class)
fun findScrollableElementByResourceId(resourceId: String): UiScrollable {
    return UiScrollable(UiSelector().resourceId("$PACKAGE_TST:id/$resourceId").scrollable(true))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByResourceId(resourceId: String): UiObject {
    return device.findObject(UiSelector().resourceId("$PACKAGE_TST:id/$resourceId"))
}

fun findElementByResourceIdAndText(resourceId: String, text: String): UiObject {
    return device.findObject(UiSelector().resourceId("$PACKAGE_TST:id/$resourceId").text(text))
}


fun findElementByParentAndChildResourceId(parentID: String, childId: String): UiObject {
    return device.findObject(
            UiSelector().resourceId("$PACKAGE_TST:id/$parentID")
                    .childSelector(UiSelector().resourceId("$PACKAGE_TST:id/$childId"))
    )
}

fun findElementByParentIdAndInstanceAndChildText(parentID: String, instance: Int, childText: String): UiObject {
    return device.findObject(
            UiSelector().resourceId("$PACKAGE_TST:id/$parentID").instance(instance)
                    .childSelector(UiSelector().text(childText))
    )
}


fun findElementByParentIdAndInstanceAndChildIdAndInstance(parentID: String, instance: Int, childId: String,childInstance: Int): UiObject {
    return device.findObject(
            UiSelector().resourceId("$PACKAGE_TST:id/$parentID").instance(instance)
                    .childSelector(UiSelector().resourceId("$PACKAGE_TST:id/$childId").instance(childInstance))
    )
}

@Throws(UiObjectNotFoundException::class)
fun findElementByResourceIdAndInstance(resourceId: String, instance: Int): UiObject {
    return device.findObject(
            UiSelector().resourceId("$PACKAGE_TST:id/$resourceId").instance(instance)
    )
}

@Throws(UiObjectNotFoundException::class)
fun findScrollableElementByResourceIdAndInstance(resourceId: String, instance: Int): UiScrollable {
    return UiScrollable(UiSelector().resourceId("$PACKAGE_TST:id/$resourceId").scrollable(true).instance(instance))
}

// Helper function to find a UI element by resource ID for Jetpack compose elements
@Throws(UiObjectNotFoundException::class)
fun findElementByRId(resourceId: String): UiObject {
    return device.findObject(UiSelector().resourceId(resourceId))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByRIdAndText(resourceId: String, text: String): UiObject {
    return device.findObject(UiSelector().resourceId(resourceId).text(text))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByRIdAndInstance(resourceId: String, instance: Int): UiObject {
    return device.findObject(UiSelector().resourceId(resourceId).instance(instance))
}

@Throws(UiObjectNotFoundException::class)
fun findElementByRIdAndChildText(resourceId: String, text: String): UiObject {
    return device.findObject(
            UiSelector().resourceId(resourceId).childSelector(UiSelector().text(text))
    )
}

@Throws(UiObjectNotFoundException::class)
fun findElementByRIdAndChildId(resourceId: String, childRId: String): UiObject {
    return device.findObject(
            UiSelector().resourceId(resourceId).childSelector(UiSelector().resourceId(childRId))
    )
}

@Throws(UiObjectNotFoundException::class)
fun findScrollableElementByRId(resourceId: String): UiScrollable {
    return UiScrollable(UiSelector().resourceId(resourceId).scrollable(true))
}
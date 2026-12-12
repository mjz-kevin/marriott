package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.URLSpan
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.logging.TLogger.e
import com.marriott.mrt.core.network.cache.DiskIOUtils
import com.marriott.mrt.core.network.services.common.models.Amount
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Convert
import com.marriott.mrt.core.util.IntegerConstants
import com.marriott.mrt.v10.core.persistence.models.folio.Items
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFBaseItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFChargesAndCreditsTableContentItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFChargesAndCreditsTableHeaderItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFItemType
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFMainItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.adapter_model.PDFSummaryTitleItem
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.text.ParseException
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * This class handles the PDF generation for Folio
 */
@Singleton
class HotelBillPDFGenerator @Inject constructor(
        @ApplicationContext private val context: Context,
        private val mrtContentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver
) {

    companion object {
        private val TAG = HotelBillPDFGenerator::class.java.simpleName
        private const val FOLIO_ITEM_TYPE_CHARGE = "CHARGE"
        private const val FOLIO_ITEM_TYPE_CREDIT = "CREDIT"

        //The directory name should be same as the name mentioned in res/xml/provider_paths.xml
        const val HOTEL_BILLS_CACHED_DIRECTORY = "hotel_bills_cached"
        private const val PDF_FILE_EXTENSION = ".pdf"

        // Folio page width and height
        private const val STAY_FOLIO_PDF_PAGE_WIDTH = 612
        private const val STAY_FOLIO_PDF_PAGE_HEIGHT = 792

        // 0.05 is equivalent to 5%
        private const val STAY_FOLIO_PDF_VIEW_MARGIN_PERCENT = 0.05f
        private const val STAY_FOLIO_PDF_START_X1_OFFSET_PERCENT = 0.07f
        private const val STAY_FOLIO_PDF_START_X2_OFFSET_PERCENT = 0.28f
        private const val STAY_FOLIO_PDF_START_X3_OFFSET_PERCENT = 0.57f
        private const val STAY_FOLIO_PDF_START_X4_OFFSET_PERCENT = 0.75f
        private const val STAY_FOLIO_PDF_START_X5_OFFSET_PERCENT = 0.89f

        // Header View
        private const val STAY_FOLIO_PDF_PROPERTY_NAME_TOP_PADDING_PERCENT = 0.018f
        private const val STAY_FOLIO_PDF_PROPERTY_LOGO_BOTTOM_PADDING_PERCENT = 0.030f
        private const val STAY_FOLIO_PDF_PROPERTY_LOGO_RIGHT_PADDING_PERCENT = 0.030f
        private const val STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE1_TOP_PADDING_PERCENT = 0.020f
        private const val STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE2_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_PROPERTY_NUMBER_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_PROPERTY_NAME_RIGHT_PADDING_PERCENT = 0.020f

        // Summary Title
        private const val STAY_FOLIO_PDF_SUMMARY_TOP_LINE_TOP_PADDING_PERCENT = 0.030f
        private const val STAY_FOLIO_PDF_SUMMARY_TITLE_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_SUMMARY_BOTTOM_LINE_TOP_PADDING_PERCENT = 0.013f

        // Guest Info
        private const val STAY_FOLIO_PDF_GUEST_INFO_ROW1_TOP_PADDING_PERCENT = 0.030f
        private const val STAY_FOLIO_PDF_GUEST_INFO_ROW2_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_GUEST_INFO_ROW3_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_GUEST_INFO_ROW4_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_GUEST_INFO_ROW5_TOP_PADDING_PERCENT = 0.015f
        private const val STAY_FOLIO_PDF_GUEST_INFO_COLUMN1_RIGHT_PADDING_PERCENT = 0.020f

        // Table Header
        private const val STAY_FOLIO_PDF_TABLE_TOP_LINE_TOP_PADDING_PERCENT = 0.030f
        private const val STAY_FOLIO_PDF_TABLE_HEADER_TOP_PADDING_PERCENT = 0.025f

        // Table Content
        private const val STAY_FOLIO_PDF_TABLE_HEIGHT_PER_CONTENT_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_TABLE_BOTTOM_LINE_TOP_PADDING_PERCENT = 0.0127f
        private const val STAY_FOLIO_PDF_TABLE_DESCRIPTION_RIGHT_PADDING_PERCENT = 0.020f

        // Table Total Content
        private const val STAY_FOLIO_PDF_TOTAL_CHARGE_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_TOTAL_BALANCE_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_TOTAL_CONTENT_BOTTOM_LINE_TOP_PADDING_PERCENT = 0.0127f
        private const val STAY_FOLIO_PDF_TOTAL_CONTENT_CURRENCY_LEFT_PADDING_PERCENT = 0.010f

        // Important Information
        private const val STAY_FOLIO_PDF_IMPORTANT_INFO_TITLE_TOP_PADDING_PERCENT = 0.063f
        private const val STAY_FOLIO_PDF_AUTHENTICITY_TITLE_TOP_PADDING_PERCENT = 0.038f
        private const val STAY_FOLIO_PDF_AUTHENTICITY_BODY_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_PRIVACY_TITLE_TOP_PADDING_PERCENT = 0.038f
        private const val STAY_FOLIO_PDF_PRIVACY_BODY_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_CREDIT_TITLE_TOP_PADDING_PERCENT = 0.038f
        private const val STAY_FOLIO_PDF_CREDIT_BODY_TOP_PADDING_PERCENT = 0.025f

        // Footer
        private const val STAY_FOLIO_PDF_FOOTER_LINE_Y_OFFSET_PERCENT = 0.95f
        private const val STAY_FOLIO_PDF_FOOTER_BODY_TOP_PADDING_PERCENT = 0.025f
        private const val STAY_FOLIO_PDF_FOOTER_TOP_PADDING_PERCENT = 0.050f
        private const val STAY_FOLIO_PDF_FOOTER_QUESTION_RIGHT_PADDING_PERCENT = 0.005f
        private const val STAY_FOLIO_MULTILINE_TOP_PADDING_PERCENT = 0.015f

    }

    private var leftMargin = 0f
    private var rightMargin = 0f
    private var topMargin = 0f
    private var startX1Offset = 0f
    private var startX2Offset = 0f
    private var startX3Offset = 0f
    private var startX4Offset = 0f
    private var startX5Offset = 0f
    private var pageHeight = 0
    private var pageWidth = 0
    private var pdfItemList: MutableList<List<PDFBaseItem>> = mutableListOf()
    private var titlePaint: Paint = Paint()
    private var subTitlePaint: Paint = Paint()
    private var rowTitlePaint: Paint = Paint()
    private var descriptionPaint: Paint = Paint()
    private var footerTextBoldPaint: Paint = Paint()
    private var footerTextPaint: Paint = Paint()
    private var dividerPaint: Paint = Paint()
    private var startYOffsetForBox = 0f
    private var stopYOffsetForBox = 0f
    private var hotelBillDataItem: HotelBillDataItem? = null
    private var privacyUrl: String = ""

    private val parseDate: (String?) -> Date? = { string ->
        string?.let {
            try {
                dateResolver.genericDateParse(it)
            } catch (e: Exception) {
                TLogger.d(TAG, e.message)
                null
            }
        }
    }

    /**
     * This will check whether the file with the given name exists in the path,
     * if not, create new pdf file.
     */
    fun generatePDF(hotelBillData: HotelBillDataItem, url: String): File {
        hotelBillDataItem = hotelBillData
        privacyUrl = url
        pdfItemList.clear()

        val filename: String = hotelBillDataItem?.jobName.plus(PDF_FILE_EXTENSION)
        val dir = File(context.filesDir.toString().plus("/").plus(HOTEL_BILLS_CACHED_DIRECTORY))
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val pdfFile = File(dir, filename)
        var pdfFileOutputStream: FileOutputStream? = null
        try {
            if (!pdfFile.exists()) {
                pdfFile.createNewFile()
                if (pdfFile.exists()) {
                    pdfFileOutputStream = FileOutputStream(pdfFile)

                    //Initializing Pdf styles
                    populatePDFStyle()
                    //Initializing the size required for pdf
                    pageHeight = STAY_FOLIO_PDF_PAGE_HEIGHT
                    pageWidth = STAY_FOLIO_PDF_PAGE_WIDTH
                    populatePDFPagesArrayList()

                    //Generating PDF
                    val document = PdfDocument()
                    for (i in pdfItemList.indices) {
                        val newPage = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, i).create()
                        val page = document.startPage(newPage)
                        drawPage(page, i)
                        document.finishPage(page)
                    }
                    //Writing the pdf to file
                    document.writeTo(pdfFileOutputStream)
                }
            }
        } catch (e: FileNotFoundException) {
            e(TAG, "File not found")
        } catch (e: IOException) {
            e(TAG, "IO operation failed")
        } finally {
            DiskIOUtils.close(pdfFileOutputStream, TAG)
        }
        return pdfFile
    }

    /**
     * We will populate and arraylist which will have information of what should be there in each
     * page. This will help us to enable Page Range feature in the print page.
     */
    private fun populatePDFPagesArrayList() {
        topMargin = pageHeight * STAY_FOLIO_PDF_VIEW_MARGIN_PERCENT
        leftMargin = pageWidth * STAY_FOLIO_PDF_VIEW_MARGIN_PERCENT
        rightMargin = pageWidth - leftMargin
        startX1Offset = rightMargin * STAY_FOLIO_PDF_START_X1_OFFSET_PERCENT
        startX2Offset = rightMargin * STAY_FOLIO_PDF_START_X2_OFFSET_PERCENT
        startX3Offset = rightMargin * STAY_FOLIO_PDF_START_X3_OFFSET_PERCENT
        startX4Offset = rightMargin * STAY_FOLIO_PDF_START_X4_OFFSET_PERCENT
        startX5Offset = rightMargin * STAY_FOLIO_PDF_START_X5_OFFSET_PERCENT
        //Calculating the heights of each view
        val requiredHeightForPDFHeader = topMargin + pageHeight * (
                STAY_FOLIO_PDF_PROPERTY_NAME_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE1_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE2_TOP_PADDING_PERCENT
                )

        val requiredHeightForSummaryTitle = pageHeight * (
                STAY_FOLIO_PDF_SUMMARY_TOP_LINE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_SUMMARY_TITLE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_SUMMARY_BOTTOM_LINE_TOP_PADDING_PERCENT
                )

        val requiredHeightForGuestInfo = pageHeight * (
                STAY_FOLIO_PDF_GUEST_INFO_ROW1_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_GUEST_INFO_ROW2_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_GUEST_INFO_ROW3_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_GUEST_INFO_ROW4_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_GUEST_INFO_ROW5_TOP_PADDING_PERCENT
                )

        val requiredHeightForTableHeader = pageHeight * (
                STAY_FOLIO_PDF_TABLE_TOP_LINE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_TABLE_HEADER_TOP_PADDING_PERCENT
                )

        val requiredHeightPerContent = pageHeight * STAY_FOLIO_PDF_TABLE_HEIGHT_PER_CONTENT_PERCENT

        val requiredHeightForTableTotalInfo = pageHeight * (
                STAY_FOLIO_PDF_TOTAL_CHARGE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_TOTAL_BALANCE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_TOTAL_CONTENT_BOTTOM_LINE_TOP_PADDING_PERCENT
                )

        val requiredHeightForImportantInfo = pageHeight * (
                STAY_FOLIO_PDF_IMPORTANT_INFO_TITLE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_AUTHENTICITY_TITLE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_AUTHENTICITY_BODY_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_PRIVACY_TITLE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_PRIVACY_BODY_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_CREDIT_TITLE_TOP_PADDING_PERCENT +
                        STAY_FOLIO_PDF_CREDIT_BODY_TOP_PADDING_PERCENT
                )

        val requiredHeightForPDFFooter = pageHeight - pageHeight * (
                STAY_FOLIO_PDF_FOOTER_LINE_Y_OFFSET_PERCENT -
                        STAY_FOLIO_PDF_FOOTER_TOP_PADDING_PERCENT
                )

        val totalNumberOfBillItems: Int = hotelBillDataItem?.splitItemsList?.firstOrNull()?.items?.size.getOrDefault()
        var numRemainingBillItems = totalNumberOfBillItems

        val pixelsAvailableInFirstPage = (
                pageHeight - requiredHeightForPDFHeader -
                        requiredHeightForPDFFooter -
                        requiredHeightForSummaryTitle -
                        requiredHeightForGuestInfo -
                        requiredHeightForTableHeader
                )

        //excludes guest info height
        val pixelsAvailableInOtherPages = (
                pageHeight - requiredHeightForPDFHeader -
                        requiredHeightForPDFFooter -
                        requiredHeightForSummaryTitle -
                        requiredHeightForTableHeader
                )
        var isPDFLayoutComplete = false
        var startItemIndex = 0
        while (!isPDFLayoutComplete) {
            val pdfItems: MutableList<PDFBaseItem> = ArrayList()
            var pagePixelsAvailable: Float
            //To check if its first page
            val isFirstPage = pdfItemList.isEmpty().getOrDefault()

            //Adding the header and summary title which are common in all pages
            pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_HEADER))
            pdfItems.add(
                    PDFSummaryTitleItem(
                            if (isFirstPage) {
                                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_SUMMARY_OF_CHARGES)
                            } else {
                                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_SUMMARY_OF_CHARGES_CONTINUED)
                            }
                    )
            )

            //GuestInfo is only required if its first page
            pagePixelsAvailable = if (isFirstPage) {
                pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_GUEST_INFO))
                pixelsAvailableInFirstPage
            } else {
                pixelsAvailableInOtherPages
            }
            val maxNumItems = (pagePixelsAvailable / requiredHeightPerContent).toInt()

            val maxNumItemsWithTotalFooter = (
                    (
                            pagePixelsAvailable -
                                    requiredHeightForTableTotalInfo
                            ) /
                            requiredHeightPerContent
                    ).toInt()

            val maxNumItemsWithImpFooter = (
                    (
                            pagePixelsAvailable -
                                    requiredHeightForTableTotalInfo -
                                    requiredHeightForImportantInfo
                            ) /
                            requiredHeightPerContent
                    ).toInt()

            //If all the bill items are already drawn in the previous pages and we have to draw only
            // the important info
            if (numRemainingBillItems == 0) {
                pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_IMPORTANT_INFO))
                isPDFLayoutComplete = true
            } else if (numRemainingBillItems > maxNumItems) {
                val endItemIndex = startItemIndex + maxNumItems
                if (endItemIndex in (startItemIndex + 1)..totalNumberOfBillItems) {
                    pdfItems.add(PDFChargesAndCreditsTableHeaderItem(isFirstPage))
                    pdfItems.add(
                            PDFChargesAndCreditsTableContentItem(
                                    hotelBillDataItem?.splitItemsList?.get(
                                            0
                                    )?.items?.subList(startItemIndex, endItemIndex) as MutableList<Items>,
                                    false
                            )
                    )
                }
                numRemainingBillItems -= maxNumItems
                startItemIndex += maxNumItems
            } //Since it reached almost last we may have some space to draw total content and Important Info
            else {
                pdfItems.add(PDFChargesAndCreditsTableHeaderItem(isFirstPage))
                //We can draw Total content along with bill items
                if (numRemainingBillItems <= maxNumItemsWithTotalFooter) {
                    //We can draw Total content and Important Info along with bill items
                    if (numRemainingBillItems <= maxNumItemsWithImpFooter) {
                        val endItemIndex = startItemIndex + numRemainingBillItems
                        if (endItemIndex in (startItemIndex + 1)..totalNumberOfBillItems) {
                            pdfItems.add(
                                    PDFChargesAndCreditsTableContentItem(
                                            hotelBillDataItem?.splitItemsList?.get(
                                                    0
                                            )?.items?.subList(startItemIndex, endItemIndex) as MutableList<Items>,
                                            true
                                    )
                            )
                            pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_TOTAL_CONTENT))
                            pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_IMPORTANT_INFO))
                        }
                        numRemainingBillItems = 0
                        isPDFLayoutComplete = true
                    } else {
                        val endItemIndex = startItemIndex + numRemainingBillItems
                        if (endItemIndex in (startItemIndex + 1)..totalNumberOfBillItems) {
                            pdfItems.add(
                                    PDFChargesAndCreditsTableContentItem(
                                            hotelBillDataItem?.splitItemsList?.get(
                                                    0
                                            )?.items?.subList(startItemIndex, endItemIndex) as MutableList<Items>,
                                            true
                                    )
                            )
                            pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_TOTAL_CONTENT))
                        }
                        numRemainingBillItems = 0
                    }
                } //We cannot draw Total content here. So shifting the last bill item, Total content
                else {
                    val endItemIndex = startItemIndex + (numRemainingBillItems - 1)
                    if (endItemIndex in (startItemIndex + 1)..totalNumberOfBillItems) {
                        pdfItems.add(
                                PDFChargesAndCreditsTableContentItem(
                                        hotelBillDataItem?.splitItemsList?.get(
                                                0
                                        )?.items?.subList(startItemIndex, endItemIndex) as MutableList<Items>,
                                        false
                                )
                        )
                    }
                    startItemIndex += numRemainingBillItems - 1
                    numRemainingBillItems -= numRemainingBillItems - 1
                }
            }
            //Footer
            pdfItems.add(PDFMainItem(PDFItemType.PDF_ITEM_TYPE_FOOTER))
            //Adding the current pageDetails to the main pages list
            (pdfItemList).add(pdfItems)
        }
    }

    private fun drawPage(page: PdfDocument.Page, pageNumber: Int) {
        var pageNo = pageNumber
        pageNo++ // Make sure page numbers start at 1
        val canvas = page.canvas
        val pdfItems: List<PDFBaseItem> = pdfItemList[pageNo - 1]
        var currentYOffset = 0f
        for (pdfItem in pdfItems) {
            currentYOffset = when (pdfItem.itemType) {
                PDFItemType.PDF_ITEM_TYPE_HEADER -> addHeaderView(canvas, currentYOffset, pageNo)
                PDFItemType.PDF_ITEM_TYPE_SUMMARY_TITLE -> addSummaryTitleView(canvas, currentYOffset, pdfItem)
                PDFItemType.PDF_ITEM_TYPE_GUEST_INFO -> addGuestInfoView(canvas, currentYOffset)
                PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_HEADER -> addChargesAndCreditsTableHeaderView(canvas, currentYOffset, pdfItem)
                PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_CONTENT -> addChargesAndCreditsTableView(canvas, currentYOffset, pdfItem)
                PDFItemType.PDF_ITEM_TYPE_TABLE_CHARGES_AND_CREDITS_TOTAL_CONTENT -> addChargesAndCreditsTableTotalInfoView(canvas, currentYOffset)
                PDFItemType.PDF_ITEM_TYPE_IMPORTANT_INFO -> addImportantInfoView(canvas, currentYOffset)
                PDFItemType.PDF_ITEM_TYPE_FOOTER -> addFooterView(canvas)
            }
        }
    }

    /**
     * This function draws header in the pdf.
     * Header includes property name, logo and address
     */
    private fun addHeaderView(canvas: Canvas, currentYOffset: Float, pageNumber: Int): Float {
        var offset = currentYOffset
        offset += topMargin + pageHeight * STAY_FOLIO_PDF_PROPERTY_NAME_TOP_PADDING_PERCENT
        val pageNumberString = String.format(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_PAGE_OF_FORMAT),
                pageNumber.toString(),
                pdfItemList.size.toString()
        )
        val pixelsUsedForPageNumberString = descriptionPaint.measureText(pageNumberString)
        val pageNumberStringStartXOffset = rightMargin - pixelsUsedForPageNumberString
        canvas.drawText(pageNumberString, pageNumberStringStartXOffset, offset, descriptionPaint)
        //starting point of the Property name
        val propertyInfoStartXOffset = startX2Offset

        //property name
        val propertyName = getTrimmedString(
                hotelBillDataItem?.propertyName.getOrDefault(),
                titlePaint,
                pageNumberStringStartXOffset - STAY_FOLIO_PDF_PROPERTY_NAME_RIGHT_PADDING_PERCENT,
                false
        )
        if (propertyName.isNotEmpty()) {
            canvas.drawText(propertyName, propertyInfoStartXOffset, offset, titlePaint)
        }

        //address
        offset += pageHeight * STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE1_TOP_PADDING_PERCENT
        if (hotelBillDataItem?.propertyAddressLine1?.isNotEmpty() == true) {
            canvas.drawText(
                    hotelBillDataItem?.propertyAddressLine1.getOrDefault(),
                    propertyInfoStartXOffset,
                    offset,
                    descriptionPaint
            )
        }

        offset += pageHeight * STAY_FOLIO_PDF_PROPERTY_ADDRESS_LINE2_TOP_PADDING_PERCENT
        if (hotelBillDataItem?.propertyAddressLine2?.isNotEmpty() == true) {
            canvas.drawText(
                    hotelBillDataItem?.propertyAddressLine2.getOrDefault(),
                    propertyInfoStartXOffset,
                    offset,
                    descriptionPaint
            )
        }

        offset += pageHeight * STAY_FOLIO_PDF_PROPERTY_NUMBER_TOP_PADDING_PERCENT
        if (hotelBillDataItem?.propertyContactNumber?.isNotEmpty() == true) {
            canvas.drawText(
                    hotelBillDataItem?.propertyContactNumber.getOrDefault(),
                    propertyInfoStartXOffset,
                    offset,
                    descriptionPaint
            )
        }

        //logo
        if (hotelBillDataItem?.brandDrawableId != 0) {
            val logoStartingXOffset = startX1Offset

            //Considering right padding of logo
            val widthAvailable = propertyInfoStartXOffset - pageWidth * STAY_FOLIO_PDF_PROPERTY_LOGO_RIGHT_PADDING_PERCENT - logoStartingXOffset

            //Considering the top padding of summary view and bottom padding of Logo
            val heightAvailable = offset + pageHeight * STAY_FOLIO_PDF_SUMMARY_TOP_LINE_TOP_PADDING_PERCENT - pageHeight * STAY_FOLIO_PDF_PROPERTY_LOGO_BOTTOM_PADDING_PERCENT - topMargin

            val drawable = hotelBillDataItem?.brandDrawableId?.let { AppCompatResources.getDrawable(context, it) }
            drawable?.setTint(Color.BLACK)
            val brandBitmap = drawable?.toBitmap()
            if (brandBitmap != null && brandBitmap.width > 0 && brandBitmap.height > 0) {
                var targetWidth = brandBitmap.width.toFloat()
                var targetHeight = brandBitmap.height.toFloat()
                var startXOffsetForLogo = startX1Offset
                var startYOffsetForLogo = topMargin

                // Check if the current width is larger than the available width
                if (targetWidth > widthAvailable) {
                    targetWidth = widthAvailable
                    targetHeight = targetWidth * brandBitmap.height / brandBitmap.width
                }
                // Check if the current height is larger than the available height
                if (targetHeight > heightAvailable) {
                    targetHeight = heightAvailable
                    targetWidth = targetHeight * brandBitmap.width / brandBitmap.height
                }

                //To position the image on the center of the available space
                startXOffsetForLogo += (widthAvailable - targetWidth) / 2
                startYOffsetForLogo += (heightAvailable - targetHeight) / 2
                val destinationRect = Rect(
                        startXOffsetForLogo.toInt(),
                        startYOffsetForLogo.toInt(),
                        (startXOffsetForLogo + targetWidth).toInt(),
                        (startYOffsetForLogo + targetHeight).toInt()
                )
                canvas.drawBitmap(brandBitmap, null, destinationRect, null)
            }
        }
        return offset
    }

    /**
     * This function adds summary of charges title section in pdf
     */
    private fun addSummaryTitleView(canvas: Canvas, currentOffset: Float, pdfItem: PDFBaseItem): Float {
        //summary of charges title
        var offset = currentOffset
        offset += pageHeight * STAY_FOLIO_PDF_SUMMARY_TOP_LINE_TOP_PADDING_PERCENT
        canvas.drawLine(leftMargin, offset, rightMargin, offset, dividerPaint)

        if (pdfItem is PDFSummaryTitleItem) {
            if (((pdfItem).summaryTitle).isNotEmpty()) {
                offset += pageHeight * STAY_FOLIO_PDF_SUMMARY_TITLE_TOP_PADDING_PERCENT
                canvas.drawText((pdfItem).summaryTitle, leftMargin, offset, titlePaint)
            }
        }

        offset += pageHeight * STAY_FOLIO_PDF_SUMMARY_BOTTOM_LINE_TOP_PADDING_PERCENT
        canvas.drawLine(leftMargin, offset, rightMargin, offset, dividerPaint)
        return offset
    }

    /**
     * This function draw guest information section in pdf
     * Guest information includes name, address, date of stay, room number,
     * guest number, member number and group number
     */
    private fun addGuestInfoView(canvas: Canvas, currentYOffset: Float): Float {
        //Guest Information
        var offset = currentYOffset
        var startCurrentYOffsetGuestInfo = offset + pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW1_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_GUEST_INFORMATION),
                startX1Offset,
                startCurrentYOffsetGuestInfo,
                subTitlePaint
        )

        //Handling the string if it goes more than the available pixels
        val maxWidthForColumn2 = startX2Offset - STAY_FOLIO_PDF_GUEST_INFO_COLUMN1_RIGHT_PADDING_PERCENT
        val guestName =
                getTrimmedString(hotelBillDataItem?.guestName.getOrDefault(), subTitlePaint, maxWidthForColumn2, true)
        if (guestName.isNotEmpty()) {
            canvas.drawText(guestName, startX2Offset, startCurrentYOffsetGuestInfo, descriptionPaint)
        }

        //Handling the string if it goes more than the available pixels
        val guestAddressLine1 =
                getTrimmedString(
                        hotelBillDataItem?.guestAddressLine1.getOrDefault(),
                        descriptionPaint,
                        maxWidthForColumn2,
                        true
                )
        if (guestAddressLine1.isNotEmpty()) {
            startCurrentYOffsetGuestInfo += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW2_TOP_PADDING_PERCENT
            canvas.drawText(guestAddressLine1, startX2Offset, startCurrentYOffsetGuestInfo, descriptionPaint)
        }

        //Handling the string if it goes more than the available pixels
        val guestAddressLine2 =
                getTrimmedString(
                        hotelBillDataItem?.guestAddressLine2.getOrDefault(),
                        descriptionPaint,
                        maxWidthForColumn2,
                        true
                )
        if (guestAddressLine2.isNotEmpty()) {
            startCurrentYOffsetGuestInfo += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW3_TOP_PADDING_PERCENT
            canvas.drawText(guestAddressLine2, startX2Offset, startCurrentYOffsetGuestInfo, descriptionPaint)
        }

        //Handling the string if it goes more than the available pixels
        val guestAddressLine3 =
                getTrimmedString(
                        hotelBillDataItem?.guestAddressLine3.getOrDefault(),
                        descriptionPaint,
                        maxWidthForColumn2,
                        true
                )
        if (guestAddressLine3.isNotEmpty()) {
            startCurrentYOffsetGuestInfo += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW4_TOP_PADDING_PERCENT
            canvas.drawText(guestAddressLine3, startX2Offset, startCurrentYOffsetGuestInfo, descriptionPaint)
        }

        //Handling the string if it goes more than the available pixels
        val guestAddressLine4 =
                getTrimmedString(
                        hotelBillDataItem?.guestAddressLine4.getOrDefault(),
                        descriptionPaint,
                        maxWidthForColumn2,
                        true
                )
        if (guestAddressLine4.isNotEmpty()) {
            startCurrentYOffsetGuestInfo += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW5_TOP_PADDING_PERCENT
            canvas.drawText(guestAddressLine4, startX2Offset, startCurrentYOffsetGuestInfo, descriptionPaint)
        }

        //Other Information
        offset += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW1_TOP_PADDING_PERCENT
        //Dates of stay
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_DATES_OF_STAY),
                startX3Offset,
                offset,
                subTitlePaint
        )

        if (hotelBillDataItem?.datesOfStay?.isNotEmpty() == true) {
            canvas.drawText(hotelBillDataItem?.datesOfStay.getOrDefault(), startX4Offset, offset, descriptionPaint)
        }

        offset += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW2_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_ROOM_NUMBER),
                startX3Offset,
                offset,
                subTitlePaint
        )

        if (hotelBillDataItem?.roomNumber?.isNotEmpty() == true) {
            canvas.drawText(hotelBillDataItem?.roomNumber.getOrDefault(), startX4Offset, offset, descriptionPaint)
        }

        offset += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW3_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_GUEST_NUMBER),
                startX3Offset,
                offset,
                subTitlePaint
        )

        if (hotelBillDataItem?.guestNumber?.isNotEmpty() == true) {
            canvas.drawText(hotelBillDataItem?.guestNumber.getOrDefault(), startX4Offset, offset, descriptionPaint)
        }

        offset += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW4_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER),
                startX3Offset,
                offset,
                subTitlePaint
        )

        if (hotelBillDataItem?.maskedMemberNumber?.isNotEmpty() == true) {
            canvas.drawText(
                    hotelBillDataItem?.maskedMemberNumber.getOrDefault(),
                    startX4Offset,
                    offset,
                    descriptionPaint
            )
        }

        offset += pageHeight * STAY_FOLIO_PDF_GUEST_INFO_ROW5_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_GROUP_NUMBER),
                startX3Offset,
                offset,
                subTitlePaint
        )

        if (hotelBillDataItem?.groupNumber?.isNotEmpty() == true) {
            canvas.drawText(hotelBillDataItem?.groupNumber.getOrDefault(), startX4Offset, offset, descriptionPaint)
        }
        return offset
    }

    /**
     * This function draw charges and credits table header in pdf
     */
    private fun addChargesAndCreditsTableHeaderView(
            canvas: Canvas,
            currentYOffset: Float,
            pdfItem: PDFBaseItem
    ): Float {
        var offset = currentYOffset
        offset += pageHeight * STAY_FOLIO_PDF_TABLE_TOP_LINE_TOP_PADDING_PERCENT
        //This is used for drawing the vertical line from the table left top corner
        startYOffsetForBox = offset
        if (pdfItem is PDFChargesAndCreditsTableHeaderItem &&
                (pdfItem).dividerRequired
        ) {
            canvas.drawLine(leftMargin, offset, rightMargin, offset, dividerPaint)
        }
        offset += pageHeight * STAY_FOLIO_PDF_TABLE_HEADER_TOP_PADDING_PERCENT
        //Date
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_DATE),
                startX1Offset,
                offset,
                rowTitlePaint
        )
        //Description
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_DESCRIPTION),
                startX2Offset,
                offset,
                rowTitlePaint
        )
        //Reference
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_REFERENCE_NUMBER),
                startX3Offset,
                offset,
                rowTitlePaint
        )
        //Charges
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_CHARGES),
                startX4Offset,
                offset,
                rowTitlePaint
        )
        //Credits
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_CREDITS),
                startX5Offset,
                offset,
                rowTitlePaint
        )
        return offset
    }

    /**
     * This function draw table with all the charges in pdf
     */
    private fun addChargesAndCreditsTableView(canvas: Canvas, currentYOffset: Float, pdfItem: PDFBaseItem): Float {
        var offset = currentYOffset
        if (pdfItem is PDFChargesAndCreditsTableContentItem) {
            val pdfChargesAndCreditsTableContentItem: PDFChargesAndCreditsTableContentItem = pdfItem
            val pixelsAvailableForDescription = startX3Offset - startX2Offset - pageWidth * STAY_FOLIO_PDF_TABLE_DESCRIPTION_RIGHT_PADDING_PERCENT
            val rowHeightPercentPerContent = STAY_FOLIO_PDF_TABLE_HEIGHT_PER_CONTENT_PERCENT
            for (hotelBillItem in pdfChargesAndCreditsTableContentItem.hotelBillItems) {
                offset += pageHeight * rowHeightPercentPerContent
                if (hotelBillItem.transactionDate.isNotEmpty()) {
                    try {
                        val transactionDateString = parseDate(hotelBillItem.transactionDate)?.let { date ->
                            dateResolver.dateToString(
                                    date,
                                    R.string.MONTH_DATE_YEAR
                            )
                        }.orEmpty()
                        canvas.drawText(transactionDateString, startX1Offset, offset, descriptionPaint)
                    } catch (e: ParseException) {
                        e(TAG, "Unable to parse the date formats")
                    }
                }
                val description =
                        getTrimmedString(
                            hotelBillItem.description,
                            descriptionPaint,
                            pixelsAvailableForDescription,
                            true
                        )
                if (description.isNotEmpty()) {
                    canvas.drawText(description, startX2Offset, offset, descriptionPaint)
                }
                if (hotelBillItem.reference.isNotEmpty()) {
                    canvas.drawText(hotelBillItem.reference, startX3Offset, offset, descriptionPaint)
                }
                val amount: String =
                        scaleValueByDecimalPlaces(
                                hotelBillItem.amount.originValue,
                                hotelBillItem.amount.originValueDecimalPoint
                        )
                //Checking if its Charge/Credit type
                if (amount.isNotEmpty()) {
                    if (hotelBillItem.type.equals(FOLIO_ITEM_TYPE_CHARGE, false)) {
                        canvas.drawText(amount, startX4Offset, offset, descriptionPaint)
                    } else if (hotelBillItem.type.equals(FOLIO_ITEM_TYPE_CREDIT, false)) {
                        canvas.drawText(amount, startX5Offset, offset, descriptionPaint)
                    }
                }
            }
            offset += pageHeight * STAY_FOLIO_PDF_TABLE_BOTTOM_LINE_TOP_PADDING_PERCENT
            stopYOffsetForBox = offset
            //left vertical line
            canvas.drawLine(leftMargin, startYOffsetForBox, leftMargin, stopYOffsetForBox, dividerPaint)

            //right vertical line
            canvas.drawLine(rightMargin, startYOffsetForBox, rightMargin, stopYOffsetForBox, dividerPaint)

            if (pdfChargesAndCreditsTableContentItem.dividerRequired) {
                //bottom line
                canvas.drawLine(leftMargin, stopYOffsetForBox, rightMargin, stopYOffsetForBox, dividerPaint)
            }
        }
        return offset
    }

    /**
     * This function draw total charges and total balance section in pdf
     */
    private fun addChargesAndCreditsTableTotalInfoView(canvas: Canvas, currentYOffset: Float): Float {
        var offset = currentYOffset
        if (hotelBillDataItem?.splitItemsList?.isNotEmpty() == true) {
            val totalBalance: Double = hotelBillDataItem?.splitItemsList?.get(0)?.totalCharges?.originValue.getOrDefault() - hotelBillDataItem?.splitItemsList?.get(0)?.totalCredits?.originValue.getOrDefault()
            val totalBalanceAmount = Amount()
            totalBalanceAmount.originValue = totalBalance
            totalBalanceAmount.originCurrency = hotelBillDataItem?.splitItemsList?.get(0)?.totalCharges?.originCurrency
            totalBalanceAmount.originValue = totalBalance
            totalBalanceAmount.originValueDecimalPoint = hotelBillDataItem?.splitItemsList?.get(0)?.totalCharges?.originValueDecimalPoint

            val totalBalanceString: String =
                    scaleValueByDecimalPlaces(
                        totalBalanceAmount.originValue,
                        totalBalanceAmount.originValueDecimalPoint
                    )
            offset += pageHeight * STAY_FOLIO_PDF_TOTAL_CHARGE_TOP_PADDING_PERCENT
            canvas.drawText(
                    mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_TOTAL_CHARGES),
                    startX1Offset,
                    offset,
                    rowTitlePaint
            )

            val totalChargesString: String =
                    scaleValueByDecimalPlaces(
                            hotelBillDataItem?.splitItemsList?.get(0)?.totalCharges?.originValue.getOrDefault(),
                            hotelBillDataItem?.splitItemsList?.get(
                                0
                            )?.totalCharges?.originValueDecimalPoint.getOrDefault()
                    )
            if (totalChargesString.isNotEmpty()) {
                canvas.drawText(totalChargesString, startX4Offset, offset, rowTitlePaint)
            }

            offset += pageHeight * STAY_FOLIO_PDF_TOTAL_BALANCE_TOP_PADDING_PERCENT
            canvas.drawText(
                    mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_TOTAL_BALANCE),
                    startX1Offset,
                    offset,
                    rowTitlePaint
            )
            if (totalBalanceString.isNotEmpty() &&
                    totalBalanceAmount.originCurrency?.isNotEmpty() == true
            ) {
                canvas.drawText(totalBalanceString, startX5Offset, offset, rowTitlePaint)
                val pixelsUsedForTotalBalanceString = rowTitlePaint.measureText(totalBalanceString)
                canvas.drawText(
                        totalBalanceAmount.originCurrency.orEmpty(),
                        startX5Offset + pixelsUsedForTotalBalanceString + pageHeight * STAY_FOLIO_PDF_TOTAL_CONTENT_CURRENCY_LEFT_PADDING_PERCENT,
                        offset,
                        descriptionPaint
                )
            }

            offset += pageHeight * STAY_FOLIO_PDF_TOTAL_CONTENT_BOTTOM_LINE_TOP_PADDING_PERCENT
            //left vertical line
            canvas.drawLine(leftMargin, stopYOffsetForBox, leftMargin, offset, dividerPaint)
            //right vertical line
            canvas.drawLine(rightMargin, stopYOffsetForBox, rightMargin, offset, dividerPaint)
            //bottom line
            canvas.drawLine(leftMargin, offset, rightMargin, offset, dividerPaint)
        }
        return offset
    }

    /**
     * This function adds Important Information section in pdf
     */
    private fun addImportantInfoView(canvas: Canvas, currentYOffset: Float): Float {
        var offset = currentYOffset
        offset += pageHeight * STAY_FOLIO_PDF_IMPORTANT_INFO_TITLE_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_IMPORTANT_INFORMATION),
                leftMargin,
                offset,
                titlePaint
        )

        offset += pageHeight * STAY_FOLIO_PDF_AUTHENTICITY_TITLE_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_AUTHENTICITY_TITLE),
                leftMargin,
                offset,
                subTitlePaint
        )

        offset += pageHeight * STAY_FOLIO_PDF_AUTHENTICITY_BODY_TOP_PADDING_PERCENT
        val maxWidthAvailable = rightMargin - leftMargin
        val authenticBodyString = mrtContentResolver.getString(R.string.STAY_FOLIO_AUTHENTICITY_BODY)
        drawMultiLineText(canvas, authenticBodyString, leftMargin, offset, maxWidthAvailable, descriptionPaint)

        offset += pageHeight * STAY_FOLIO_PDF_PRIVACY_TITLE_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_PRIVACY_TITLE),
                leftMargin,
                offset,
                subTitlePaint
        )

        val spannablePrivacyUrlString = SpannableString(privacyUrl)
        spannablePrivacyUrlString.setSpan(
                URLSpan(privacyUrl),
                0,
                spannablePrivacyUrlString.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        offset += pageHeight * STAY_FOLIO_PDF_PRIVACY_BODY_TOP_PADDING_PERCENT
        val privacyStatementWithUrl = mrtContentResolver.getString(R.string.STAY_FOLIO_TEXT_PRIVACY_STATEMENT)
                .plus("(").plus(spannablePrivacyUrlString).plus(")")

        val privacyBodyString = String.format(
                mrtContentResolver.getString(R.string.STAY_FOLIO_PRIVACY_BODY),
                privacyStatementWithUrl
        )
        drawMultiLineText(canvas, privacyBodyString, leftMargin, offset, maxWidthAvailable, descriptionPaint)

        offset += pageHeight * STAY_FOLIO_PDF_CREDIT_TITLE_TOP_PADDING_PERCENT
        canvas.drawText(
                mrtContentResolver.getString(R.string.STAY_FOLIO_CREDIT_OF_REWARDS_POINTS_TITLE),
                leftMargin,
                offset,
                subTitlePaint
        )

        offset += pageHeight * STAY_FOLIO_PDF_CREDIT_BODY_TOP_PADDING_PERCENT
        val rewardsBodyString = mrtContentResolver.getString(R.string.STAY_FOLIO_CREDIT_OF_REWARDS_POINTS_BODY)
        drawMultiLineText(canvas, rewardsBodyString, leftMargin, offset, maxWidthAvailable, descriptionPaint)
        return offset
    }

    /**
     * This function adds footer section in pdf
     */
    private fun addFooterView(canvas: Canvas): Float {
        //Footer part
        var currentYOffset = pageHeight * STAY_FOLIO_PDF_FOOTER_LINE_Y_OFFSET_PERCENT
        canvas.drawLine(leftMargin, currentYOffset, rightMargin, currentYOffset, dividerPaint)

        currentYOffset += pageHeight * STAY_FOLIO_PDF_FOOTER_BODY_TOP_PADDING_PERCENT
        val questionsStatement = mrtContentResolver.getString(R.string.STAY_FOLIO_CONTACT_TITLE)
        val propertyContactNumber = hotelBillDataItem?.propertyContactNumber.getOrDefault()
        val contactStatement = String.format(
                mrtContentResolver.getString(R.string.STAY_FOLIO_CONTACT_BODY),
                propertyContactNumber
        )
        val pixelsForFooterBody = footerTextBoldPaint.measureText(questionsStatement) + footerTextPaint.measureText(contactStatement)
        //For keeping the footer body on center_horizontal
        val startXOffsetForQuestionStatement = (pageWidth - pixelsForFooterBody) / 2
        canvas.drawText(questionsStatement, startXOffsetForQuestionStatement, currentYOffset, footerTextBoldPaint)

        val pixelsForQuestionStatement = footerTextBoldPaint.measureText(questionsStatement)
        canvas.drawText(
                contactStatement,
                startXOffsetForQuestionStatement + pixelsForQuestionStatement + pageWidth * STAY_FOLIO_PDF_FOOTER_QUESTION_RIGHT_PADDING_PERCENT,
                currentYOffset,
                footerTextPaint
        )
        return currentYOffset
    }

    /**
     * For initializing the paint styles which we use inside the pdf
     */
    private fun populatePDFStyle() {
        val titleTextSize = 13f

        //Styles
        titlePaint.color = Color.BLACK
        titlePaint.textSize = titleTextSize
        titlePaint.typeface = Typeface.DEFAULT_BOLD

        val subTitleTextSize = 10f
        subTitlePaint.color = Color.BLACK
        subTitlePaint.textSize = subTitleTextSize
        subTitlePaint.typeface = Typeface.DEFAULT_BOLD

        rowTitlePaint.color = Color.BLACK
        rowTitlePaint.textSize = subTitleTextSize
        rowTitlePaint.typeface = Typeface.DEFAULT_BOLD

        descriptionPaint.color = Color.BLACK
        descriptionPaint.textSize = subTitleTextSize
        descriptionPaint.typeface = Typeface.SANS_SERIF

        val footerTextSize = 8f
        footerTextBoldPaint.color = Color.BLACK
        footerTextBoldPaint.textSize = footerTextSize
        footerTextBoldPaint.typeface = Typeface.DEFAULT_BOLD
        footerTextPaint.color = Color.BLACK
        footerTextPaint.textSize = footerTextSize
        footerTextPaint.typeface = Typeface.SANS_SERIF

        dividerPaint.color = Color.LTGRAY
        dividerPaint.strokeWidth = 1f
    }

    /**
     * Getting the trimmed string considering the maxWidth that can be drawn on canvas
     *
     * @param contentString - string has to be trimmed
     * @param paint - paint which we will be using to draw
     * @param maxWidth - max width that will be available for drawing
     *
     * @return trimmed content which can be drawn according to the maxWidth
     */
    private fun getTrimmedString(contentString: String, paint: Paint?, maxWidth: Float, isUpperCase: Boolean): String {
        var content = contentString
        if (content.isNotEmpty() && paint != null) {
            if (isUpperCase) {
                content = content.uppercase()
            }
            val pixelsRequiredForDescription = paint.measureText(content)
            if (pixelsRequiredForDescription >= maxWidth) {
                val noOfChars = paint.breakText(
                        content,
                        IntegerConstants.INDEX_ZERO,
                        content.length,
                        true,
                        maxWidth,
                        null
                )
                return content.substring(IntegerConstants.INDEX_ZERO, noOfChars)
            }
        }
        return content
    }

    /**
     * For drawing the text in multiline if its required
     *
     * @param canvas
     * @param content
     * @param xOffset
     * @param yOffset
     * @param maxWidth
     * @param paint
     */
    private fun drawMultiLineText(
            canvas: Canvas,
            content: String,
            xOffset: Float,
            yOffset: Float,
            maxWidth: Float,
            paint: Paint?
    ) {
        var offset = yOffset
        if (content.isNotEmpty()) {
            val alignment = Layout.Alignment.ALIGN_NORMAL
            val spacingMultiplier = 1f
            val spacingAddition = 0f

            //top padding is deducted
            offset -= pageHeight * STAY_FOLIO_MULTILINE_TOP_PADDING_PERCENT
            val staticLayout = StaticLayout.Builder
                    .obtain(content, 0, content.length, TextPaint(paint), maxWidth.toInt())
                    .setAlignment(alignment)
                    .setLineSpacing(spacingAddition, spacingMultiplier)
                    .build()
            canvas.save()
            canvas.translate(xOffset, offset)
            staticLayout.draw(canvas)
            //After that to reset the canvas back for everything else
            canvas.restore()
        }
    }

    private fun scaleValueByDecimalPlaces(originalValue: Double, places: Int): String {
        return Convert.scaleValueByDecimalPlacesWithoutZeroStripping(
                originalValue,
                places
        )
    }
}

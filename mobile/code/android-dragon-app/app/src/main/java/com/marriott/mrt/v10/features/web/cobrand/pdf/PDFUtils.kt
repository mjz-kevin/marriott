package com.marriott.mrt.v10.features.web.cobrand.pdf

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.marriott.mrt.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Functions and Utils provided by CHASE so that we can take care of some PDF work that
 * is needed for opening the PDFs from the web browser
 */
object PDFUtils {

    private const val DIR_NAME = "pdf_agreements"
    private const val pdfFileName = "agreement.pdf"
    private const val APPLICATION_CONTENT_TYPE_PDF = "application/pdf"
    private const val APP_PDF_PROVIDER = ".provider"

    const val SCRIPT_CALL_SHOULD_NATIVE_HANDLE_BUTTON_PRESSED = "require('appkit-utilities/jsBridge/handlers').jsHandlers.shouldNativeHandleButtonPressed(\"%s\")"
    const val PDF_DISPLAY_ERROR_JS_BRIDGE_STATUS = "CANCEL"

    /**
     * Converts params from the chase DAO webview into usable PDF items.
     */
    fun convertJavaScriptParamsToMap(params: String?): Map<String, String>? {
        var paramsMap: MutableMap<String, String>? = null
        if (params != null && !params.isEmpty()) {
            paramsMap = HashMap()
            val pairs = params.split("&".toRegex())
            for (pair in pairs) {
                val keyAndValue = pair.split("=".toRegex())
                paramsMap[keyAndValue[0]] = keyAndValue[1]
            }
        }
        return paramsMap
    }

    /**
     * Returns the PDF authority
     */
    private fun getPdfAuthority(): String {
        return BuildConfig.APPLICATION_ID + APP_PDF_PROVIDER
    }

    @Throws(Exception::class)
    fun writeBytesAsFile(context: Context, bytes: ByteArray?): File {
        if (bytes == null) {
            throw Exception("No pdf data is available")
        }

        val statementPath = File(context.cacheDir, DIR_NAME)
        try {
            statementPath.mkdirs()
        } catch (e: SecurityException) {
            throw Exception("Permissions issue")
        }
        val file: File
        try {
            file = File(statementPath, pdfFileName)
            val outputStream = FileOutputStream(file)
            outputStream.write(bytes)
            outputStream.close()
        } catch (e: IOException) {
            throw Exception("Error writing pdf data bytes to cache")
        }
        return file
    }

    @Throws(Exception::class)
    fun viewPdfFile(file: File, activity: Activity) {
        try {
            val contentUri: Uri = FileProvider.getUriForFile(activity, getPdfAuthority(), file)
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(contentUri, APPLICATION_CONTENT_TYPE_PDF)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            activity.startActivity(intent)
        } catch (e: Exception) {
            throw Exception(e.message)
        }
    }

}

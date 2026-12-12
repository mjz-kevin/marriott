package com.marriott.mrt.v10.features.loyalty.sign_in.view_model

import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.result.ActivityResultLauncher
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderValues

object QuickLoginUtils {

    fun openSpecificFolder(
            requestReadFileLauncher: ActivityResultLauncher<Intent>,
            folderName: String
    ) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = HeaderValues.ACCEPT_APPLICATION_JSON
            val uri = Uri.parse(
                    "content://com.android.externalstorage.documents/document/primary:$folderName"
            )
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri)
        }

        requestReadFileLauncher.launch(intent)
    }

    fun writeToSpecificFolder(
            requestWriteFileLauncher: ActivityResultLauncher<Intent>
    ) {
        val fileName = "quick_login_credentials.json"

        val sendIntent = Intent().apply {
            action = Intent.ACTION_CREATE_DOCUMENT
            addCategory(Intent.CATEGORY_OPENABLE)
            type = HeaderValues.ACCEPT_APPLICATION_JSON
            putExtra(Intent.EXTRA_TITLE, fileName)
        }
        requestWriteFileLauncher.launch(sendIntent)
    }
}

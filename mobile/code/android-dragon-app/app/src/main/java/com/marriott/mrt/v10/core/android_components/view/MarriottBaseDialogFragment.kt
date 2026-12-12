package com.marriott.mrt.v10.core.android_components.view

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.annotation.CallSuper
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R

/**
 * Base class for all new [androidx.fragment.app.DialogFragment]s.
 */
abstract class MarriottBaseDialogFragment : AppCompatDialogFragment() {

    @CallSuper
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_TITLE, 0)
    }

    override fun onCreateDialog(bundle: Bundle?): Dialog {
        val dialog = super.onCreateDialog(bundle)
        val window = dialog.window
        window?.requestFeature(Window.FEATURE_NO_TITLE)
        if (isRoundedDialog()) {
            context?.let { context ->
                window?.setBackgroundDrawable(
                        ContextCompat.getDrawable(context, R.drawable.bg_dialog_rounded)
                )
            }
        }
        return dialog
    }

    override fun onStart() {
        if (dialog != null && dialog?.window != null) {
            val params: ViewGroup.LayoutParams? = dialog?.window?.attributes
            if (params != null) {
                params.width = ViewGroup.LayoutParams.MATCH_PARENT
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT
                dialog?.window?.attributes = params as WindowManager.LayoutParams?
            }
        }
        super.onStart()
    }

    /**
     * Controls if this dialog should use rounded corners. Defaults to false and can be overridden
     * to return true if a DialogFragment implementation should use the rounded corners UI.
     */
    protected open fun isRoundedDialog(): Boolean = false

    /**
     * This method should be called whenever we need to navigate directly upwards.
     *
     * This should be used for DialogFragments instead of dismiss() - since dismiss() is
     * an asynchronous operation the NavController.getCurrentDestination() may still show the
     * dialog, despite its dismissal, which leads to navigation issues.
     */
    protected fun navigateUp() {
        findNavController().navigateUp()
    }
}

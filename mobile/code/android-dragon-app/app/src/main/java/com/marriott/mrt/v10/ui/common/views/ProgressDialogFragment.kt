package com.marriott.mrt.v10.ui.common.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.marriott.mrt.R

/**
 * This is a full screen dialog that displays an indefinite circular progress indicator and an
 * optional message. This must be dismissed when the task is complete.
 *
 *     ProgressDialogFragment.show("Loading message", childFragmentManager)
 *     ProgressDialogFragment.dismiss(childFragmentManager)
 *
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/ckta9ym0406hx012yd0zvc33s/play
 */
class ProgressDialogFragment : DialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NO_FRAME, R.style.ProgressIndicator_ProgressDialog)
        isCancelable = false
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.fragment_progress_dialog_10, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.dialog_progress_text_view)?.let { progressTextView ->
            val progressTextRes = arguments?.getInt(KEY_PROGRESS_TEXT_RES, 0) ?: 0
            if (progressTextRes != 0) {
                progressTextView.setText(progressTextRes)
            } else {
                progressTextView.text = arguments?.getString(KEY_PROGRESS_TEXT)
            }
        }
    }

    companion object {
        private const val KEY_PROGRESS_TEXT = "key_progress_text"
        private const val KEY_PROGRESS_TEXT_RES = "key_progress_text_res"
        private val TAG by lazy { ProgressDialogFragment::class.simpleName }

        /**
         * Show a progress dialog with the specified loading text resource.
         */
        fun show(@StringRes progressTextRes: Int = R.string.GENERAL_LOADING_BUTTON, fragmentManager: FragmentManager) {
            fragmentManager.findFragmentByTag(TAG) ?: let {
                val progressDialogFragment = ProgressDialogFragment()
                progressDialogFragment.arguments = Bundle().apply {
                    putInt(KEY_PROGRESS_TEXT_RES, progressTextRes)
                }
                progressDialogFragment.showNow(fragmentManager, TAG)
            }
        }

        /**
         * Show the progress dialog with the specified loading text.
         */
        fun show(progressText: String, fragmentManager: FragmentManager) {
            fragmentManager.findFragmentByTag(TAG) ?: let {
                val progressDialogFragment = ProgressDialogFragment()
                progressDialogFragment.arguments = Bundle().apply {
                    putString(KEY_PROGRESS_TEXT, progressText)
                }
                progressDialogFragment.showNow(fragmentManager, TAG)
            }
        }

        /**
         * Dismiss the progress dialog if one is shown.
         */
        fun dismiss(fragmentManager: FragmentManager) {
            (fragmentManager.findFragmentByTag(TAG) as? DialogFragment)?.apply {
                dismissAllowingStateLoss()
            }
        }
    }
}

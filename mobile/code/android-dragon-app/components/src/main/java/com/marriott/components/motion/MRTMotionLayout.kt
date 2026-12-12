package com.marriott.components.motion

import android.content.Context
import android.os.Parcelable
import android.util.AttributeSet
import androidx.constraintlayout.motion.widget.MotionLayout
import kotlinx.parcelize.Parcelize

/**
 * A MotionLayout that simply adds the ability for the animation to be restored. If you
 * wish to turn this off, add `android:saveEnabled="false"` to your xml. By default, the
 * animation state for the MotionLayout will be saved and restored.
 */
class MRTMotionLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : MotionLayout(context, attrs, defStyleAttr) {

    override fun onSaveInstanceState(): Parcelable {
        return MotionState(super.onSaveInstanceState(), startState, endState, targetPosition)
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is MotionState) {
            super.onRestoreInstanceState(state.superParcel)
            setTransition(state.startState, state.endState)
            progress = state.progress
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    @Parcelize
    private class MotionState(
        val superParcel: Parcelable?,
        val startState: Int,
        val endState: Int,
        val progress: Float
    ) : Parcelable
}

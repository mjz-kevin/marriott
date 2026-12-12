package com.marriott.mrt.v10.features.trips.common

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.TimeInterpolator
import androidx.interpolator.view.animation.FastOutSlowInInterpolator
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator

/**
 * A view animator for a RecyclerView's ViewHolder. This allows
 * for smoother transitions when adding, removing, changing, and moving
 * these items in the RV. This animator focuses on fading in/out the
 * item depending on the actions.
 */
class FadeItemAnimator : SimpleItemAnimator() {

    companion object {
        private val defaultInterpolator: TimeInterpolator by lazy {
            FastOutSlowInInterpolator()
        }
        private const val ADD_DURATION = 150L
        private const val REMOVE_DURATION = 150L
        private const val CHANGE_DURATION = 175L
        private const val MOVE_DURATION = 150L
    }

    private val pendingRemovals = mutableListOf<RecyclerView.ViewHolder>()
    private val pendingAdditions = mutableListOf<RecyclerView.ViewHolder>()
    private val pendingMoves = mutableListOf<MoveInfo>()
    private val pendingChanges = mutableListOf<ChangeInfo>()

    private val additionsList = mutableListOf<MutableList<RecyclerView.ViewHolder>>()
    private val movesList = mutableListOf<MutableList<MoveInfo>>()
    private val changesList = mutableListOf<MutableList<ChangeInfo>>()

    private val addAnimations = mutableListOf<RecyclerView.ViewHolder>()
    private val moveAnimations = mutableListOf<RecyclerView.ViewHolder>()
    private val removeAnimations = mutableListOf<RecyclerView.ViewHolder>()
    private val changeAnimations = mutableListOf<RecyclerView.ViewHolder>()

    private data class MoveInfo(
            val holder: RecyclerView.ViewHolder,
            val fromX: Int,
            val fromY: Int,
            val toX: Int,
            val toY: Int
    )

    private data class ChangeInfo(
            var oldHolder: RecyclerView.ViewHolder?,
            var newHolder: RecyclerView.ViewHolder?,
            val fromX: Int = 0,
            val fromY: Int = 0,
            val toX: Int = 0,
            val toY: Int = 0
    )

    init {
        removeDuration = REMOVE_DURATION
        moveDuration = MOVE_DURATION
        changeDuration = CHANGE_DURATION
        addDuration = ADD_DURATION
    }

    override fun canReuseUpdatedViewHolder(
            viewHolder: RecyclerView.ViewHolder,
            payloads: MutableList<Any>
    ) = payloads.isNotEmpty() || super.canReuseUpdatedViewHolder(viewHolder, payloads)

    override fun runPendingAnimations() {
        val removalsPending = pendingRemovals.isNotEmpty()
        val movesPending = pendingMoves.isNotEmpty()
        val changesPending = pendingChanges.isNotEmpty()
        val additionsPending = pendingAdditions.isNotEmpty()

        if (!removalsPending && !movesPending && !additionsPending && !changesPending) {
            return
        }

        for (holder in pendingRemovals) {
            animateRemoveImpl(holder)
        }
        pendingRemovals.clear()

        if (movesPending) {
            processPendingMoves(removalsPending)
        }

        if (changesPending) {
            processPendingChanges(removalsPending)
        }

        if (additionsPending) {
            processPendingAdds(removalsPending, movesPending, changesPending)
        }
    }

    override fun animateRemove(holder: RecyclerView.ViewHolder): Boolean {
        resetAnimation(holder)
        pendingRemovals.add(holder)
        return true
    }

    override fun animateAdd(holder: RecyclerView.ViewHolder): Boolean {
        resetAnimation(holder)
        holder.itemView.alpha = 0f
        pendingAdditions.add(holder)
        return true
    }

    override fun animateMove(
            holder: RecyclerView.ViewHolder,
            fromX: Int,
            fromY: Int,
            toX: Int,
            toY: Int
    ): Boolean {
        resetAnimation(holder)
        pendingMoves.add(MoveInfo(holder, fromX, fromY, toX, toY))
        return true
    }

    override fun animateChange(
            oldHolder: RecyclerView.ViewHolder,
            newHolder: RecyclerView.ViewHolder,
            fromLeft: Int,
            fromTop: Int,
            toLeft: Int,
            toTop: Int
    ): Boolean {
        if (oldHolder === newHolder) {
            return animateMove(oldHolder, fromLeft, fromTop, toLeft, toTop)
        }
        val prevAlpha = oldHolder.itemView.alpha
        resetAnimation(oldHolder)
        oldHolder.itemView.alpha = prevAlpha
        resetAnimation(newHolder)
        newHolder.itemView.alpha = 0f
        pendingChanges.add(ChangeInfo(oldHolder, newHolder, fromLeft, fromTop, toLeft, toTop))
        return true
    }

    override fun endAnimation(item: RecyclerView.ViewHolder) {
        val view = item.itemView
        view.animate().cancel()

        item.endPendingAnimationForItem()

        for (i in additionsList.size - 1 downTo 0) {
            val additions = additionsList[i]
            if (additions.remove(item)) {
                view.alpha = 1f
                dispatchAddFinished(item)
                additionsList.removeListIfEmptyAt(i)
            }
        }

        for (i in movesList.size - 1 downTo 0) {
            val moves = movesList[i]
            for (j in moves.size - 1 downTo 0) {
                val moveInfo = moves[j]
                if (moveInfo.holder == item) {
                    view.alpha = 1f
                    dispatchMoveFinished(item)
                    moves.removeAt(j)
                    movesList.removeListIfEmptyAt(i)
                    break
                }
            }
        }

        for (i in changesList.size - 1 downTo 0) {
            val changes = changesList[i]
            endChangeAnimation(changes, item)
            changesList.removeListIfEmptyAt(i)
        }

        removeAnimations.remove(item)
        addAnimations.remove(item)
        changeAnimations.remove(item)
        moveAnimations.remove(item)
        dispatchFinishedWhenDone()
    }

    override fun isRunning(): Boolean = pendingAdditions.isNotEmpty() ||
            pendingChanges.isNotEmpty() ||
            pendingMoves.isNotEmpty() ||
            pendingRemovals.isNotEmpty() ||
            moveAnimations.isNotEmpty() ||
            removeAnimations.isNotEmpty() ||
            addAnimations.isNotEmpty() ||
            changeAnimations.isNotEmpty() ||
            movesList.isNotEmpty() ||
            additionsList.isNotEmpty() ||
            changesList.isNotEmpty()

    override fun endAnimations() {
        endPendingAnimations()
        endAnimationsInProgress()
        cancelAllAnimations()
        dispatchAnimationsFinished()
    }

    private fun animateRemoveImpl(holder: RecyclerView.ViewHolder) {
        val view = holder.itemView
        val animation = view.animate()
        removeAnimations.add(holder)
        animation.setDuration(REMOVE_DURATION)
                .alpha(0f)
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationStart(animator: Animator) {
                        dispatchRemoveStarting(holder)
                    }

                    override fun onAnimationEnd(animator: Animator) {
                        animation.setListener(null)
                        view.alpha = 1f
                        dispatchRemoveFinished(holder)
                        removeAnimations.remove(holder)
                        dispatchFinishedWhenDone()
                    }
                }).start()
    }

    private fun processPendingAdds(
            removalsPending: Boolean,
            movesPending: Boolean,
            changesPending: Boolean
    ) {
        val additions = pendingAdditions.toMutableList()
        additionsList.add(additions)
        pendingAdditions.clear()
        val adder = Runnable {
            for (holder in additions) {
                animateAddImpl(holder)
            }
            additions.clear()
            additionsList.remove(additions)
        }
        if (removalsPending || movesPending || changesPending) {
            val totalDelay = removeDuration + maxOf(
                    if (movesPending) moveDuration else 0,
                    if (changesPending) changeDuration else 0
            )
            val view = additions[0].itemView
            view.postOnAnimationDelayed(adder, totalDelay)
        } else {
            adder.run()
        }
    }

    private fun animateAddImpl(holder: RecyclerView.ViewHolder) {
        val view = holder.itemView
        val animation = view.animate()
        addAnimations.add(holder)
        animation.alpha(1f)
                .setDuration(addDuration)
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationStart(animator: Animator) {
                        dispatchAddStarting(holder)
                    }

                    override fun onAnimationCancel(animator: Animator) {
                        view.alpha = 1f
                    }

                    override fun onAnimationEnd(animator: Animator) {
                        animation.setListener(null)
                        dispatchAddFinished(holder)
                        addAnimations.remove(holder)
                        dispatchFinishedWhenDone()
                    }
                }).start()
    }

    private fun processPendingMoves(removalsPending: Boolean) {
        val moves = pendingMoves.toMutableList()
        movesList.add(moves)
        pendingMoves.clear()
        val mover = Runnable {
            for (moveInfo in moves) {
                animateMoveImpl(moveInfo.holder)
            }
            moves.clear()
            movesList.remove(moves)
        }
        if (removalsPending) {
            val view = moves[0].holder.itemView
            view.postOnAnimationDelayed(mover, removeDuration)
        } else {
            mover.run()
        }
    }

    private fun animateMoveImpl(holder: RecyclerView.ViewHolder) {
        val view = holder.itemView
        moveAnimations.add(holder)

        view.animate().alpha(0f)
                .setDuration(moveDuration / 2)
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationStart(animator: Animator) {
                        dispatchMoveStarting(holder)
                    }

                    override fun onAnimationEnd(animator: Animator) {
                        view.alpha = 0f
                        view.animate().alpha(1f)
                                .setDuration(moveDuration / 2)
                                .setListener(object : AnimatorListenerAdapter() {
                                    override fun onAnimationEnd(animator: Animator) {
                                        view.animate().setListener(null)
                                        dispatchMoveFinished(holder)
                                        moveAnimations.remove(holder)
                                        dispatchFinishedWhenDone()
                                    }
                                }).start()
                    }
                }).start()
    }

    private fun processPendingChanges(removalsPending: Boolean) {
        val changes = pendingChanges.toMutableList()
        changesList.add(changes)
        pendingChanges.clear()
        val changer = Runnable {
            for (change in changes) {
                animateChangeImpl(change)
            }
            changes.clear()
            changesList.remove(changes)
        }
        if (removalsPending) {
            val holder = changes[0].oldHolder
            if (holder != null) {
                holder.itemView.postOnAnimationDelayed(changer, removeDuration)
            } else {
                changer.run()
            }
        } else {
            changer.run()
        }
    }

    private fun animateChangeImpl(changeInfo: ChangeInfo) {
        val oldHolder = changeInfo.oldHolder
        val newHolder = changeInfo.newHolder
        if (oldHolder != null) {
            val oldView = oldHolder.itemView
            val oldAnim = oldView.animate().setDuration(changeDuration)
            changeAnimations.add(oldHolder)
            oldAnim.alpha(0f).setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animator: Animator) {
                    dispatchChangeStarting(oldHolder, true)
                }

                override fun onAnimationEnd(animator: Animator) {
                    oldAnim.setListener(null)
                    oldView.alpha = 1f
                    dispatchChangeFinished(oldHolder, true)
                    changeAnimations.remove(oldHolder)
                    dispatchFinishedWhenDone()
                }
            }).start()
        }
        if (newHolder != null) {
            val newView = newHolder.itemView
            val newAnim = newView.animate().setDuration(changeDuration)
            changeAnimations.add(newHolder)
            newAnim.alpha(1f).setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animator: Animator) {
                    dispatchChangeStarting(newHolder, false)
                }

                override fun onAnimationEnd(animator: Animator) {
                    newAnim.setListener(null)
                    newView.alpha = 1f
                    dispatchChangeFinished(newHolder, false)
                    changeAnimations.remove(newHolder)
                    dispatchFinishedWhenDone()
                }
            }).start()
        }
    }

    private fun endChangeAnimation(
            infoList: MutableList<ChangeInfo>,
            item: RecyclerView.ViewHolder
    ) {
        for (i in infoList.size - 1 downTo 0) {
            val changeInfo = infoList[i]
            if (endChangeAnimationIfNecessary(changeInfo, item)) {
                if (changeInfo.oldHolder == null && changeInfo.newHolder == null) {
                    infoList.removeAt(i)
                }
            }
        }
    }

    private fun endChangeAnimationIfNecessary(changeInfo: ChangeInfo) {
        if (changeInfo.oldHolder != null) {
            endChangeAnimationIfNecessary(changeInfo, changeInfo.oldHolder!!)
        }
        if (changeInfo.newHolder != null) {
            endChangeAnimationIfNecessary(changeInfo, changeInfo.newHolder!!)
        }
    }

    private fun endChangeAnimationIfNecessary(
            changeInfo: ChangeInfo,
            item: RecyclerView.ViewHolder
    ): Boolean {
        var oldItem = false
        if (changeInfo.newHolder === item) {
            changeInfo.newHolder = null
        } else if (changeInfo.oldHolder === item) {
            changeInfo.oldHolder = null
            oldItem = true
        } else {
            return false
        }
        item.itemView.apply {
            alpha = 1f
            translationX = 0f
            translationY = 0f
        }
        dispatchChangeFinished(item, oldItem)
        return true
    }

    private fun resetAnimation(holder: RecyclerView.ViewHolder) {
        holder.itemView.animate().interpolator = defaultInterpolator
        endAnimation(holder)
    }

    private fun RecyclerView.ViewHolder.endPendingAnimationForItem() {
        val view = this.itemView
        for (i in pendingMoves.size - 1 downTo 0) {
            val moveInfo = pendingMoves[i]
            if (moveInfo.holder == this) {
                view.alpha = 1f
                dispatchMoveFinished(this)
                pendingMoves.removeAt(i)
            }
        }
        endChangeAnimation(pendingChanges, this)
        if (pendingRemovals.remove(this)) {
            view.alpha = 1f
            dispatchRemoveFinished(this)
        }
        if (pendingAdditions.remove(this)) {
            view.alpha = 1f
            dispatchAddFinished(this)
        }
    }

    private fun dispatchFinishedWhenDone() {
        if (!isRunning) {
            dispatchAnimationsFinished()
        }
    }

    private fun endPendingAnimations() {
        for (i in pendingMoves.size - 1 downTo 0) {
            val moveInfo = pendingMoves[i]
            val view = moveInfo.holder.itemView
            view.alpha = 1f
            dispatchMoveFinished(moveInfo.holder)
            pendingMoves.removeAt(i)
        }
        for (i in pendingRemovals.size - 1 downTo 0) {
            val item = pendingRemovals[i]
            dispatchRemoveFinished(item)
            pendingRemovals.removeAt(i)
        }
        for (i in pendingAdditions.size - 1 downTo 0) {
            val item = pendingAdditions[i]
            item.itemView.alpha = 1f
            dispatchAddFinished(item)
            pendingAdditions.removeAt(i)
        }
        for (i in pendingChanges.size - 1 downTo 0) {
            endChangeAnimationIfNecessary(pendingChanges[i])
        }
        pendingChanges.clear()
    }

    private fun endAnimationsInProgress() {
        for (i in movesList.size - 1 downTo 0) {
            val moves = movesList[i]
            for (j in moves.size - 1 downTo 0) {
                val moveInfo = moves[j]
                val view = moveInfo.holder.itemView
                view.alpha = 1f
                dispatchMoveFinished(moveInfo.holder)
                moves.removeAt(j)
                movesList.removeListIfEmptyAt(i)
            }
        }

        for (i in additionsList.size - 1 downTo 0) {
            val additions = additionsList[i]
            for (j in additions.size - 1 downTo 0) {
                val item = additions[j]
                item.itemView.alpha = 1f
                dispatchAddFinished(item)
                additions.removeAt(j)
                additionsList.removeListIfEmptyAt(i)
            }
        }
        for (i in changesList.size - 1 downTo 0) {
            val changes = changesList[i]
            for (j in changes.size - 1 downTo 0) {
                endChangeAnimationIfNecessary(changes[j])
                changesList.removeListIfEmptyAt(i)
            }
        }
    }

    private fun cancelAllAnimations() {
        removeAnimations.cancelAnimations()
        moveAnimations.cancelAnimations()
        addAnimations.cancelAnimations()
        changeAnimations.cancelAnimations()
    }

    private fun MutableList<RecyclerView.ViewHolder>.cancelAnimations() {
        for (i in this.size - 1 downTo 0) {
            this[i].itemView.animate().cancel()
        }
    }

}

private fun <T> MutableList<MutableList<T>>.removeListIfEmptyAt(index: Int) {
    if (index in indices && this[index].isEmpty()) {
        removeAt(index)
    }
}

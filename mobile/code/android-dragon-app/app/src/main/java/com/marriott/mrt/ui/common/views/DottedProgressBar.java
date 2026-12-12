package com.marriott.mrt.ui.common.views;

import android.animation.Animator;
import android.animation.Animator.AnimatorListener;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.animation.ValueAnimator.AnimatorUpdateListener;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.core.content.ContextCompat;

import com.marriott.mrt.R;

import java.util.ArrayList;
import java.util.List;

/**
 * A custom progress indicator that displays a series of dots that bubble up in a wave pattern or
 * bouncing bubbles.
 */
public class DottedProgressBar extends View {

    private static final int ANIMATION_DURATION_FOR_DOTTED_PROGRESS = 255;
    private static final int ANIMATION_DURATION_FOR_DOTTED_BOUNCING_PROGRESS = 255;
    private static final int NUMBER_OF_DOTS_ANIMATED = 3;
    private static final int REPEAT_ANIMATION_DELAY_FOR_DOTTED_BOUNCING_PROGRESS = 500;

    private float[] mProgressDotReferenceValues;
    private Paint mPaint = new Paint();
    private AnimatorSet mAnimatorSet;

    private int mProgressDotColor;
    private float mProgressDotRadius;
    private float mProgressDotBounceRadius;
    private float mProgressDotSpacing;
    private float mProgressDotRadiusDelta;
    private float mProgressDotDiameter;
    private float mProgressDotBounceDiameter;
    private int mNumberOfDots;
    private boolean mIsBouncingProgress;
    private int mAnimationDuration;
    private View mView;

    public DottedProgressBar(Context context, View view, int progressDotColor,
            float progressDotRadius, float progressDotBounceRadius, float progressDotSpacing,
            int numberOfDots, boolean isBouncingProgress) {
        super(context);
        mView = view;
        mProgressDotColor = progressDotColor;
        mProgressDotRadius = progressDotRadius;
        mProgressDotBounceRadius = progressDotBounceRadius;
        mProgressDotSpacing = progressDotSpacing;
        mNumberOfDots = numberOfDots;
        mIsBouncingProgress = isBouncingProgress;
        initializeAnimationData();
    }

    public DottedProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        initView(context, attrs, this);
    }

    public DottedProgressBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context, attrs, this);
    }

    private void initView(Context context, AttributeSet attrs, View view) {
        mView = view;
        if (attrs == null) {
            mProgressDotColor = ContextCompat.getColor(context, R.color.neutral_30);
            mProgressDotRadius = getResources().getDimension(R.dimen.progress_dot_radius);
            mProgressDotBounceRadius = getResources().getDimension(R.dimen.progress_dot_bounce_radius);
            mProgressDotSpacing = getResources().getDimension(R.dimen.progress_dot_spacing);
            mNumberOfDots = 5;
            mIsBouncingProgress = false;
        }
        else {
            TypedArray typedArray = context.obtainStyledAttributes(attrs,
                    R.styleable.DottedProgressBar);

            mProgressDotColor = typedArray.getColor
                    (R.styleable.DottedProgressBar_progressDotColor,
                            ContextCompat.getColor(context, R.color.neutral_30));
            mProgressDotRadius = typedArray.getDimension(
                    R.styleable.DottedProgressBar_progressDotRadius,
                    getResources().getDimension(R.dimen.progress_dot_radius));
            mProgressDotBounceRadius = typedArray.getDimension(
                    R.styleable.DottedProgressBar_progressDotBounceRadius,
                    getResources().getDimension(R.dimen.progress_dot_bounce_radius));
            mProgressDotSpacing = typedArray.getDimension(
                    R.styleable.DottedProgressBar_progressDotSpacing,
                    getResources().getDimension(R.dimen.progress_dot_spacing));
            mIsBouncingProgress = typedArray.getBoolean(
                    R.styleable.DottedProgressBar_isBouncingProgress, false);
            mNumberOfDots = typedArray.getInteger(
                    R.styleable.DottedProgressBar_progressNumberOfDots,
                    5);

            typedArray.recycle();
        }

        initializeAnimationData();
    }

    /**
     * Initializing the data required for animation
     */
    private void initializeAnimationData() {
        mProgressDotReferenceValues = new float[mNumberOfDots];

        mProgressDotRadiusDelta = Math.abs(mProgressDotBounceRadius - mProgressDotRadius);
        mProgressDotDiameter = mProgressDotRadius * 2;
        mProgressDotBounceDiameter = mProgressDotBounceRadius * 2;

        float offsetReferenceValue;
        if (mIsBouncingProgress) {
            mAnimationDuration = ANIMATION_DURATION_FOR_DOTTED_BOUNCING_PROGRESS;
            offsetReferenceValue = mProgressDotBounceRadius;
        }
        else {
            mAnimationDuration = ANIMATION_DURATION_FOR_DOTTED_PROGRESS;
            offsetReferenceValue = mProgressDotRadius;
        }

        for (int x = 0; x < mProgressDotReferenceValues.length; x++) {
            mProgressDotReferenceValues[x] = offsetReferenceValue;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int width = (int) (getPaddingLeft() + mProgressDotRadiusDelta
                           + (mProgressDotDiameter + mProgressDotSpacing) * (mNumberOfDots - 1)
                           + mProgressDotDiameter
                           + mProgressDotRadiusDelta + getPaddingRight());
        int height = (int) (mProgressDotBounceDiameter + getPaddingTop() + getPaddingBottom());

        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        createDots(canvas, getPaddingLeft(), getPaddingTop());
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }

    public void stopAnimation() {
        if (mAnimatorSet != null && (mAnimatorSet.isStarted() || mAnimatorSet.isRunning())) {
            mAnimatorSet.pause();
        }
    }

    /**
     * Drawing the dots in different size
     *
     * @param canvas
     * @param paddingLeft
     * @param paddingTop
     */
    public void createDots(Canvas canvas, int paddingLeft, int paddingTop) {
        mPaint.reset();
        mPaint.setColor(mProgressDotColor);
        for (int x = 0; x < mNumberOfDots; x++) {
            float cx = paddingLeft + mProgressDotRadiusDelta
                       + (mProgressDotDiameter + mProgressDotSpacing) * x + mProgressDotRadius;
            float cy = paddingTop + mProgressDotBounceRadius;
            if (mIsBouncingProgress) {
                canvas.drawCircle(cx, mProgressDotReferenceValues[x], mProgressDotRadius, mPaint);
            }
            else {
                canvas.drawCircle(cx, cy, mProgressDotReferenceValues[x], mPaint);
            }
        }
    }

    /**
     * Creates a {@link ValueAnimator} for each dot and adds them all to a common {@link
     * AnimatorSet} to animate them together and to repeat them once all of the {@link
     * ValueAnimator} animations have completed.
     */
    public void startAnimation() {
        if (mAnimatorSet != null) {
            if (mAnimatorSet.isPaused()) {
                mAnimatorSet.resume();
                return;
            }
            if (mAnimatorSet.isStarted() || mAnimatorSet.isRunning()) {
                return;
            }
        }

        List<Animator> valueAnimators = new ArrayList<>(mNumberOfDots);
        long startDelay = mAnimationDuration / NUMBER_OF_DOTS_ANIMATED;

        for (int x = 0; x < mNumberOfDots; x++) {
            valueAnimators.add(getProgressDotValueAnimator(x, startDelay * x));
        }

        mAnimatorSet = new AnimatorSet();
        mAnimatorSet.playTogether(valueAnimators);
        mAnimatorSet.addListener(new AnimatorListener() {
            private boolean mCancelled = false;

            @Override
            public void onAnimationStart(Animator animation) {
                mCancelled = false;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                if (!mCancelled) {
                    if (mIsBouncingProgress) {
                        animation.setStartDelay(REPEAT_ANIMATION_DELAY_FOR_DOTTED_BOUNCING_PROGRESS);
                    }
                    animation.start();
                }
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                mCancelled = true;
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
            }
        });
        mAnimatorSet.start();
    }

    /**
     * Create a {@link ValueAnimator} that will animate one of the dots
     *
     * @param dotPosition
     *         The position from left to right of the dot this {@link ValueAnimator} will be
     *         animating
     * @param startDelay
     *         The delay before this {@link ValueAnimator} should start. This is used to create the
     *         wave effect
     *
     * @return A {@link ValueAnimator} that will animate the dot at dotPosition.
     */
    private ValueAnimator getProgressDotValueAnimator(final int dotPosition, long startDelay) {
        ValueAnimator valueAnimator;
        if (mIsBouncingProgress) {
            //TODO replace the value 20 with the appropriate attribute value
            valueAnimator = ValueAnimator.ofFloat(20,
                    mProgressDotRadius);
        }
        else {
            valueAnimator = ValueAnimator.ofFloat(mProgressDotRadius,
                    mProgressDotBounceRadius);
        }
        valueAnimator.setDuration(mAnimationDuration);
        valueAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        valueAnimator.setRepeatCount(1);
        valueAnimator.setRepeatMode(ValueAnimator.REVERSE);
        valueAnimator.setStartDelay(startDelay);
        valueAnimator.addUpdateListener(new AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                mProgressDotReferenceValues[dotPosition] = (float) animation.getAnimatedValue();
                if (mView != null) {
                    mView.invalidate();
                }
            }
        });

        return valueAnimator;
    }
}

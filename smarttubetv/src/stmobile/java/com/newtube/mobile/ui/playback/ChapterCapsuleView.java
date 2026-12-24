package com.newtube.mobile.ui.playback;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * NEWTUBE(chapters): the current-chapter label as a capsule. A translucent dark track spans the
 * view; inside it, an inset pill in a light-red gradient (the seek line's {@code #FF8A80} family)
 * fills left-to-right with the chapter's progress. The text is drawn by {@link TextView} on top.
 *
 * <p>The displayed fraction animates smoothly toward each new target (the progress tick calls
 * {@link #setChapterProgress} a few times a second; restarting the animator from the current
 * value makes the fill chase the target instead of stepping). {@link #snapChapterProgress}
 * jumps with no animation — for a chapter change (a backwards sweep would look wrong) and for
 * the first appearance.
 */
public final class ChapterCapsuleView extends AppCompatTextView {
    /** How long a fill move takes; longer than the progress tick, so moves blend together. */
    private static final long ANIMATION_MS = 450;
    /** Track: dark translucent, like the scrub pill's background darkened over any picture. */
    private static final int TRACK_COLOR = 0x59000000;
    /** Hairline around the track so the capsule reads over bright frames. */
    private static final int STROKE_COLOR = 0x2EFFFFFF;
    /** Fill gradient, light salmon to a deeper red at the leading tip. */
    private static final int FILL_START = 0x80FF8A80;
    private static final int FILL_END = 0xB3FF5252;

    private final Paint mTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    private final float mInset;
    private final float mStrokeWidth;

    private float mFraction; // displayed
    private float mTarget;
    @Nullable private ValueAnimator mAnimator;
    @Nullable private Shader mFillShader;
    private float mShaderWidth = -1f;

    public ChapterCapsuleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setBackground(null); // the capsule is drawn in onDraw, behind the text
        float density = getResources().getDisplayMetrics().density;
        mInset = 2f * density;
        mStrokeWidth = density; // 1dp
        mTrackPaint.setColor(TRACK_COLOR);
        mStrokePaint.setColor(STROKE_COLOR);
        mStrokePaint.setStyle(Paint.Style.STROKE);
        mStrokePaint.setStrokeWidth(mStrokeWidth);
    }

    /** Animate the fill toward {@code fraction} (0..1, clamped). */
    public void setChapterProgress(float fraction) {
        float target = clamp(fraction);
        if (Math.abs(target - mTarget) < 0.0005f) {
            return;
        }
        mTarget = target;
        if (mAnimator != null) {
            mAnimator.cancel();
        }
        mAnimator = ValueAnimator.ofFloat(mFraction, target);
        mAnimator.setDuration(ANIMATION_MS);
        mAnimator.setInterpolator(new DecelerateInterpolator());
        mAnimator.addUpdateListener(animation -> {
            mFraction = (Float) animation.getAnimatedValue();
            invalidate();
        });
        mAnimator.start();
    }

    /** Jump to {@code fraction} with no animation (chapter change, first appearance). */
    public void snapChapterProgress(float fraction) {
        if (mAnimator != null) {
            mAnimator.cancel();
            mAnimator = null;
        }
        mFraction = mTarget = clamp(fraction);
        invalidate();
    }

    private static float clamp(float fraction) {
        return Math.max(0f, Math.min(1f, fraction));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        if (width > 0 && height > 0) {
            float radius = height / 2f;
            mRect.set(0, 0, width, height);
            canvas.drawRoundRect(mRect, radius, radius, mTrackPaint);

            float insetWidth = width - mInset * 2;
            float fillWidth = insetWidth * mFraction;
            float fillHeight = height - mInset * 2;
            if (fillWidth > 0 && fillHeight > 0) {
                if (fillWidth != mShaderWidth) {
                    mShaderWidth = fillWidth;
                    mFillShader = new LinearGradient(mInset, 0, mInset + fillWidth, 0,
                            new int[] {FILL_START, FILL_END}, null, Shader.TileMode.CLAMP);
                    mFillPaint.setShader(mFillShader);
                }
                mRect.set(mInset, mInset, mInset + Math.max(fillWidth, fillHeight),
                        mInset + fillHeight);
                canvas.drawRoundRect(mRect, fillHeight / 2f, fillHeight / 2f, mFillPaint);
            }

            mRect.set(mStrokeWidth / 2f, mStrokeWidth / 2f,
                    width - mStrokeWidth / 2f, height - mStrokeWidth / 2f);
            canvas.drawRoundRect(mRect, radius, radius, mStrokePaint);
        }
        super.onDraw(canvas);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (mAnimator != null) {
            mAnimator.cancel();
            mAnimator = null;
        }
        super.onDetachedFromWindow();
    }

}

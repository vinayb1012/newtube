package com.newtube.mobile.ui.common;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * NEWTUBE(tv-focus): in the sttv flavor the touch layouts run under a D-pad, where
 * Android focus is invisible (the ripple only exists for touch). This paints a
 * stroke selector as the foreground of every focusable/clickable view, so the
 * focused card/button reads at couch distance. Installed only for the TV flavor
 * (MobileMainApplication checks BuildConfig.FLAVOR); the phone build never sees it.
 */
public final class TvFocusHighlight {
    private static StateListDrawable sSelector;
    private static final Set<View> sHooked = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<View, Long> sLastApplyMs = Collections.synchronizedMap(new WeakHashMap<>());

    private TvFocusHighlight() {
    }

    public static void install(Application application) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                hook(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
                hook(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void hook(Activity activity) {
        if (activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        decor.post(() -> apply(decor));
        if (!sHooked.add(decor)) {
            return; // listener already attached for this window
        }
        decor.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, orr, ob) ->
                v.post(() -> {
                    if (shouldApply(decor)) {
                        apply(decor);
                    }
                }));
    }

    private static void apply(View view) {
        if (view.isClickable() || view.isFocusable()) {
            if (!view.isFocusable()) {
                view.setFocusable(true);
            }
            if (view.getForeground() == null) {
                view.setForeground(selector(view.getContext()));
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                apply(group.getChildAt(i));
            }
        }
    }

    private static synchronized StateListDrawable selector(Context context) {
        if (sSelector != null) {
            return sSelector;
        }
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable focused = new GradientDrawable();
        focused.setCornerRadius(10 * density);
        focused.setStroke(Math.max(1, Math.round(3 * density)), 0xFFFF8A80);
        focused.setColor(0x33FFFFFF);
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[] {android.R.attr.state_focused}, focused);
        selector.addState(new int[] {android.R.attr.state_pressed}, focused);
        selector.addState(new int[] {}, new ColorDrawable(Color.TRANSPARENT));
        sSelector = selector;
        return sSelector;
    }

    /** Layout passes during scroll/fling would re-traverse constantly; callers post freely. */
    static boolean shouldApply(View decor) {
        long now = SystemClock.uptimeMillis();
        synchronized (sLastApplyMs) {
            Long last = sLastApplyMs.get(decor);
            if (last != null && now - last < 250) {
                return false;
            }
            sLastApplyMs.put(decor, now);
            return true;
        }
    }
}

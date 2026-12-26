package com.newtube.mobile.ui.playback;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * NEWTUBE(chapters): the quiet overlays of the phone player: the current chapter's
 * title under the video while the controls are hidden (the capsule - toggled by the
 * h key, the gear menu, and Settings) and the chapter title over the seek bar
 * (gear/Settings only, never the h key). Both on by default. A private preferences file,
 * like the mobile flavor's other one-off stores (PlayerGesturePrefs, CastPrefs).
 */
public final class PlayerOverlayPrefs {

    private static final String PREFS_NAME = "newtube_overlays";
    private static final String KEY_CHAPTER_LABEL = "chapter_label";
    private static final String KEY_SEEKBAR_CHAPTER = "seekbar_chapter";
    private static final String KEY_CHAPTER_INFO = "chapter_info";
    private static final String CHAPTER_INFO_TIME_LEFT = "time_left";
    private static final String CHAPTER_INFO_PERCENT = "percent";

    private PlayerOverlayPrefs() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** The playing chapter's title under the video while the controls are hidden. On by default. */
    public static boolean isChapterLabelOn(Context context) {
        return prefs(context).getBoolean(KEY_CHAPTER_LABEL, true);
    }

    public static void setChapterLabelOn(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_CHAPTER_LABEL, on).apply();
    }

    /** The chapter title line above the seek bar while the controls are up. On by default. */
    public static boolean isSeekBarChapterOn(Context context) {
        return prefs(context).getBoolean(KEY_SEEKBAR_CHAPTER, true);
    }

    public static void setSeekBarChapterOn(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_SEEKBAR_CHAPTER, on).apply();
    }

    /** What the chapter line adds to the title: time left in the chapter (default) or % completed. */
    public static boolean isChapterInfoTimeLeft(Context context) {
        return !CHAPTER_INFO_PERCENT.equals(prefs(context).getString(KEY_CHAPTER_INFO, CHAPTER_INFO_TIME_LEFT));
    }

    public static void setChapterInfoTimeLeft(Context context, boolean timeLeft) {
        prefs(context).edit().putString(KEY_CHAPTER_INFO,
                timeLeft ? CHAPTER_INFO_TIME_LEFT : CHAPTER_INFO_PERCENT).apply();
    }
}

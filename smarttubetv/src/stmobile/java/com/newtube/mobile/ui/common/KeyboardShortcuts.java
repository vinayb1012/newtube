package com.newtube.mobile.ui.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.KeyEvent;
import android.view.View;

import com.liskovsoft.smartyoutubetv2.common.app.presenters.SearchPresenter;

/**
 * NEWTUBE(keyboard): YouTube's keyboard shortcuts, for a tablet with a hardware keyboard.
 *
 * <p>All key bindings live here, in one table, so they are easy to read and change. A screen that
 * can act on the player keys implements {@link Host}; {@link MobileActivity#dispatchKeyEvent}
 * routes the mapped keys to it. Back ({@code Esc}, {@code Backspace}, {@code Alt+Left}) and
 * {@code /} (search) are handled on every screen, like the browser shortcuts they mirror.</p>
 *
 * <p>Keys are never captured while an editable text field has focus, so typing in search or in a
 * comment keeps working; only {@code Esc} still goes back there (it drops focus, as on the web).
 * Backspace and Alt+Left stay the text field's own keys while typing. Auto-repeat is forwarded
 * only for the seek and volume keys, where holding the key is meant to keep stepping.</p>
 */
public final class KeyboardShortcuts {
    public static final int ACTION_NONE = 0;
    public static final int ACTION_BACK = 1;
    public static final int ACTION_SEARCH = 2;
    public static final int ACTION_HELP = 3;

    public static final int ACTION_PLAY_PAUSE = 10;
    public static final int ACTION_SEEK_BACK_10 = 11;
    public static final int ACTION_SEEK_FORWARD_10 = 12;
    public static final int ACTION_SEEK_BACK_5 = 13;
    public static final int ACTION_SEEK_FORWARD_5 = 14;
    public static final int ACTION_VOLUME_UP = 15;
    public static final int ACTION_VOLUME_DOWN = 16;
    public static final int ACTION_MUTE = 17;
    public static final int ACTION_FULLSCREEN = 18;
    public static final int ACTION_CAPTIONS = 19;
    public static final int ACTION_STATS = 20;
    public static final int ACTION_SPEED_UP = 21;
    public static final int ACTION_SPEED_DOWN = 22;
    public static final int ACTION_NEXT = 23;
    public static final int ACTION_PREVIOUS = 24;
    public static final int ACTION_MINI_PLAYER = 25;
    public static final int ACTION_SEEK_START = 26;
    public static final int ACTION_SEEK_END = 27;
    public static final int ACTION_COPY_LINK = 28;
    public static final int ACTION_PLAY = 40;
    public static final int ACTION_PAUSE = 41;
    public static final int ACTION_LOOP = 42;
    public static final int ACTION_DOWNLOAD = 43;
    public static final int ACTION_CHAPTER_PREV = 44;
    public static final int ACTION_CHAPTER_NEXT = 45;
    public static final int ACTION_CHAPTER_OVERLAY = 46;
    /** {@code 0}..{@code 9}: jump to 0%..90% of the video. */
    public static final int ACTION_SEEK_PERCENT_0 = 30;
    public static final int ACTION_SEEK_PERCENT_9 = ACTION_SEEK_PERCENT_0 + 9;

    /** A screen that translates the mapped player keys into its own actions. */
    public interface Host {
        /** @return true if the action was acted on (the key is consumed either way) */
        boolean onShortcut(int action, KeyEvent event);
    }

    /** Same private-prefs pattern as PlayerGesturePrefs / CastPrefs. */
    private static final String PREFS_NAME = "newtube_shortcuts";
    private static final String KEY_ENABLED = "hardware_keyboard";

    private KeyboardShortcuts() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Player keys on or off; on by default. {@code Esc} and {@code /} always work. */
    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    /**
     * The single entry point from an activity's {@code dispatchKeyEvent}.
     *
     * @return true if the event was consumed
     */
    public static boolean handle(MobileActivity activity, KeyEvent event) {
        int action = actionFor(event);
        if (action == ACTION_NONE) {
            return false;
        }

        // Esc goes back everywhere, even while typing (it drops focus / leaves the screen).
        // Backspace and Alt+Left stay the text field's own keys while one is focused (delete,
        // move the cursor), and every other shortcut belongs to the field too.
        boolean typing = isTyping(activity);
        if (typing && (action != ACTION_BACK || event.getKeyCode() != KeyEvent.KEYCODE_ESCAPE)) {
            return false;
        }

        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;
        int repeats = event.getRepeatCount();

        if (action == ACTION_BACK) {
            if (down && repeats == 0) {
                activity.getOnBackPressedDispatcher().onBackPressed();
            }
            return true;
        }

        if (action == ACTION_SEARCH) {
            if (down && repeats == 0) {
                SearchPresenter.instance(activity).startSearch(null);
            }
            return true;
        }

        if (!isEnabled(activity)) {
            return false;
        }

        if (!(activity instanceof Host)) {
            return false;
        }

        // Swallow the key-up too, so a focused button never treats the release as its click.
        if (!down) {
            return true;
        }
        if (repeats > 0 && !isRepeatable(action)) {
            return true; // holding a one-shot key must not toggle (or open a sheet) again
        }
        ((Host) activity).onShortcut(action, event);
        return true;
    }

    /** True when the focused view edits text (search field, comment box, code field...). */
    private static boolean isTyping(MobileActivity activity) {
        View focus = activity.getCurrentFocus();
        return focus != null && focus.onCheckIsTextEditor();
    }

    private static boolean isRepeatable(int action) {
        switch (action) {
            case ACTION_SEEK_BACK_10:
            case ACTION_SEEK_FORWARD_10:
            case ACTION_SEEK_BACK_5:
            case ACTION_SEEK_FORWARD_5:
            case ACTION_VOLUME_UP:
            case ACTION_VOLUME_DOWN:
                return true;
            default:
                return false;
        }
    }

    /**
     * YouTube's key map. Returns {@link #ACTION_NONE} for keys this
     * app has no shortcut for (they fall through to normal Android focus/typing).
     */
    static int actionFor(KeyEvent event) {
        return event == null ? ACTION_NONE : actionForKey(event.getKeyCode(), event.getMetaState());
    }

    /** The key table on raw keycode/meta (unit-testable without a KeyEvent). */
    static int actionForKey(int key, int metaState) {
        boolean shift = (metaState & KeyEvent.META_SHIFT_ON) != 0;

        if (key >= KeyEvent.KEYCODE_0 && key <= KeyEvent.KEYCODE_9) {
            return ACTION_SEEK_PERCENT_0 + (key - KeyEvent.KEYCODE_0);
        }
        if (key >= KeyEvent.KEYCODE_NUMPAD_0 && key <= KeyEvent.KEYCODE_NUMPAD_9) {
            return ACTION_SEEK_PERCENT_0 + (key - KeyEvent.KEYCODE_NUMPAD_0);
        }

        switch (key) {
            case KeyEvent.KEYCODE_ESCAPE:
            case KeyEvent.KEYCODE_DEL:
                return ACTION_BACK;
            case KeyEvent.KEYCODE_DPAD_LEFT:
                // Alt+Left is the browser's back; Shift+Left is the previous chapter;
                // plain Left is a 5s seek.
                if ((metaState & KeyEvent.META_ALT_ON) != 0) {
                    return ACTION_BACK;
                }
                return shift ? ACTION_CHAPTER_PREV : ACTION_SEEK_BACK_5;
            case KeyEvent.KEYCODE_SLASH:
                return shift ? ACTION_HELP : ACTION_SEARCH;
            // Hardware media keys (Bluetooth keyboards/headsets) are handled here, in the
            // foreground activity's dispatch: consuming the event keeps the MediaSession
            // from also receiving it, which toggled twice on some devices when unhandled.
            case KeyEvent.KEYCODE_K:
            case KeyEvent.KEYCODE_SPACE:
                return ACTION_PLAY_PAUSE;
            case KeyEvent.KEYCODE_J:
                return ACTION_SEEK_BACK_10;
            case KeyEvent.KEYCODE_L:
                return ACTION_SEEK_FORWARD_10;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return shift ? ACTION_CHAPTER_NEXT : ACTION_SEEK_FORWARD_5;
            case KeyEvent.KEYCODE_DPAD_UP:
                return ACTION_VOLUME_UP;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return ACTION_VOLUME_DOWN;
            case KeyEvent.KEYCODE_M:
                return ACTION_MUTE;
            case KeyEvent.KEYCODE_F:
                return ACTION_FULLSCREEN;
            case KeyEvent.KEYCODE_C:
                return ACTION_CAPTIONS;
            case KeyEvent.KEYCODE_O:
                return ACTION_STATS;
            case KeyEvent.KEYCODE_I:
                return ACTION_MINI_PLAYER;
            case KeyEvent.KEYCODE_Y:
                return ACTION_COPY_LINK;
            case KeyEvent.KEYCODE_H:
                return ACTION_CHAPTER_OVERLAY;
            case KeyEvent.KEYCODE_R:
                return ACTION_LOOP;
            case KeyEvent.KEYCODE_D:
                return ACTION_DOWNLOAD;
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                return ACTION_PLAY_PAUSE;
            case KeyEvent.KEYCODE_MEDIA_PLAY:
                return ACTION_PLAY;
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_STOP:
                return ACTION_PAUSE;
            case KeyEvent.KEYCODE_MEDIA_NEXT:
                return ACTION_NEXT;
            case KeyEvent.KEYCODE_MEDIA_PREVIOUS:
                return ACTION_PREVIOUS;
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                return ACTION_SEEK_FORWARD_10;
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                return ACTION_SEEK_BACK_10;
            case KeyEvent.KEYCODE_COMMA:
                return shift ? ACTION_SPEED_DOWN : ACTION_NONE;
            case KeyEvent.KEYCODE_PERIOD:
                return shift ? ACTION_SPEED_UP : ACTION_NONE;
            case KeyEvent.KEYCODE_N:
                return shift ? ACTION_NEXT : ACTION_NONE;
            case KeyEvent.KEYCODE_P:
                return shift ? ACTION_PREVIOUS : ACTION_NONE;
            case KeyEvent.KEYCODE_MOVE_HOME:
                return ACTION_SEEK_START;
            case KeyEvent.KEYCODE_MOVE_END:
                return ACTION_SEEK_END;
            default:
                return ACTION_NONE;
        }
    }
}

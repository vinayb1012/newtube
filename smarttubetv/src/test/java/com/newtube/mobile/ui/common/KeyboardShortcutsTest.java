package com.newtube.mobile.ui.common;

import static org.junit.Assert.assertEquals;

import android.view.KeyEvent;

import org.junit.Test;

/** The 11729 key-table additions (media keys, chapters, loop, download) and their neighbors. */
public class KeyboardShortcutsTest {
    private static int action(int key) {
        return KeyboardShortcuts.actionForKey(key, 0);
    }

    private static int action(int key, int meta) {
        return KeyboardShortcuts.actionForKey(key, meta);
    }

    @Test
    public void mediaKeys() {
        assertEquals(KeyboardShortcuts.ACTION_PLAY_PAUSE, action(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        assertEquals(KeyboardShortcuts.ACTION_PLAY, action(KeyEvent.KEYCODE_MEDIA_PLAY));
        assertEquals(KeyboardShortcuts.ACTION_PAUSE, action(KeyEvent.KEYCODE_MEDIA_PAUSE));
        assertEquals(KeyboardShortcuts.ACTION_PAUSE, action(KeyEvent.KEYCODE_MEDIA_STOP));
        assertEquals(KeyboardShortcuts.ACTION_NEXT, action(KeyEvent.KEYCODE_MEDIA_NEXT));
        assertEquals(KeyboardShortcuts.ACTION_PREVIOUS, action(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        assertEquals(KeyboardShortcuts.ACTION_SEEK_FORWARD_10, action(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD));
        assertEquals(KeyboardShortcuts.ACTION_SEEK_BACK_10, action(KeyEvent.KEYCODE_MEDIA_REWIND));
    }

    @Test
    public void loopAndDownload() {
        assertEquals(KeyboardShortcuts.ACTION_LOOP, action(KeyEvent.KEYCODE_R));
        assertEquals(KeyboardShortcuts.ACTION_DOWNLOAD, action(KeyEvent.KEYCODE_D));
        // Captions stay on C; S is deliberately unbound.
        assertEquals(KeyboardShortcuts.ACTION_NONE, action(KeyEvent.KEYCODE_S));
        assertEquals(KeyboardShortcuts.ACTION_CAPTIONS, action(KeyEvent.KEYCODE_C));
    }

    @Test
    public void chapterOverlayKey() {
        // h toggles the capsule only; the seek-bar line is gear/Settings business.
        assertEquals(KeyboardShortcuts.ACTION_CHAPTER_OVERLAY, action(KeyEvent.KEYCODE_H));
    }

    @Test
    public void chapterKeys() {
        assertEquals(KeyboardShortcuts.ACTION_CHAPTER_PREV,
                action(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.META_SHIFT_ON));
        assertEquals(KeyboardShortcuts.ACTION_CHAPTER_NEXT,
                action(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.META_SHIFT_ON));
        assertEquals(KeyboardShortcuts.ACTION_SEEK_BACK_5, action(KeyEvent.KEYCODE_DPAD_LEFT));
        assertEquals(KeyboardShortcuts.ACTION_SEEK_FORWARD_5, action(KeyEvent.KEYCODE_DPAD_RIGHT));
        assertEquals(KeyboardShortcuts.ACTION_BACK,
                action(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.META_ALT_ON));
    }
}

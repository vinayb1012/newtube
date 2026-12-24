package com.newtube.mobile.ui.playback;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** The capsule fill fraction (MobilePlaybackActivity.chapterProgressFraction). */
public class ChapterCapsuleProgressTest {
    private static final float EPS = 0.0001f;

    @Test
    public void atStartMidAndEnd() {
        assertEquals(0f, MobilePlaybackActivity.chapterProgressFraction(10_000, 110_000, 10_000), EPS);
        assertEquals(0.5f, MobilePlaybackActivity.chapterProgressFraction(10_000, 110_000, 60_000), EPS);
        assertEquals(1f, MobilePlaybackActivity.chapterProgressFraction(10_000, 110_000, 110_000), EPS);
    }

    @Test
    public void clampsOutsideTheChapter() {
        assertEquals(0f, MobilePlaybackActivity.chapterProgressFraction(10_000, 110_000, 0), EPS);
        assertEquals(1f, MobilePlaybackActivity.chapterProgressFraction(10_000, 110_000, 999_000), EPS);
    }

    @Test
    public void unknownEndIsEmpty() {
        assertEquals(0f, MobilePlaybackActivity.chapterProgressFraction(10_000, 10_000, 50_000), EPS);
        assertEquals(0f, MobilePlaybackActivity.chapterProgressFraction(10_000, 5_000, 50_000), EPS);
    }
}

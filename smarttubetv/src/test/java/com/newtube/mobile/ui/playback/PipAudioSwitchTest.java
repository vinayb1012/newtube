package com.newtube.mobile.ui.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The PiP music button's guard (MobilePlaybackActivity.canSwitchToAudioFromPip). */
public class PipAudioSwitchTest {
    @Test
    public void pinnedWithPlayerPlays() {
        assertTrue(MobilePlaybackActivity.canSwitchToAudioFromPip(true, true, false));
    }

    @Test
    public void notPinnedOrEndedOrPlayerlessDoesNothing() {
        assertFalse(MobilePlaybackActivity.canSwitchToAudioFromPip(false, true, false));
        assertFalse(MobilePlaybackActivity.canSwitchToAudioFromPip(true, false, false));
        assertFalse(MobilePlaybackActivity.canSwitchToAudioFromPip(true, true, true));
    }
}

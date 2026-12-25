package com.newtube.mobile.ui.browse;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.newtube.mobile.update.AppUpdates;

import org.junit.Test;

/** When the update sheet may open unprompted (MobileBrowseActivity.shouldAutoShowUpdatePopup). */
public class UpdatePopupGuardTest {
    @Test
    public void unseenAvailableOrReadyOrRememberedShows() {
        assertTrue(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, true, true, false, true, false));
        assertTrue(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.READY, true, true, false, true, false));
        // IDLE = unseen remembered from a previous session; the sheet re-checks on open.
        assertTrue(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.IDLE, true, true, false, true, false));
    }

    @Test
    public void everyGuardBlocks() {
        // Not unseen / notifications off / sheet already up / backgrounded / mini-player up.
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, false, true, false, true, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, true, false, false, true, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, true, true, true, true, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, true, true, false, false, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.AVAILABLE, true, true, false, true, true));
    }

    @Test
    public void otherPhasesNeverShow() {
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.CHECKING, true, true, false, true, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.UP_TO_DATE, true, true, false, true, false));
        assertFalse(MobileBrowseActivity.shouldAutoShowUpdatePopup(
                AppUpdates.Phase.DOWNLOADING, true, true, false, true, false));
    }
}

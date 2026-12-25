package com.newtube.mobile.ui.search;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.InputDevice;

import org.junit.Test;

/** Which attached devices count as a hardware keyboard for search-field focus retention. */
public class SearchHardwareKeyboardTest {
    @Test
    public void realKeyboardCounts() {
        assertTrue(MobileSearchActivity.isHardwareKeyboard(
                InputDevice.KEYBOARD_TYPE_ALPHABETIC, false, InputDevice.SOURCE_KEYBOARD));
        assertTrue(MobileSearchActivity.isHardwareKeyboard(
                InputDevice.KEYBOARD_TYPE_ALPHABETIC, false,
                InputDevice.SOURCE_KEYBOARD | InputDevice.SOURCE_DPAD));
    }

    @Test
    public void virtualAndNonKeyboardsDoNot() {
        // ADB-injected / emulator virtual keyboards must not trigger the hardware path.
        assertFalse(MobileSearchActivity.isHardwareKeyboard(
                InputDevice.KEYBOARD_TYPE_ALPHABETIC, true, InputDevice.SOURCE_KEYBOARD));
        assertFalse(MobileSearchActivity.isHardwareKeyboard(
                InputDevice.KEYBOARD_TYPE_NONE, false, InputDevice.SOURCE_KEYBOARD));
        assertFalse(MobileSearchActivity.isHardwareKeyboard(
                InputDevice.KEYBOARD_TYPE_ALPHABETIC, false, InputDevice.SOURCE_DPAD));
    }
}

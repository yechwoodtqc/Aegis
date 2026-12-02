package com.beemdevelopment.aegis.ui;

import android.view.KeyEvent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 23, application = android.app.Application.class)
public class MainActivityKeypadTest {
    @Test
    public void phoneKeypadNumbersMapToVisibleEntryIndexes() throws Exception {
        int[] keyCodes = {
                KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3,
                KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_6,
                KeyEvent.KEYCODE_7, KeyEvent.KEYCODE_8, KeyEvent.KEYCODE_9,
                KeyEvent.KEYCODE_0
        };

        for (int i = 0; i < keyCodes.length; i++) {
            assertEquals(i, mapKeyCode(keyCodes[i]));
        }
    }

    @Test
    public void numpadNumbersMapToVisibleEntryIndexes() throws Exception {
        int[] keyCodes = {
                KeyEvent.KEYCODE_NUMPAD_1, KeyEvent.KEYCODE_NUMPAD_2, KeyEvent.KEYCODE_NUMPAD_3,
                KeyEvent.KEYCODE_NUMPAD_4, KeyEvent.KEYCODE_NUMPAD_5, KeyEvent.KEYCODE_NUMPAD_6,
                KeyEvent.KEYCODE_NUMPAD_7, KeyEvent.KEYCODE_NUMPAD_8, KeyEvent.KEYCODE_NUMPAD_9,
                KeyEvent.KEYCODE_NUMPAD_0
        };

        for (int i = 0; i < keyCodes.length; i++) {
            assertEquals(i, mapKeyCode(keyCodes[i]));
        }
    }

    @Test
    public void nonNumericKeysDoNotSelectVaultEntries() throws Exception {
        assertEquals(-1, mapKeyCode(KeyEvent.KEYCODE_DPAD_CENTER));
        assertEquals(-1, mapKeyCode(KeyEvent.KEYCODE_ENTER));
        assertEquals(-1, mapKeyCode(KeyEvent.KEYCODE_A));
    }

    private static int mapKeyCode(int keyCode) throws Exception {
        Method method = MainActivity.class.getDeclaredMethod("keyCodeToEntryIndex", int.class);
        method.setAccessible(true);
        return (int) method.invoke(null, keyCode);
    }
}

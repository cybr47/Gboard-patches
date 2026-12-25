package dev.jason.gboardpatches.extension.numberhints;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public final class GboardHideNumberHintsViewTest {
    private Context context;
    private SharedPreferences preferences;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = GboardPatchesSettings.preferences(context);
        preferences.edit().clear().commit();
    }

    @Test
    public void enabledHidesAllTenHintsInBothCasesAndNestedLayouts() {
        GboardHideNumberHintsSettings.writeEnabled(preferences, true);
        String letters = "qwertyuiopQWERTYUIOP";
        String digits = "12345678901234567890";
        for (int i = 0; i < letters.length(); i++) {
            for (boolean nested : new boolean[] {false, true}) {
                Key key = key(letters.substring(i, i + 1), digits.substring(i, i + 1), nested);
                GboardHideNumberHintsRuntime.afterSoftKeyBound(key.root);
                assertEquals(View.GONE, key.hint.getVisibility());
                assertEquals(View.VISIBLE, key.letter.getVisibility());
                assertEquals(letters.substring(i, i + 1), key.letter.getText().toString());
                GboardHideNumberHintsRuntime.afterSoftKeyBound(key.root);
                assertEquals(View.GONE, key.hint.getVisibility());
            }
        }
    }

    @Test
    public void offByDefault() {
        Key key = key("q", "1", false);
        GboardHideNumberHintsRuntime.afterSoftKeyBound(key.root);
        assertEquals(View.VISIBLE, key.hint.getVisibility());
    }

    @Test
    public void otherKeysStayUnchanged() {
        GboardHideNumberHintsSettings.writeEnabled(preferences, true);
        for (String[] labels : new String[][] {
                {"a", "@"}, {"a", "1"}, {"1", "!"}, {"1", "2"}, {"q", "2"}, {"\u0439", "1"}, {"", "1"}}) {
            Key key = key(labels[0], labels[1], false);
            GboardHideNumberHintsRuntime.afterSoftKeyBound(key.root);
            assertEquals(View.VISIBLE, key.hint.getVisibility());
            assertEquals(View.VISIBLE, key.letter.getVisibility());
        }
    }

    @Test
    public void multiKeyContainersAndUnexpectedReceiversAreIgnored() {
        GboardHideNumberHintsSettings.writeEnabled(preferences, true);
        FrameLayout row = new FrameLayout(context);
        Key q = key("q", "1", false);
        Key w = key("w", "2", false);
        row.addView(q.root);
        row.addView(w.root);
        GboardHideNumberHintsRuntime.afterSoftKeyBound(row);
        assertEquals(View.VISIBLE, q.hint.getVisibility());
        assertEquals(View.VISIBLE, w.hint.getVisibility());
        GboardHideNumberHintsRuntime.afterSoftKeyBound(null);
        GboardHideNumberHintsRuntime.afterSoftKeyBound(new Object());
        GboardHideNumberHintsRuntime.afterSoftKeyBound(new FrameLayout(context));
    }

    private Key key(String letter, String digit, boolean nested) {
        Key key = new Key();
        key.root = new FrameLayout(context);
        key.letter = new TextView(context);
        key.letter.setText(letter);
        key.hint = new TextView(context);
        key.hint.setText(digit);
        key.root.addView(key.letter);
        if (nested) {
            FrameLayout inner = new FrameLayout(context);
            inner.addView(key.hint);
            key.root.addView(inner);
        } else {
            key.root.addView(key.hint);
        }
        return key;
    }

    private static final class Key {
        FrameLayout root;
        TextView letter;
        TextView hint;
    }
}

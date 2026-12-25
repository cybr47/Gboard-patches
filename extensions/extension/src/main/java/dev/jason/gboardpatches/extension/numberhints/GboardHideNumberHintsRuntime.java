package dev.jason.gboardpatches.extension.numberhints;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Hides the small 1-0 label on English QWERTY top-row keys once Gboard has bound and drawn a key.
 *
 * <p>Works only on the labels actually on screen, so it depends on no obfuscated field name or
 * resource ID. The key's actions are never touched, which keeps long-press numbers working. Stock
 * Gboard sets the visibility of every label it draws, so recycled keys need no manual restore.
 */
public final class GboardHideNumberHintsRuntime {
    private static final String TOP_ROW = "qwertyuiop";
    private static final String DIGITS = "1234567890";

    private GboardHideNumberHintsRuntime() {
    }

    /** SoftKey bind exit point. Any failure leaves the stock key unchanged. */
    public static void afterSoftKeyBound(Object softKeyView) {
        try {
            if (!(softKeyView instanceof ViewGroup key)) return;
            Labels labels = new Labels();
            collect(key, labels);
            if (labels.ambiguous || labels.hint == null
                    || !isNumberHint(labels.letter, labels.digit)) return;
            if (!GboardPatchesSettings.readRuntimeSetting(key.getContext(),
                    GboardHideNumberHintsSettings::readEnabled, false)) return;
            labels.hint.setVisibility(View.GONE);
        } catch (Throwable ignored) {
            // A visual tweak must never interrupt input.
        }
    }

    /** True only for q/1 through p/0, in either case. */
    static boolean isNumberHint(char letter, char digit) {
        int column = TOP_ROW.indexOf(Character.toLowerCase(letter));
        return column >= 0 && DIGITS.charAt(column) == digit;
    }

    private static void collect(ViewGroup parent, Labels labels) {
        for (int index = 0; index < parent.getChildCount(); index++) {
            View child = parent.getChildAt(index);
            if (child == null || child.getVisibility() != View.VISIBLE) continue;
            if (child instanceof TextView label) {
                labels.add(label);
            } else if (child instanceof ViewGroup group) {
                collect(group, labels);
            }
        }
    }

    private static final class Labels {
        char letter;
        char digit;
        TextView hint;
        boolean ambiguous;

        void add(TextView view) {
            CharSequence text = view.getText();
            if (text == null || text.length() != 1) return;
            char value = text.charAt(0);
            if (DIGITS.indexOf(value) >= 0) {
                ambiguous |= hint != null;
                hint = view;
                digit = value;
            } else if (Character.isLetter(value)) {
                ambiguous |= letter != 0;
                letter = value;
            }
        }
    }
}

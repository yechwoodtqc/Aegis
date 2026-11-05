package com.beemdevelopment.aegis.helpers;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.google.android.material.color.MaterialColors;

/**
 * Makes every visible action reachable with a hardware D-pad and gives it a
 * consistent, high-contrast focus indicator.
 */
public final class FocusHelper {
    private static final int[] FOCUSED_STATE = new int[]{android.R.attr.state_focused};

    private FocusHelper() { }

    public static void applyToTree(View root) {
        if (root == null) {
            return;
        }
        applyToView(root);
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyToTree(group.getChildAt(i));
            }
        }
    }

    private static void applyToView(View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return;
        }

        // Text fields must be reachable with a physical D-pad as well. Keeping
        // them out of touch mode prevents the scroll container from retaining
        // focus instead of the first editable field on compact keypad devices.
        if (view instanceof EditText) {
            view.setFocusable(true);
            view.setFocusableInTouchMode(false);
        } else if (view.isClickable()) {
            view.setFocusable(true);
            view.setFocusableInTouchMode(false);
        }

        if (!view.isFocusable() || Boolean.TRUE.equals(view.getTag(com.beemdevelopment.aegis.R.id.aegis_focus_overlay_applied))) {
            return;
        }

        Context context = view.getContext();
        int color = MaterialColors.getColor(
                view, com.beemdevelopment.aegis.R.attr.colorPrimaryAlternative, Color.WHITE);
        float density = context.getResources().getDisplayMetrics().density;
        int stroke = Math.max(2, (int) (2.5f * density + 0.5f));
        int inset = Math.max(1, (int) (2 * density + 0.5f));

        GradientDrawable outline = new GradientDrawable();
        outline.setColor(Color.TRANSPARENT);
        outline.setCornerRadius(4 * density);
        outline.setStroke(stroke, color);

        GradientDrawable empty = new GradientDrawable();
        empty.setColor(Color.TRANSPARENT);

        StateListDrawable focusOverlay = new StateListDrawable();
        focusOverlay.addState(FOCUSED_STATE, inset(outline, inset));
        focusOverlay.addState(new int[0], inset(empty, inset));

        Drawable existingForeground = view.getForeground();
        if (existingForeground != null) {
            view.setForeground(new LayerDrawable(new Drawable[]{existingForeground, focusOverlay}));
        } else {
            view.setForeground(focusOverlay);
        }
        view.setTag(com.beemdevelopment.aegis.R.id.aegis_focus_overlay_applied, Boolean.TRUE);
    }

    private static Drawable inset(Drawable drawable, int amount) {
        return new android.graphics.drawable.InsetDrawable(
                drawable, amount, amount, amount, amount);
    }
}
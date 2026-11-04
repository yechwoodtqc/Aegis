package com.beemdevelopment.aegis.ui.dialogs;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.DialogFragment;

import com.beemdevelopment.aegis.R;
import com.beemdevelopment.aegis.helpers.FocusHelper;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.common.io.CharStreams;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Displays bundled, static documentation as native Android text.
 * This deliberately avoids embedding a browser/WebView in the application.
 */
public abstract class SimpleTextDialog extends DialogFragment {
    private final @StringRes int _title;

    protected SimpleWebViewDialog(@StringRes int title) {
        _title = title;
    }

    protected abstract String getContent(Context context);

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Context context = requireContext();
        int horizontalPadding = dp(18);
        int verticalPadding = dp(12);

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(false);
        TextView textView = new TextView(context);
        textView.setTextColor(MaterialColors.getColor(
                context, com.google.android.material.R.attr.colorOnSurface, getClass().getCanonicalName()));
        textView.setTextSize(14);
        textView.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);
        textView.setText(Html.fromHtml(getContent(context)));
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        scrollView.addView(textView, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return new MaterialAlertDialogBuilder(context)
                .setTitle(_title)
                .setView(scrollView)
                .setPositiveButton(android.R.string.ok, null)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            android.view.View decor = getDialog().getWindow().getDecorView();
            decor.post(() -> FocusHelper.applyToTree(decor));
        }
    }

    protected String getBackgroundColor() {
        int color = MaterialColors.getColor(
                requireContext(),
                com.google.android.material.R.attr.colorSurfaceContainerHigh,
                getClass().getCanonicalName()
        );
        return colorToCSS(color);
    }

    protected String getTextColor() {
        int color = MaterialColors.getColor(
                requireContext(),
                com.google.android.material.R.attr.colorOnSurface,
                getClass().getCanonicalName()
        );
        return colorToCSS(0xFFFFFF & color);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static String colorToCSS(int color) {
        return String.format(java.util.Locale.ROOT, "rgb(%d, %d, %d)",
                Color.red(color), Color.green(color), Color.blue(color));
    }

    protected static String readAssetAsString(Context context, String name) {
        try (InputStream inStream = context.getAssets().open(name);
             InputStreamReader reader = new InputStreamReader(inStream, StandardCharsets.UTF_8)) {
            return CharStreams.toString(reader);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
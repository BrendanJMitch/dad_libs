package com.brendan.dadlibs.ui;

import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.widget.TextView;

public final class FadeOutText {

    private FadeOutText() {}

    /**
     * Fades the text from opaque at the top to transparent at the bottom. The gradient is
     * rebuilt whenever the view's height changes, which matters for recycled list items.
     */
    public static void apply(TextView view) {
        view.addOnLayoutChangeListener((v, left, top, right, bottom,
                                        oldLeft, oldTop, oldRight, oldBottom) -> {
            int height = bottom - top;
            boolean heightChanged = height != oldBottom - oldTop;
            if (height <= 0 || (!heightChanged && view.getPaint().getShader() != null))
                return;
            view.getPaint().setShader(new LinearGradient(
                    0, 0, 0, height,
                    0xFF000000,   // fully opaque at top
                    0x00000000,   // fully transparent at bottom
                    Shader.TileMode.CLAMP));
            view.invalidate();
        });
    }
}

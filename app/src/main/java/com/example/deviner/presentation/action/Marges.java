package com.example.deviner.presentation.action;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/** Garde le contenu hors des barres système, de l'encoche et du clavier. */
final class Marges {
    private Marges() {
    }

    static void appliquer(Activity activity, View racine) {
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        ViewCompat.setOnApplyWindowInsetsListener(racine, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View vue, WindowInsetsCompat insets) {
                Insets m = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout()
                        | WindowInsetsCompat.Type.ime());
                vue.setPadding(m.left, m.top, m.right, m.bottom);
                return WindowInsetsCompat.CONSUMED;
            }
        });
    }
}

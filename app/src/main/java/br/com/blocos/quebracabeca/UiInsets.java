package br.com.blocos.quebracabeca;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class UiInsets {
    private UiInsets() { }

    public static void aplicar(View raiz) {
        final int esquerda = raiz.getPaddingLeft();
        final int topo = raiz.getPaddingTop();
        final int direita = raiz.getPaddingRight();
        final int baixo = raiz.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(raiz, (view, windowInsets) -> {
            Insets barras = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(esquerda + barras.left,
                    topo + barras.top,
                    direita + barras.right,
                    baixo + barras.bottom);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }
}

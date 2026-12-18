package io.github.facszero.yatris;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.DisplayCutout;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

/**
 * YATris para Android: una sola Activity que ejecuta el juego (assets/index.html) sin conexión.
 * El juego es el mismo archivo que la versión web, así que cualquier cambio en index.html
 * llega a la APK en la siguiente compilación.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF060818;

    // Botón Atrás: en juego pausa; en pausa continúa; al terminar vuelve al menú; en el menú sale.
    private static final String JS_BACK =
        "(function(){var ov=document.getElementById('ov'),m=document.getElementById('menu');" +
        "if(!ov||!m)return 'exit';" +
        "var esc=function(){window.dispatchEvent(new KeyboardEvent('keydown',{code:'Escape',key:'Escape'}));};" +
        "if(ov.classList.contains('hide')){esc();return 'ok';}" +
        "if(!m.hidden)return 'exit';" +
        "if(document.getElementById('msgT').textContent==='PAUSA'){esc();return 'ok';}" +
        "var b=[].slice.call(document.querySelectorAll('#msg button')).filter(function(x){return x.textContent==='MEN\u00da';})[0];" +
        "if(b){b.click();return 'ok';}return 'exit';})()";

    // Al salir de la app (llamada, cambio de app) se pausa la partida en curso.
    private static final String JS_PAUSE =
        "(function(){var ov=document.getElementById('ov');" +
        "if(ov&&ov.classList.contains('hide'))window.dispatchEvent(new KeyboardEvent('keydown',{code:'Escape',key:'Escape'}));})()";

    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        web = new WebView(this);
        web.setBackgroundColor(BG);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setLongClickable(false);
        web.setOnLongClickListener(v -> true);
        web.setHapticFeedbackEnabled(false);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // récords y preferencias (localStorage)
        s.setTextZoom(100);                    // ignora el tamaño de letra del sistema
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowContentAccess(false);
        s.setAllowFileAccess(false);           // los assets siguen accesibles

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;                   // nunca navega fuera del juego
            }
        });

        root.addView(web, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Evita que el juego quede debajo de la cámara frontal (notch)
        if (Build.VERSION.SDK_INT >= 28) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                DisplayCutout c = insets.getDisplayCutout();
                if (c != null) {
                    v.setPadding(c.getSafeInsetLeft(), c.getSafeInsetTop(), c.getSafeInsetRight(), c.getSafeInsetBottom());
                } else {
                    v.setPadding(0, 0, 0, 0);
                }
                return insets;
            });
        }

        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** Pantalla completa: oculta las barras del sistema; se muestran un momento deslizando desde el borde. */
    @SuppressWarnings("deprecation")
    private void immersive() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (web == null) {
            super.onBackPressed();
            return;
        }
        web.evaluateJavascript(JS_BACK, result -> {
            if (result == null || result.contains("exit")) finish();
        });
    }

    @Override
    protected void onPause() {
        if (web != null) {
            web.evaluateJavascript(JS_PAUSE, null);
            web.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
        immersive();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}

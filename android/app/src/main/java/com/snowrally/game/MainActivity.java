package com.snowrally.game;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Игра целиком лежит внутри приложения и показывается в WebView на весь экран. */
public class MainActivity extends Activity {
    private WebView web;

    // "Назад": в гонке — пауза или продолжить, в меню — на предыдущий экран, на главном — выход
    private static final String BACK =
        "(function(){try{" +
        "if(st==='play'||st==='pause'){$('pz').click();if(st==='pause'&&$('pause').style.display==='none')$('resume').click();return 1}" +
        "var s=menu.dataset.screen;" +
        "if(s==='room'){$('leave').click();return 1}" +
        "if(s!=='main'){$('back').click();return 1}" +
        "}catch(e){}return 0})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        web.setBackgroundColor(0xFF08121F);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // прогресс игрока
        s.setMediaPlaybackRequiresUserGesture(false); // звук
        s.setAllowFileAccess(true);
        s.setTextZoom(100);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true; // никуда из игры не уходим
            }
        });
        setContentView(web);
        web.loadUrl("file:///android_asset/game.html");
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    protected void onPause() {
        web.evaluateJavascript("try{pause(true);if(AC)AC.suspend()}catch(e){}", null);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        web.evaluateJavascript("try{if(AC)AC.resume()}catch(e){}", null);
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(BACK, done -> { if (!"1".equals(done)) finish(); });
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}

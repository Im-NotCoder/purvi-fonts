package com.purvi.fonts;

import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.*;

public class MainActivity extends Activity {
    private static final String SITE = "https://im-notcoder.github.io/purvi-fonts/";
    private static final String OFFLINE = "file:///android_asset/index.html";
    private WebView web;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(124, 58, 237));
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(15, 12, 27));
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadUrl(offline());
            }
            @Override public void onReceivedHttpError(WebView v, WebResourceRequest r, WebResourceResponse e) {
                if (r.isForMainFrame()) v.loadUrl(offline());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(r.getUrl().toString()))); }
                catch (ActivityNotFoundException ignored) { }
                return true;
            }
        });
        String page = getIntent().getStringExtra("page");
        web.loadUrl(page == null ? SITE : SITE + page + "/");
        setContentView(web);
    }

    private String offline() {
        String page = getIntent().getStringExtra("page");
        return page == null ? OFFLINE : OFFLINE + "#" + page;
    }

    @Override public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    @Override public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) web.evaluateJavascript("window.setup&&setup()", null);
    }

    private class Bridge {
        @JavascriptInterface public void enable() {
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
        }
        @JavascriptInterface public void pick() {
            runOnUiThread(() -> ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
        }
        @JavascriptInterface public boolean enabled() {
            InputMethodManager m = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            for (InputMethodInfo i : m.getEnabledInputMethodList())
                if (i.getPackageName().equals(getPackageName())) return true;
            return false;
        }
        @JavascriptInterface public boolean selected() {
            String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
            return id != null && id.startsWith(getPackageName() + "/");
        }
        @JavascriptInterface public void copy(String text) {
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("Purvi Fonts", text));
        }
    }
}

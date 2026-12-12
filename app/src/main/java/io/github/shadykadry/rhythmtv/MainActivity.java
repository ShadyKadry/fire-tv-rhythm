package io.github.shadykadry.rhythmtv;

import android.app.Activity;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Full-screen WebView showing the Shift Rhythm TV view.
 *
 * First start (or the remote's Menu button) shows a setup page bundled in the
 * app, where you enter the TV link from Shift Rhythm → Settings → Sync. Only
 * links to the Shift Rhythm site are accepted, and the WebView never leaves
 * that site, so this can't turn into a general browser.
 */
public class MainActivity extends Activity {

    static final String SITE = "https://shadykadry.github.io/shift-rhythm/";
    static final String DEFAULT_URL = SITE + "#/tv";
    private static final String SETUP_PAGE = "file:///android_asset/setup.html";
    private static final String PREFS = "rhythm-tv";
    private static final String KEY_URL = "url";

    private WebView web;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // A wall display: keep the screen on while the app is open.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true); // the app keeps its data in localStorage
        s.setAllowFileAccess(true);   // only for the bundled setup page
        s.setMediaPlaybackRequiresUserGesture(true);
        web.setWebViewClient(new Client());
        setContentView(web);

        String saved = prefs.getString(KEY_URL, null);
        web.loadUrl(saved != null ? saved : SETUP_PAGE);
    }

    /** Accepts only https links to the Shift Rhythm site. */
    static boolean isAllowed(String url) {
        return url != null && url.startsWith(SITE);
    }

    private class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            return handle(request.getUrl());
        }

        @SuppressWarnings("deprecation")
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return handle(Uri.parse(url));
        }

        /** True = blocked or handled here; false = let the WebView load it. */
        private boolean handle(Uri uri) {
            String url = uri.toString();
            // The setup page saves with rhythmtv://save?url=... or rhythmtv://default.
            if ("rhythmtv".equals(uri.getScheme())) {
                if (!SETUP_PAGE.equals(web.getUrl())) return true; // only the bundled page may save
                String target = "default".equals(uri.getHost()) ? DEFAULT_URL : uri.getQueryParameter("url");
                if (isAllowed(target)) {
                    prefs.edit().putString(KEY_URL, target).apply();
                    web.loadUrl(target);
                } else {
                    web.loadUrl("javascript:showError()");
                }
                return true;
            }
            return !isAllowed(url);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            web.loadUrl(SETUP_PAGE);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onPause() {
        web.onPause();
        super.onPause();
    }
}

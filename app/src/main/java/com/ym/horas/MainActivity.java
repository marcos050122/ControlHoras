package com.ym.horas;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedDispatcher;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Hosts the app (assets/index.html) in a full-screen WebView and gives the page a small
 * bridge (window.Android) for files, sharing, links, version info and the back button.
 */
public class MainActivity extends Activity {
    private static final int PICK_FILE = 7;
    private static final String REPO_URL = "https://github.com/marcos050122/ControlHoras";

    private WebView web;
    private FrameLayout root;
    private int lastKeyboard = -1;
    private ValueCallback<Uri[]> fileCallback;
    private int insetTop, insetBottom;

    @Override
    @SuppressWarnings("deprecation")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean night = isNight();

        web = new WebView(this);
        web.setBackgroundColor(night ? 0xFF0B1F1B : Color.WHITE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // the user's records live in local storage
        s.setAllowFileAccess(true);            // needed to load file:///android_asset
        s.setAllowContentAccess(false);
        s.setSupportZoom(false);
        s.setTextZoom(100);                    // layout is sized for the screen; keep it stable

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                Uri u = req.getUrl();
                if ("file".equals(u.getScheme())) return false;
                openExternal(u.toString());
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pushInsets();
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("*/*");
                try {
                    startActivityForResult(Intent.createChooser(i, null), PICK_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Bridge(), "Android");

        // Edge-to-edge: draw under the system bars and tell the page how much room they take.
        // The WebView lives in a container. When the keyboard opens, the container gets bottom
        // padding equal to the keyboard height, so the WebView itself becomes shorter and the
        // page can scroll the focused field into view. (Edge-to-edge apps don't get this
        // resize from the system, and padding on the WebView itself doesn't shrink the page.)
        root = new FrameLayout(this);
        root.setBackgroundColor(night ? 0xFF0B1F1B : Color.WHITE);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            int keyboard;
            if (Build.VERSION.SDK_INT >= 30) {
                Insets b = ins.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                keyboard = ins.getInsets(WindowInsets.Type.ime()).bottom;
                insetTop = b.top;
                insetBottom = keyboard > 0 ? 0 : b.bottom;
                v.setPadding(b.left, 0, b.right, keyboard);
            } else {
                int bottom = ins.getSystemWindowInsetBottom();
                int bars = ins.getStableInsetBottom();
                keyboard = bottom > bars ? bottom : 0;
                insetTop = ins.getSystemWindowInsetTop();
                insetBottom = keyboard > 0 ? 0 : bottom;
                v.setPadding(ins.getSystemWindowInsetLeft(), 0, ins.getSystemWindowInsetRight(), keyboard);
            }
            pushInsets();
            if (keyboard != lastKeyboard) {
                lastKeyboard = keyboard;
                if (keyboard > 0) web.postDelayed(() -> web.evaluateJavascript(
                        "window.revealField&&revealField()", null), 120);
            }
            return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : ins.consumeSystemWindowInsets();
        });

        setContentView(root);
        setupSystemBars(night);

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else web.loadUrl("file:///android_asset/index.html");

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
    }

    private boolean isNight() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Transparent bars; white status-bar icons over the green header, nav icons that match the theme. */
    @SuppressWarnings("deprecation")
    private void setupSystemBars(boolean night) {
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.setSystemBarsAppearance(night ? 0 : WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (!night) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    private void pushInsets() {
        if (web == null) return;
        float d = getResources().getDisplayMetrics().density;
        web.evaluateJavascript("window.setInsets&&setInsets(" + Math.round(insetTop / d) + ","
                + Math.round(insetBottom / d) + ")", null);
    }

    /** Back: the page closes whatever is open, returns to the month view, and confirms before exit. */
    private void handleBack() {
        web.evaluateJavascript("window.onAndroidBack ? onAndroidBack() : false", result -> {
            if (!"true".equals(result)) finish();
        });
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        handleBack();   // Android 12 and older
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE && fileCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) result = new Uri[]{data.getData()};
            fileCallback.onReceiveValue(result);
            fileCallback = null;
        }
    }

    private void openExternal(String url) {
        if (url == null || !url.startsWith(REPO_URL)) return;   // only this project's pages
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) {
        }
    }

    private Uri writeDownload(String name, String mime, byte[] data) throws Exception {
        ContentValues v = new ContentValues();
        v.put(MediaStore.Downloads.DISPLAY_NAME, clean(name));
        v.put(MediaStore.Downloads.MIME_TYPE, mime);
        v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        ContentResolver r = getContentResolver();
        Uri uri = r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (uri == null) throw new IllegalStateException("insert failed");
        try (OutputStream out = r.openOutputStream(uri)) {
            if (out == null) throw new IllegalStateException("no stream");
            out.write(data);
        }
        return uri;
    }

    private static String clean(String name) {
        return name == null ? "control-horas.json" : name.replaceAll("[^A-Za-z0-9._ -]", "_");
    }

    /** Functions the page calls through window.Android.* */
    class Bridge {
        @JavascriptInterface
        public String version() {
            try {
                return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            } catch (Exception e) {
                return "0.0.0";
            }
        }

        /** "github" (can self-update from GitHub Releases) or "play" (updates only through Google Play). */
        @JavascriptInterface
        public String channel() {
            return BuildConfig.FLAVOR;
        }

        @JavascriptInterface
        public boolean saveText(String text, String name) {
            try {
                writeDownload(name, "application/json", text.getBytes(StandardCharsets.UTF_8));
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        /** Saves the backup to Downloads and opens the share sheet with that file. */
        @JavascriptInterface
        public void shareFile(String text, String name) {
            runOnUiThread(() -> {
                try {
                    Uri uri = writeDownload(name, "application/json", text.getBytes(StandardCharsets.UTF_8));
                    Intent i = new Intent(Intent.ACTION_SEND);
                    i.setType("application/json");
                    i.putExtra(Intent.EXTRA_STREAM, uri);
                    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(i, getString(R.string.share_backup)));
                } catch (Exception e) {
                    share(text);
                }
            });
        }

        @JavascriptInterface
        public void share(String text) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain");
                i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(i, getString(R.string.share_report)));
            });
        }

        /** Opens this project's pages (privacy policy, source, update download) in the browser. */
        @JavascriptInterface
        public void openUrl(String url) {
            runOnUiThread(() -> openExternal(url));
        }
    }
}

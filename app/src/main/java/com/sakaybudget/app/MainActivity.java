package com.sakaybudget.app;

import android.Manifest;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;

import androidx.core.content.FileProvider;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewFeature;

public class MainActivity extends Activity {

    private static final String HOST = "appassets.androidplatform.net";
    private static final int VOICE_REQ = 91;
    private WebView web;
    private FrameLayout root;
    private String pendingPage;   // a tab to open once the page has loaded (from a reminder or the widget)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pendingPage = getIntent().getStringExtra("page");

        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);

        // Keep the page out from under the status bar, navigation bar and keyboard on every Android version.
        root = new FrameLayout(this);
        root.setBackgroundColor(getColor(R.color.window_bg));
        root.addView(web, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
                return insets;
            }
        });
        setContentView(root);

        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);      // keeps your budget and history on the device
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            // The app has its own dark themes, so stop WebView from darkening twice.
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, false);
        }
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);

        // Serves app/src/main/assets over https://appassets.androidplatform.net/assets/
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                openPendingPage();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (HOST.equals(uri.getHost())) return false;
                startActivity(new Intent(Intent.ACTION_VIEW, uri)); // open outside links in the browser
                return true;
            }
        });

        web.addJavascriptInterface(new Bridge(), "Android");

        if (savedInstanceState == null) {
            web.loadUrl("https://" + HOST + "/assets/index.html");
        } else {
            web.restoreState(savedInstanceState);
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQ && resultCode == RESULT_OK && data != null) {
            ArrayList<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (words != null && !words.isEmpty()) {
                web.evaluateJavascript("window.sbVoice&&window.sbVoice(" + JSONObject.quote(words.get(0)) + ")", null);
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        pendingPage = intent.getStringExtra("page");
        openPendingPage();
    }

    /** Opens the tab named by a notification or widget tap, such as "plan" or "dashboard". */
    private void openPendingPage() {
        if (pendingPage == null || web == null) return;
        String page = pendingPage.replaceAll("[^a-z]", "");
        pendingPage = null;
        if (page.isEmpty()) return;
        web.evaluateJavascript("window.sbGo&&window.sbGo('" + page + "')", null);
    }

    /** Lets the page colour the bars, set reminders, share text and feed the home-screen widget. */
    private class Bridge {
        @JavascriptInterface
        public boolean hasNative() {
            return true;
        }

        @JavascriptInterface
        public void setReminder(boolean on, int hour, int minute, String title, String body) {
            Reminders.save(getApplicationContext(), on, hour, minute, title, body);
        }

        @JavascriptInterface
        public void requestNotifications() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (Build.VERSION.SDK_INT >= 33
                            && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 77);
                    }
                }
            });
        }

        @JavascriptInterface
        public void share(final String text) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType("text/plain");
                    send.putExtra(Intent.EXTRA_TEXT, text);
                    startActivity(Intent.createChooser(send, "SakayBudget"));
                }
            });
        }

        /** Opens the phone's speech recogniser and sends the words back to the page. */
        @JavascriptInterface
        public void startVoice(final String lang) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang);
                    intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
                    try {
                        MainActivity.this.startActivityForResult(intent, VOICE_REQ);
                    } catch (ActivityNotFoundException e) {
                        web.evaluateJavascript("window.sbVoiceErr&&window.sbVoiceErr()", null);
                    }
                }
            });
        }

        /** Shares a picture card (a base64 PNG) through the system share sheet. */
        @JavascriptInterface
        public void shareImage(final String base64) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                        File dir = new File(getCacheDir(), "shared");
                        dir.mkdirs();
                        File file = new File(dir, "sakaybudget.png");
                        FileOutputStream out = new FileOutputStream(file);
                        out.write(bytes);
                        out.close();
                        Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fileprovider", file);
                        Intent send = new Intent(Intent.ACTION_SEND);
                        send.setType("image/png");
                        send.putExtra(Intent.EXTRA_STREAM, uri);
                        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(Intent.createChooser(send, "SakayBudget"));
                    } catch (Exception ignored) {
                        // sharing is best effort
                    }
                }
            });
        }

        /** Switches the launcher icon: sunny, night, paper, teal or sunset. */
        @JavascriptInterface
        public void setIcon(String name) {
            String[] names = {"Sunny", "Night", "Paper", "Teal", "Sunset"};
            String want = "Sunny";
            if (name != null && name.length() > 1) {
                String cap = name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
                for (String n : names) {
                    if (n.equals(cap)) want = cap;
                }
            }
            PackageManager pm = getPackageManager();
            // enable the new entry first so the app never has zero launcher icons
            pm.setComponentEnabledSetting(new ComponentName(getPackageName(), getPackageName() + ".Icon" + want),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            for (String n : names) {
                if (!n.equals(want)) {
                    pm.setComponentEnabledSetting(new ComponentName(getPackageName(), getPackageName() + ".Icon" + n),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
                }
            }
        }

        @JavascriptInterface
        public boolean widgetsSupported() {
            return AppWidgetManager.getInstance(getApplicationContext()).isRequestPinAppWidgetSupported();
        }

        /** Asks the launcher to pin a SakayBudget widget to the home screen ("left" or "week"). */
        @JavascriptInterface
        public void pinWidget(final String kind) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    AppWidgetManager manager = AppWidgetManager.getInstance(getApplicationContext());
                    if (manager.isRequestPinAppWidgetSupported()) {
                        Class<?> type = "week".equals(kind) ? SakayWeekWidget.class : SakayWidget.class;
                        manager.requestPinAppWidget(new ComponentName(MainActivity.this, type), null, null);
                    }
                }
            });
        }

        @JavascriptInterface
        public void setWidgetData(String json) {
            Widgets.save(getApplicationContext(), json);
        }

        @JavascriptInterface
        public void setBars(final String hex, final boolean darkIcons) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        int color = Color.parseColor(hex);
                        Window w = getWindow();
                        w.setStatusBarColor(color);
                        w.setNavigationBarColor(color);
                        root.setBackgroundColor(color);
                        View d = w.getDecorView();
                        int flags = d.getSystemUiVisibility();
                        int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                        d.setSystemUiVisibility(darkIcons ? (flags | light) : (flags & ~light));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            });
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        web.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();   // the page keeps a history entry per tab
        } else {
            super.onBackPressed();
        }
    }
}

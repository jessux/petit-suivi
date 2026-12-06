package fr.bebe.suivi;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
  WebView w;
  String pending; // widget action waiting for the page to load

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true); // localStorage = all the data
    w.setWebChromeClient(new WebChromeClient()); // without it, confirm() silently returns false
    w.setWebViewClient(new WebViewClient() {
      @Override public void onPageFinished(WebView v, String url) { run(); }
    });
    w.addJavascriptInterface(new Object() {
      @JavascriptInterface public void widget(String a, String b, double start) { Widget.refresh(MainActivity.this, a, b, (long) start); }
    }, "Android");
    w.setBackgroundColor(0);
    pending = js(getIntent());
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
    Updater.check(this);
  }

  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i);
    if (Updater.STATUS.equals(i.getAction())) { Updater.onStatus(this, i); return; }
    pending = js(i); run();
  }

  void run() { if (pending != null) { w.evaluateJavascript("closeSheet(); day = sod(Date.now()); render(); " + pending, null); pending = null; } }

  static String js(Intent i) {
    String a = i.getAction();
    if ("feedG".equals(a)) return "start('feed','G')";
    if ("feedD".equals(a)) return "start('feed','D')";
    if ("bottle".equals(a)) return "bottle()";
    if ("change".equals(a)) return "change()";
    if ("sleep".equals(a)) return "start('sleep')";
    return null;
  }

  // Back closes an open sheet first, otherwise leaves the app.
  @Override public void onBackPressed() {
    w.evaluateJavascript("closeSheet()", new android.webkit.ValueCallback<String>() {
      public void onReceiveValue(String v) { if (!"true".equals(v)) finish(); }
    });
  }
}
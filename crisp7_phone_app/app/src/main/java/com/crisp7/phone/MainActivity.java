package com.crisp7.phone;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;

/** Read-only Crisp7 phone view in a WebView.  Only the saved terminal address is stored; the password is typed on the page. */
public class MainActivity extends Activity {
    private WebView web;
    private SharedPreferences prefs;
    private boolean failed = false;
    private boolean asking = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("crisp7", MODE_PRIVATE);
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setBackgroundColor(0xFF000000);
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageStarted(WebView v, String u, Bitmap f) { failed = false; }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) { failed = true; offline(); }
            }
        });
        if (b != null) web.restoreState(b);
        String a = prefs.getString("addr", "");
        if (a.isEmpty()) ask(false);
        else if (b == null) web.loadUrl(url(a));
    }

    private static String url(String addr) {
        String a = addr.trim();
        if (a.startsWith("http://") || a.startsWith("https://")) { /* keep as typed */ }
        else a = "http://" + a;
        while (a.endsWith("/")) a = a.substring(0, a.length() - 1);
        if (!a.endsWith("/m")) a = a + "/m";
        return a;
    }

    private void ask(final boolean cancellable) {
        if (asking) return;
        asking = true;
        final EditText t = new EditText(this);
        t.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        t.setHint("100.x.y.z:8767");
        t.setText(prefs.getString("addr", ""));
        AlertDialog.Builder d = new AlertDialog.Builder(this)
            .setTitle("Terminal address")
            .setMessage("Your PC's Tailscale address and the phone-view port, e.g. 100.88.12.5:8767. Tailscale must be on.")
            .setView(t)
            .setCancelable(cancellable)
            .setPositiveButton("Save", (x, w) -> {
                asking = false;
                String v = t.getText().toString().trim();
                if (!v.isEmpty()) { prefs.edit().putString("addr", v).apply(); web.loadUrl(url(v)); }
                else ask(cancellable);
            })
            .setOnDismissListener(x -> asking = false);
        if (cancellable) d.setNegativeButton("Cancel", null);
        d.show();
    }

    private void offline() {
        if (asking || isFinishing()) return;
        asking = true;
        new AlertDialog.Builder(this)
            .setTitle("Cannot reach the terminal")
            .setMessage("Check that Tailscale is on (phone and PC), the terminal is running on the PC and Phone view is switched on.")
            .setPositiveButton("Retry", (x, w) -> { asking = false; web.loadUrl(url(prefs.getString("addr", ""))); })
            .setNegativeButton("Change address", (x, w) -> { asking = false; ask(true); })
            .setOnDismissListener(x -> asking = false)
            .show();
    }

    @Override public boolean onCreateOptionsMenu(Menu m) { getMenuInflater().inflate(R.menu.main, m); return true; }

    @Override public boolean onOptionsItemSelected(MenuItem i) {
        if (i.getItemId() == R.id.m_reload) { web.reload(); return true; }
        if (i.getItemId() == R.id.m_addr) { ask(true); return true; }
        return super.onOptionsItemSelected(i);
    }

    @Override public void onBackPressed() { if (web.canGoBack() && !failed) web.goBack(); else super.onBackPressed(); }

    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }
}

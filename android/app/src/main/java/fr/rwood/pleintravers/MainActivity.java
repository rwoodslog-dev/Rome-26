package fr.rwood.pleintravers;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

/** Plein travers : le jeu (dossier assets/www) dans une page plein écran, avec les capteurs du téléphone. */
public class MainActivity extends Activity implements SensorEventListener {
    // Adresse interne en https : obligatoire pour que la page ait droit au gyroscope et à la sauvegarde.
    private static final String HOTE = "plein-travers.invalid";
    private WebView web;
    private SensorManager capteurs;
    private Sensor gravite;
    private long dernier;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        web = new WebView(this);
        web.setBackgroundColor(getResources().getColor(R.color.fond, getTheme()));
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100);
        web.addJavascriptInterface(new Pont(), "PTapk");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (!HOTE.equals(u.getHost())) return null;
                String f = u.getPath();
                if (f == null || f.equals("/")) f = "/index.html";
                try {
                    return new WebResourceResponse(type(f), f.endsWith(".html") || f.endsWith(".js") || f.endsWith(".json") ? "utf-8" : null,
                            getAssets().open("www" + f));
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", null, new ByteArrayInputStream(new byte[0]));
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (HOTE.equals(r.getUrl().getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                } catch (Exception ignore) { }
                return true;
            }
        });
        capteurs = (SensorManager) getSystemService(SENSOR_SERVICE);
        gravite = capteurs.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (gravite == null) gravite = capteurs.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        web.loadUrl("https://" + HOTE + "/index.html");
    }

    private static String type(String f) {
        String e = f.substring(f.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        switch (e) {
            case "html": return "text/html";
            case "js": return "text/javascript";
            case "json": return "application/json";
            case "webp": return "image/webp";
            case "jpg": return "image/jpeg";
            case "png": return "image/png";
            case "mp3": return "audio/mpeg";
            default: return "application/octet-stream";
        }
    }

    /** Appelé par la page : bloque la rotation de l'écran pendant la course, pour pouvoir pencher le téléphone. */
    private class Pont {
        @JavascriptInterface
        public void verrou(final boolean course) {
            runOnUiThread(() -> setRequestedOrientation(course
                    ? ActivityInfo.SCREEN_ORIENTATION_LOCKED : ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR));
        }
    }

    /** Capteur natif : sert de secours, la page l'ignore quand elle reçoit déjà l'orientation. */
    @Override
    public void onSensorChanged(SensorEvent e) {
        long t = System.currentTimeMillis();
        if (web == null || t - dernier < 25) return;
        dernier = t;
        web.evaluateJavascript(String.format(Locale.US,
                "window.PT&&PT.onAcc({accelerationIncludingGravity:{x:%.3f,y:%.3f,z:%.3f}})",
                e.values[0], e.values[1], e.values[2]), null);
    }

    @Override
    public void onAccuracyChanged(Sensor s, int p) { }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        if (gravite != null) capteurs.registerListener(this, gravite, SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        capteurs.unregisterListener(this);
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        web = null;
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean actif) {
        super.onWindowFocusChanged(actif);
        if (actif) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    /** Retour : met la course en pause ; dans le menu, quitte le jeu. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.PTretour&&PTretour())", r -> { if (!"true".equals(r)) finish(); });
    }
}

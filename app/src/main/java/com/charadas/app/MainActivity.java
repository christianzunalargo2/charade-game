package com.charadas.app;

import android.app.Activity;
import android.content.res.AssetManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Muestra la pantalla del juego (assets/index.html) y le entrega los archivos de categorías. */
public class MainActivity extends Activity implements SensorEventListener {

    private WebView web;
    private SensorManager sensores;
    private Sensor gravedad;
    private boolean escuchando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        // Tamaño fijo: sin zoom y sin depender del tamaño de letra o de pantalla del sistema.
        web.getSettings().setSupportZoom(false);
        web.getSettings().setBuiltInZoomControls(false);
        web.getSettings().setUseWideViewPort(true);
        web.getSettings().setLoadWithOverviewMode(true);
        web.getSettings().setTextZoom(100);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Puente(), "Android");
        setContentView(web);
        sensores = getSystemService(SensorManager.class);
        gravedad = sensores.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (gravedad == null) gravedad = sensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        web.loadUrl("file:///android_asset/index.html");
    }

    /** Pantalla completa; las barras del sistema aparecen un momento al deslizar desde el borde. */
    @Override
    public void onWindowFocusChanged(boolean conFoco) {
        super.onWindowFocusChanged(conFoco);
        if (!conFoco) return;
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensores.unregisterListener(this);
        web.evaluateJavascript("pausar()", null);
        web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        web.evaluateJavascript("window.reanudar && reanudar()", null);
        if (escuchando) escuchar();
    }

    private void escuchar() {
        sensores.unregisterListener(this);
        sensores.registerListener(this, gravedad, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        web.evaluateJavascript("inclinar(" + e.values[2] + ")", null);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int precision) { }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    /** Atrás vuelve al inicio del juego; si ya está ahí, sale de la app. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("atras()", manejado -> {
            if (!"true".equals(manejado)) finish();
        });
    }

    private class Puente {
        /** Enciende el sensor solo mientras hay un turno en marcha. */
        @JavascriptInterface
        public void escucharInclinacion(boolean activa) {
            runOnUiThread(() -> {
                escuchando = activa;
                if (activa) escuchar(); else sensores.unregisterListener(MainActivity.this);
            });
        }

        /** Devuelve [{archivo, texto}] con cada .txt, incluidos los de subcarpetas; no hay ninguna lista fija. */
        @JavascriptInterface
        public String categorias() throws IOException, JSONException {
            JSONArray lista = new JSONArray();
            recorrer("", lista);
            return lista.toString();
        }

        private void recorrer(String carpeta, JSONArray lista) throws IOException, JSONException {
            AssetManager assets = getAssets();
            for (String nombre : assets.list(carpeta)) {
                String ruta = carpeta.isEmpty() ? nombre : carpeta + "/" + nombre;
                if (!nombre.endsWith(".txt")) {
                    if (!nombre.contains(".")) recorrer(ruta, lista);
                    continue;
                }
                try (InputStream in = assets.open(ruta)) {
                    lista.put(new JSONObject().put("archivo", ruta).put("texto", leer(in)));
                }
            }
        }

        private String leer(InputStream in) throws IOException {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}

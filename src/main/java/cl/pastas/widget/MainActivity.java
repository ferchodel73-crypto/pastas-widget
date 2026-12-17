package cl.pastas.widget;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.time.LocalDate;

public class MainActivity extends Activity {
    private float den;
    private Tarjeta tarjeta;
    private TextView sellar, recordatorio;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        den = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(Arte.AZUL);
        getWindow().setNavigationBarColor(Arte.AZUL);
        int pw = getIntent().getIntExtra("pruebaAncho", 0), ph = getIntent().getIntExtra("pruebaAlto", 0);
        if (pw > 0 && ph > 0) { // solo para las capturas automaticas de cada tamano
            FrameLayout f = new FrameLayout(this);
            f.setBackgroundColor(0xFFB9C4DC);
            f.addView(PastasWidget.vista(this, pw, ph).apply(this, f), new FrameLayout.LayoutParams(px(pw), px(ph), Gravity.CENTER));
            setContentView(f);
            return;
        }
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(px(20), px(24), px(20), px(24));
        tarjeta = new Tarjeta();
        l.addView(tarjeta, new LinearLayout.LayoutParams(-1, px(330)));
        sellar = boton(l, R.drawable.boton, v -> {
            Datos d = new Datos(this);
            d.poner(d.hoy, !d.tomada());
            cambio();
        });
        boton(l, R.drawable.boton2, v -> {
            try { startActivity(PastasWidget.whatsapp(new Datos(this))); }
            catch (Exception e) { Toast.makeText(this, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show(); }
        }).setText("WhatsApp");
        recordatorio = boton(l, R.drawable.boton2, v -> elegirRecordatorio());
        boton(l, R.drawable.boton2, v -> ponerWidget()).setText("agregar el widget");
        TextView t = new TextView(this);
        t.setText("Para corregir un día pasado, tócalo en el calendario.");
        t.setTextColor(Arte.GRIS); t.setTextSize(14); t.setGravity(Gravity.CENTER); t.setPadding(0, px(18), 0, 0);
        l.addView(t);
        ScrollView s = new ScrollView(this);
        s.setBackgroundColor(Arte.AZUL);
        s.addView(l);
        setContentView(s);
    }

    @Override protected void onResume() { super.onResume(); if (tarjeta != null) cambio(); }

    private int px(float dp) { return Math.round(dp * den); }

    private TextView boton(LinearLayout l, int fondo, View.OnClickListener f) {
        TextView t = new TextView(this);
        t.setBackgroundResource(fondo);
        t.setTextColor(Arte.AZUL); t.setTextSize(17); t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        t.setOnClickListener(f);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, px(52));
        p.topMargin = px(12);
        l.addView(t, p);
        return t;
    }

    private void cambio() {
        Datos d = new Datos(this);
        sellar.setText(d.tomada() ? "deshacer" : "sellar hoy");
        recordatorio.setText(d.hora() < 0 ? "poner recordatorio" : "recordatorio: " + Datos.hhmm(d.hora()));
        tarjeta.setContentDescription(d.resumen());
        tarjeta.invalidate();
        Acciones.listo(this);
    }

    private void elegirRecordatorio() {
        Datos d = new Datos(this);
        if (d.hora() < 0) { elegirHora(20 * 60); return; }
        new AlertDialog.Builder(this).setTitle("recordatorio: " + Datos.hhmm(d.hora()))
            .setItems(new String[]{"cambiar la hora", "apagar"}, (x, i) -> {
                if (i == 0) elegirHora(d.hora()); else { d.hora(-1); cambio(); }
            }).show();
    }

    private void elegirHora(int m) {
        new TimePickerDialog(this, (v, h, min) -> {
            new Datos(this).hora(h * 60 + min);
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            cambio();
        }, m / 60, m % 60, false).show();
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        if (g.length > 0 && g[0] != PackageManager.PERMISSION_GRANTED)
            Toast.makeText(this, "Sin permiso de notificaciones no puedo avisarte. Actívalo en Ajustes > Apps > Pastas.", Toast.LENGTH_LONG).show();
    }

    private void ponerWidget() {
        AppWidgetManager m = getSystemService(AppWidgetManager.class);
        if (!m.isRequestPinAppWidgetSupported() || !m.requestPinAppWidget(new ComponentName(this, PastasWidget.class), null, null))
            Toast.makeText(this, "Mantén apretada la pantalla de inicio y elige Widgets > Pastas.", Toast.LENGTH_LONG).show();
    }

    private void tocar(int n) {
        Datos d = new Datos(this);
        LocalDate f = d.hoy.withDayOfMonth(n);
        if (!f.isBefore(d.hoy)) return;
        boolean si = d.tiene(f);
        new AlertDialog.Builder(this).setTitle(Datos.DIAS[f.getDayOfWeek().getValue() - 1] + " " + n + " de " + d.mes())
            .setMessage(si ? "¿Quitar el sello de este día?" : "¿Marcar las pastas de este día como tomadas?")
            .setPositiveButton(si ? "quitar" : "marcar", (x, i) -> { d.poner(f, !si); cambio(); })
            .setNegativeButton("cancelar", null).show();
    }

    private final class Tarjeta extends View {
        Tarjeta() {
            super(MainActivity.this);
            setOnTouchListener((v, e) -> {
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    int n = Arte.mesGrande(new Datos(MainActivity.this), getWidth() / den, getHeight() / den).dia(e.getX() / den, e.getY() / den);
                    if (n > 0) tocar(n);
                }
                return true;
            });
        }
        @Override protected void onDraw(Canvas c) {
            c.scale(den, den);
            Arte.grande(MainActivity.this, c, new Datos(MainActivity.this), getWidth() / den, getHeight() / den);
        }
    }
}

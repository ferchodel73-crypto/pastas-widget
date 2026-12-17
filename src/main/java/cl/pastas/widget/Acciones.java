package cl.pastas.widget;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Sellar, deshacer, recordatorio diario y cambio de dia. */
public class Acciones extends BroadcastReceiver {
    static final String SELLAR = "cl.pastas.SELLAR", DESHACER = "cl.pastas.DESHACER", RECORDAR = "cl.pastas.RECORDAR", MEDIANOCHE = "cl.pastas.MEDIANOCHE";

    @Override public void onReceive(Context c, Intent i) {
        String a = i.getAction() == null ? "" : i.getAction();
        Datos d = new Datos(c);
        if (a.equals(SELLAR)) d.poner(d.hoy, true);
        // Si el widget quedo del dia anterior, "deshacer" no toca nada: solo se actualiza.
        else if (a.equals(DESHACER) && d.hoy.toString().equals(i.getStringExtra("dia"))) d.poner(d.hoy, false);
        else if (a.equals(RECORDAR) && d.hora() >= 0 && !d.tomada()) avisar(c, d);
        listo(c);
    }

    /** Despues de cualquier cambio: widget, alarmas y notificacion al dia. */
    static void listo(Context c) {
        if (new Datos(c).tomada()) c.getSystemService(NotificationManager.class).cancel(1);
        PastasWidget.refrescar(c);
        programar(c);
    }

    static PendingIntent accion(Context c, String a, Datos d) {
        Intent i = new Intent(c, Acciones.class).setAction(a).putExtra("dia", d.hoy.toString());
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void programar(Context c) {
        Datos d = new Datos(c);
        ZoneId z = ZoneId.systemDefault();
        alarma(c, AlarmManager.RTC, d.hoy.plusDays(1).atStartOfDay(z).plusSeconds(2), accion(c, MEDIANOCHE, d));
        PendingIntent r = accion(c, RECORDAR, d);
        if (d.hora() < 0) { c.getSystemService(AlarmManager.class).cancel(r); return; }
        ZonedDateTime t = d.hoy.atTime(d.hora() / 60, d.hora() % 60).atZone(z);
        if (d.tomada() || !t.isAfter(ZonedDateTime.now(z))) t = d.hoy.plusDays(1).atTime(d.hora() / 60, d.hora() % 60).atZone(z);
        alarma(c, AlarmManager.RTC_WAKEUP, t, r);
    }

    private static void alarma(Context c, int tipo, ZonedDateTime t, PendingIntent p) {
        AlarmManager m = c.getSystemService(AlarmManager.class);
        long ms = t.toInstant().toEpochMilli();
        if (Build.VERSION.SDK_INT < 31 || m.canScheduleExactAlarms()) m.setExactAndAllowWhileIdle(tipo, ms, p);
        else m.setAndAllowWhileIdle(tipo, ms, p);
    }

    static void avisar(Context c, Datos d) {
        NotificationManager n = c.getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("pastas", "Recordatorio de las pastas", NotificationManager.IMPORTANCE_HIGH));
        n.notify(1, new Notification.Builder(c, "pastas")
            .setSmallIcon(R.drawable.pasta).setColor(0xFF2A3F8C)
            .setContentTitle("¿ya te tomaste las pastas?").setContentText(d.detalle())
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .setContentIntent(PastasWidget.abrir(c)).setAutoCancel(true)
            .addAction(new Notification.Action.Builder(null, "ya me las tomé", accion(c, SELLAR, d)).build())
            .build());
    }
}

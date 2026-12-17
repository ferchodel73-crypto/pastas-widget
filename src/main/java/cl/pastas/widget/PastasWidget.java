package cl.pastas.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.widget.RemoteViews;

public class PastasWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) pintar(c, m, id);
        Acciones.programar(c);
    }

    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) { pintar(c, m, id); }

    static void refrescar(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, PastasWidget.class))) pintar(c, m, id);
    }

    private static void pintar(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        boolean acostado = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int w = o.getInt(acostado ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int h = o.getInt(acostado ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        m.updateAppWidget(id, vista(c, w > 0 ? w : 330, h > 0 ? h : 350));
    }

    static RemoteViews vista(Context c, int w, int h) {
        Datos d = new Datos(c);
        RemoteViews v;
        if (w >= 220 && h >= 230) {
            v = new RemoteViews(c.getPackageName(), R.layout.grande);
            v.setImageViewBitmap(R.id.arte, Arte.imagen(c, d, 0, w - 32, h - 32 - 52));
            v.setOnClickPendingIntent(R.id.whatsapp, PendingIntent.getActivity(c, 2, whatsapp(d), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        } else if (w >= 220) {
            v = new RemoteViews(c.getPackageName(), R.layout.medio);
            float util = w - 28 - 12;
            v.setImageViewBitmap(R.id.arte, Arte.imagen(c, d, 1, util * 44 / 96, h - 28 - 42));
            v.setImageViewBitmap(R.id.calendario, Arte.imagen(c, d, 2, util * 52 / 96, h - 28));
            v.setOnClickPendingIntent(R.id.calendario, abrir(c));
        } else {
            v = new RemoteViews(c.getPackageName(), R.layout.chico);
            v.setImageViewBitmap(R.id.arte, Arte.imagen(c, d, 3, w - 24, h - 24 - 42));
        }
        v.setContentDescription(R.id.arte, d.resumen());
        v.setOnClickPendingIntent(R.id.arte, abrir(c));
        v.setTextViewText(R.id.sellar, d.tomada() ? "deshacer" : "sellar hoy");
        v.setOnClickPendingIntent(R.id.sellar, Acciones.accion(c, d.tomada() ? Acciones.DESHACER : Acciones.SELLAR, d));
        return v;
    }

    static PendingIntent abrir(Context c) {
        return PendingIntent.getActivity(c, 1, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static Intent whatsapp(Datos d) {
        String t = d.tomada() ? "hola amorcito \uD83D\uDC97 ya me tomé las pastas hoy \uD83D\uDC8A" : "hola amorcito \uD83D\uDC97 todavía me faltan las pastas de hoy \uD83D\uDC8A";
        return new Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=" + Uri.encode(t))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}

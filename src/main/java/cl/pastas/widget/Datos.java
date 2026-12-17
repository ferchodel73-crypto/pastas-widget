package cl.pastas.widget;

import android.content.Context;
import android.content.SharedPreferences;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/** Los sellos guardados en el telefono y las cuentas de la tarjeta. */
final class Datos {
    static final int POR_CAFE = 7;
    static final String[] MESES = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"};
    static final String[] DIAS = {"lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"};

    final SharedPreferences p;
    final Set<String> sellos;
    final LocalDate hoy = LocalDate.now();
    LocalDate inicio;

    Datos(Context c) {
        p = c.getSharedPreferences("pastas", Context.MODE_PRIVATE);
        sellos = new HashSet<>(p.getStringSet("sellos", new HashSet<>()));
        String i = p.getString("inicio", null);
        inicio = i == null ? hoy : LocalDate.parse(i);
        if (i == null) p.edit().putString("inicio", hoy.toString()).commit();
    }

    void poner(LocalDate d, boolean si) {
        if (si) sellos.add(d.toString()); else sellos.remove(d.toString());
        if (si && d.isBefore(inicio)) inicio = d;
        p.edit().putStringSet("sellos", new HashSet<>(sellos)).putString("inicio", inicio.toString()).commit();
    }

    boolean tiene(LocalDate d) { return sellos.contains(d.toString()); }
    boolean tomada() { return tiene(hoy); }
    boolean llena() { return tomada() && sellos.size() % POR_CAFE == 0; }
    int enTarjeta() { return llena() ? POR_CAFE : sellos.size() % POR_CAFE; }
    int cafes() { return sellos.size() / POR_CAFE; }
    int diasMes() { return hoy.lengthOfMonth(); } // 28, 29, 30 o 31
    int delMes() {
        int n = 0;
        for (int i = 1; i <= diasMes(); i++) if (tiene(hoy.withDayOfMonth(i))) n++;
        return n;
    }
    /** Minuto del dia del recordatorio, o -1 si esta apagado. */
    int hora() { return p.getInt("hora", -1); }
    void hora(int m) { p.edit().putInt("hora", m).commit(); }

    String fecha() { return DIAS[hoy.getDayOfWeek().getValue() - 1] + " " + hoy.getDayOfMonth() + " de " + mes(); }
    String mes() { return MESES[hoy.getMonthValue() - 1]; }
    String titulo() { return tomada() ? "¡pastas tomadas!" : "¿te tomaste las pastas?"; }
    String detalle() {
        if (llena()) return "¡te ganaste un cafecito!";
        int f = POR_CAFE - enTarjeta();
        return (f == 1 ? "falta 1 sello" : "faltan " + f + " sellos") + " para el cafecito";
    }
    String resumen() { return titulo() + " " + fecha() + ". " + mes() + ": " + delMes() + " de " + diasMes() + " días. " + detalle(); }
    static String hhmm(int m) {
        int h = m / 60, h12 = h % 12 == 0 ? 12 : h % 12;
        return h12 + ":" + (m % 60 < 10 ? "0" : "") + m % 60 + (h < 12 ? " a. m." : " p. m.");
    }
}

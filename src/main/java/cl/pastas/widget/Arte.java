package cl.pastas.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import java.time.LocalDate;

/** Todo el dibujo: yorkshire, pastillas, taza y calendario. Las medidas estan en dp. */
final class Arte {
    static final int AZUL = 0xFF16235C, AZUL2 = 0xFF2A3F8C, BLANCO = 0xFFFFFFFF, CELESTE = 0xFF8DBBFF, GRIS = 0xFFA9B8E8, TENUE = 0xFF7C8FD0, CAFE = 0xFFF6CD8B;

    // Mitad izquierda del yorkshire; la otra mitad es el espejo.
    static final String[] H = {
        ".......L..TL",
        "........LTLL",
        ".S.......LLT",
        ".SS.....RRLL",
        ".STS...RRRRD",
        ".STTS...RRRD",
        ".STPTS.STRLL",
        ".STPPTSSTTLT",
        ".STPPTSTTLLT",
        "..STPTTTLLTL",
        "..SSTTTLLLTL",
        "..STTTLLLLLL",
        "..STTLKKLLLL",
        ".SSTTLKKLLLT",
        ".STTLLKKLLLT",
        ".STTLTLLLLNN",
        ".STLTTLLLLNN",
        ".STLTLLLTLLN",
        "SSTLTLLTLLKK",
        "STTLTLTLLTLL",
        "STLTTLTLTLLT",
        "STLTLTTLTLTL",
        "STLTLTLTLTLT",
        "STBTLTLTBTLT",
        "SSGTBTLBSBTL",
        "SGSSBTBSGSBT",
        "SGSGSBSGSSSB",
        "SSSGTTTSSGSS",
        ".S.STLLTS.SS"};
    static final String LETRAS = "LTBPKNWRDSGQ";
    static final int[] COLOR = {0xFFF6CD8B, 0xFFDE9C4C, 0xFFA9662E, 0xFFF0A79B, 0xFF20222E, 0xFF15161F, 0xFFFFFFFF, 0xFFFF5470, 0xFFC22E4C, 0xFF7386AB, 0xFF9DB0D3, 0xFFFF8FA3};

    private static Typeface negra, media;

    private static void letras(Context x) {
        if (negra != null) return;
        try {
            negra = new Typeface.Builder(x.getAssets(), "nunito.ttf").setFontVariationSettings("'wght' 900").build();
            media = new Typeface.Builder(x.getAssets(), "nunito.ttf").setFontVariationSettings("'wght' 600").build();
        } catch (Exception e) { negra = null; }
        if (negra == null || media == null) {
            negra = Typeface.create("sans-serif-black", Typeface.NORMAL);
            media = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        }
    }

    private static void pon(char[][] g, int y, int x, String s) { for (int i = 0; i < s.length(); i++) g[y][x + i] = s.charAt(i); }

    private static void perro(Canvas c, float x, float y, float px, boolean feliz) {
        char[][] g = new char[H.length][];
        for (int i = 0; i < H.length; i++) g[i] = (H[i] + new StringBuilder(H[i]).reverse()).toCharArray();
        if (feliz) {
            for (int o : new int[]{5, 15}) { pon(g, 12, o, "LKKL"); pon(g, 13, o, "KLLK"); pon(g, 14, o, "LLLL"); }
            pon(g, 18, 9, "KKKKKK"); pon(g, 19, 10, "QQQQ"); pon(g, 20, 10, "QQQQ"); pon(g, 21, 11, "QQ");
        } else { pon(g, 12, 6, "KW"); pon(g, 12, 16, "KW"); }
        Bitmap b = Bitmap.createBitmap(24, H.length, Bitmap.Config.ARGB_8888);
        for (int j = 0; j < H.length; j++) for (int i = 0; i < 24; i++) {
            int k = LETRAS.indexOf(g[j][i]);
            if (k >= 0) b.setPixel(i, j, COLOR[k]);
        }
        c.drawBitmap(b, null, new RectF(x, y, x + 24 * px, y + H.length * px), null);
    }

    private static Paint pincel(int color) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setColor(color); return p; }
    private static Paint linea(int color, float g) {
        Paint p = pincel(color);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(g); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    /** al: 0 izquierda, 1 centro, 2 derecha. Se achica si no cabe. */
    private static void texto(Canvas c, String s, float x, float y, float w, float fs, boolean gruesa, int color, int al) {
        Paint p = pincel(color);
        p.setTypeface(gruesa ? negra : media);
        p.setTextSize(fs);
        float a = p.measureText(s);
        if (a > w) { p.setTextSize(fs * w / a); a = w; }
        c.drawText(s, al == 0 ? x : al == 1 ? x + (w - a) / 2 : x + w - a, y + fs * 0.95f, p);
    }

    /** Pastilla inclinada. estado: 0 vacia, 1 la de hoy, 2 tomada. */
    private static void pastilla(Canvas c, float cx, float cy, float ancho, int estado) {
        c.save();
        c.translate(cx, cy); c.scale(ancho / 44, ancho / 44); c.rotate(-24);
        RectF r = new RectF(-21, -9, 21, 9);
        c.drawRoundRect(r, 9, 9, pincel(estado == 0 ? AZUL2 : BLANCO));
        if (estado == 2) {
            Path m = new Path(); m.addRoundRect(r, 9, 9, Path.Direction.CW);
            c.save(); c.clipRect(-22, -10, 0, 10); c.drawPath(m, pincel(CELESTE)); c.restore();
        }
        if (estado > 0) {
            float s = estado == 2 ? -2.6f : 1.8f;
            Path f = new Path();
            f.moveTo(3, -1); f.rQuadTo(1.8f, s, 3.6f, 0);
            f.moveTo(11, -1); f.rQuadTo(1.8f, s, 3.6f, 0);
            if (estado == 2) { f.moveTo(6.6f, 2.2f); f.rQuadTo(2.2f, 2.6f, 4.4f, 0); } else { f.moveTo(7.5f, 3); f.rLineTo(2.6f, 0); }
            c.drawPath(f, linea(AZUL, 1.9f));
        }
        c.restore();
    }

    private static void taza(Canvas c, float cx, float cy, float d, boolean llena) {
        c.save();
        c.translate(cx - d / 2, cy - d / 2); c.scale(d / 36, d / 36);
        c.drawCircle(18, 18, 18, pincel(0xFF22357A));
        Path t = new Path();
        t.moveTo(10, 15.5f); t.rLineTo(13, 0); t.rLineTo(0, 6); t.rQuadTo(0, 5, -5, 5); t.rLineTo(-3, 0); t.rQuadTo(-5, 0, -5, -5); t.close();
        int col = llena ? CAFE : TENUE;
        if (llena) c.drawPath(t, pincel(CAFE));
        Path l = new Path(t);
        l.moveTo(23, 17.5f); l.rCubicTo(5.5f, -0.6f, 5.5f, 5.8f, 0, 5.2f);
        l.moveTo(14, 8.5f); l.rQuadTo(-1.5f, 1.8f, 0, 3.6f);
        l.moveTo(19, 8.5f); l.rQuadTo(-1.5f, 1.8f, 0, 3.6f);
        c.drawPath(l, linea(col, 1.8f));
        c.restore();
    }

    /** Medidas del calendario: sirven para dibujarlo y para saber que dia se toco. */
    static final class Mes {
        final float x, y, cw, ch, pw, ph, fs; final int primero, dias;
        Mes(Datos d, float x, float y, float w, float h, float fs) {
            this.x = x; this.fs = fs; cw = w / 7; this.y = y + fs + 6;
            primero = d.hoy.withDayOfMonth(1).getDayOfWeek().getValue() - 1; // lunes = 0
            dias = d.diasMes();
            int filas = (primero + dias + 6) / 7;
            ch = Math.min((h - fs - 6) / filas, fs * 2.9f);
            ph = Math.min(ch - 3, fs * 2.1f); pw = Math.min(cw - 3, ph * 1.85f);
        }
        int dia(float px, float py) {
            if (px < x || px >= x + cw * 7 || py < y) return 0;
            int n = (int) ((py - y) / ch) * 7 + (int) ((px - x) / cw) - primero + 1;
            return n < 1 || n > dias ? 0 : n;
        }
    }

    private static void calendario(Canvas c, Datos d, Mes m) {
        for (int i = 0; i < 7; i++) texto(c, "LMMJVSD".substring(i, i + 1), m.x + i * m.cw, m.y - m.fs - 6, m.cw, m.fs - 1, true, TENUE, 1);
        for (int n = 1; n <= m.dias; n++) {
            LocalDate f = d.hoy.withDayOfMonth(n);
            int k = m.primero + n - 1;
            float x = m.x + (k % 7) * m.cw + (m.cw - m.pw) / 2, y = m.y + (k / 7) * m.ch + (m.ch - m.ph) / 2, r = m.ph / 2;
            boolean si = d.tiene(f), hoy = f.equals(d.hoy);
            int tinta = GRIS;
            if (si || hoy) { c.drawRoundRect(x, y, x + m.pw, y + m.ph, r, r, pincel(si ? CELESTE : BLANCO)); tinta = AZUL; }
            else if (f.isAfter(d.hoy)) c.drawRoundRect(x, y, x + m.pw, y + m.ph, r, r, pincel(AZUL2));
            else if (!f.isBefore(d.inicio)) c.drawRoundRect(x, y, x + m.pw, y + m.ph, r, r, linea(TENUE, 1.4f));
            else tinta = TENUE;
            texto(c, "" + n, x, y + m.ph / 2 - m.fs * 0.61f, m.pw, m.fs, si || hoy, tinta, 1);
        }
    }

    static Mes mesGrande(Datos d, float w, float h) { return new Mes(d, 0, 127, w, h - 127, 11.5f); }

    static void grande(Context x, Canvas c, Datos d, float w, float h) {
        letras(x);
        perro(c, 0, 0, 2, d.tomada());
        texto(c, d.fecha(), 60, 3, w - 60, 12.5f, false, GRIS, 0);
        texto(c, d.titulo(), 60, 18, w - 60, 21, true, BLANCO, 0);
        texto(c, d.detalle(), 60, 43, w - 60, 13, false, GRIS, 0);
        float paso = (w - 36) / Datos.POR_CAFE, a = Math.min(paso, 44);
        for (int i = 0; i < Datos.POR_CAFE; i++)
            pastilla(c, i * paso + paso / 2, 82, a, i < d.enTarjeta() ? 2 : i == d.enTarjeta() && !d.tomada() ? 1 : 0);
        taza(c, w - 16, 82, 32, d.llena());
        texto(c, d.mes() + " · " + d.delMes() + " de " + d.diasMes() + " días", 0, 106, w * 0.64f, 13.5f, true, BLANCO, 0);
        texto(c, d.cafes() == 1 ? "1 cafecito" : d.cafes() + " cafecitos", w * 0.65f, 106, w * 0.35f, 13, false, GRIS, 2);
        calendario(c, d, mesGrande(d, w, h));
    }

    private static void dosLineas(Canvas c, Datos d, float y, float w, float fs) {
        texto(c, d.tomada() ? "¡pastas" : "¿te tomaste", 0, y, w, fs, true, BLANCO, 0);
        texto(c, d.tomada() ? "tomadas!" : "las pastas?", 0, y + fs * 1.15f, w, fs, true, BLANCO, 0);
    }

    /** Imagen para el widget. tipo: 0 grande, 1 lado izquierdo del mediano, 2 calendario solo, 3 chico. */
    static Bitmap imagen(Context x, Datos d, int tipo, float w, float h) {
        letras(x);
        float[][] base = {{296, 262}, {130, 88}, {146, 122}, {118, 92}};
        w = Math.max(w, 40); h = Math.max(h, 40);
        float s = Math.min(w / base[tipo][0], h / base[tipo][1]); // agranda el dibujo en vez de dejar huecos
        float den = Math.min(x.getResources().getDisplayMetrics().density, (float) Math.sqrt(2000000 / (w * h)));
        Bitmap b = Bitmap.createBitmap(Math.round(w * den), Math.round(h * den), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(den * s, den * s);
        w /= s; h /= s;
        if (tipo == 0) grande(x, c, d, w, h);
        else if (tipo == 2) calendario(c, d, new Mes(d, 0, 0, w, h, 10));
        else {
            float px = tipo == 1 ? 1.5f : 1.9f, l = 24 * px + 8;
            perro(c, 0, 0, px, d.tomada());
            texto(c, d.mes(), l, 6, w - l, 12, false, GRIS, 0);
            texto(c, d.delMes() + " de " + d.diasMes(), l, 20, w - l, 16, true, BLANCO, 0);
            dosLineas(c, d, tipo == 1 ? 49 : 57, w, tipo == 1 ? 16 : 15);
        }
        return b;
    }
}

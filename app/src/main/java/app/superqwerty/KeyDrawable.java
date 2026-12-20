package app.superqwerty;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Fondo de una tecla con el estilo plano oscuro: sin recuadro, con el número
 * pequeño arriba a la derecha, la barra espaciadora como píldora, Intro y emojis
 * en círculos turquesa, y los iconos (mayúsculas, borrar, Intro, emoji) dibujados a mano.
 */
final class KeyDrawable extends Drawable {

    static final int PLAIN = 0, PILL = 1, CIRCLE = 2;
    static final int NO_ICON = 0, SHIFT = 1, DEL = 2, ENTER = 3, EMOJI = 4;

    static final int ACCENT = 0xFF80CBC4, ACCENT_DOWN = 0xFF5FA9A2, ICON_ON_ACCENT = 0xFFFFFFFF,
        PILL_BG = 0xFF3C4749, PILL_DOWN = 0xFF4A5659, PRESS = 0xFF34424A,
        HINT = 0xFF91989E, DEL_INK = 0xFF8D989C, INK = 0xFFE3E6E8;

    private final float d;          // densidad
    private final int shape, icon;
    private final String hint;
    private boolean pressed;
    private int shiftState;         // 0 no, 1 una vez, 2 bloqueado
    private final int bg;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF r = new RectF();

    KeyDrawable(float density, int shape, int icon, String hint, int background) {
        this.d = density;
        this.shape = shape;
        this.icon = icon;
        this.hint = hint;
        this.bg = background;
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        text.setColor(HINT);
        text.setTextSize(12 * density);
        text.setTextAlign(Paint.Align.CENTER);
    }

    void setPressed(boolean p) {
        if (pressed != p) { pressed = p; invalidateSelf(); }
    }

    void setShiftState(int s) {
        if (shiftState != s) { shiftState = s; invalidateSelf(); }
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float cx = b.exactCenterX(), cy = b.exactCenterY();
        float h = b.height();

        if (shape == PILL) {
            float ph = h * 0.46f;
            r.set(b.left + 4 * d, cy - ph / 2, b.right - 4 * d, cy + ph / 2);
            fill.setColor(pressed ? PILL_DOWN : PILL_BG);
            c.drawRoundRect(r, 5 * d, 5 * d, fill);
        } else if (shape == CIRCLE) {
            float rad = Math.min(b.width(), h) * 0.33f;
            fill.setColor(pressed ? ACCENT_DOWN : ACCENT);
            c.drawCircle(cx, cy, rad, fill);
        } else if (pressed) {
            r.set(b.left + 2 * d, b.top + 4 * d, b.right - 2 * d, b.bottom - 4 * d);
            fill.setColor(PRESS);
            c.drawRoundRect(r, 8 * d, 8 * d, fill);
        }

        if (hint != null) {
            c.drawText(hint, cx + 11 * d, b.top + 15 * d, text);
        }

        switch (icon) {
            case SHIFT: drawShift(c, cx, cy); break;
            case DEL: drawDel(c, cx, cy); break;
            case ENTER: drawEnter(c, cx, cy); break;
            case EMOJI: drawEmoji(c, cx, cy, Math.min(b.width(), h) * 0.33f); break;
            default: break;
        }
    }

    private void drawShift(Canvas c, float cx, float cy) {
        float w = 11 * d, top = cy - 10 * d, mid = cy, bot = cy + 7 * d, stem = 5 * d;
        path.reset();
        path.moveTo(cx, top);
        path.lineTo(cx + w, mid);
        path.lineTo(cx + stem, mid);
        path.lineTo(cx + stem, bot);
        path.lineTo(cx - stem, bot);
        path.lineTo(cx - stem, mid);
        path.lineTo(cx - w, mid);
        path.close();
        if (shiftState == 0) {
            stroke.setColor(INK);
            stroke.setStrokeWidth(1.8f * d);
            c.drawPath(path, stroke);
        } else {
            fill.setColor(ACCENT);
            c.drawPath(path, fill);
        }
        if (shiftState == 2) {
            fill.setColor(INK);
            r.set(cx - w, cy + 12 * d, cx + w, cy + 14 * d);
            c.drawRect(r, fill);
        }
    }

    private void drawDel(Canvas c, float cx, float cy) {
        float hw = 12 * d, hh = 8 * d, tip = 6 * d;
        path.reset();
        path.moveTo(cx - hw - tip, cy);
        path.lineTo(cx - hw, cy - hh);
        path.lineTo(cx + hw, cy - hh);
        path.lineTo(cx + hw, cy + hh);
        path.lineTo(cx - hw, cy + hh);
        path.close();
        fill.setColor(DEL_INK);
        c.drawPath(path, fill);
        stroke.setColor(bg);
        stroke.setStrokeWidth(2.2f * d);
        float x = cx + 1.5f * d, s = 3.6f * d;
        c.drawLine(x - s, cy - s, x + s, cy + s, stroke);
        c.drawLine(x - s, cy + s, x + s, cy - s, stroke);
    }

    private void drawEnter(Canvas c, float cx, float cy) {
        stroke.setColor(ICON_ON_ACCENT);
        stroke.setStrokeWidth(2.4f * d);
        float right = cx + 7 * d, left = cx - 7 * d, top = cy - 5 * d, base = cy + 3 * d, a = 4 * d;
        path.reset();
        path.moveTo(right, top);
        path.lineTo(right, base);
        path.lineTo(left, base);
        c.drawPath(path, stroke);
        path.reset();
        path.moveTo(left + a, base - a);
        path.lineTo(left, base);
        path.lineTo(left + a, base + a);
        c.drawPath(path, stroke);
    }

    private void drawEmoji(Canvas c, float cx, float cy, float circle) {
        float rad = circle * 0.55f;
        fill.setColor(ICON_ON_ACCENT);
        c.drawCircle(cx, cy, rad, fill);
        fill.setColor(ACCENT);
        float e = rad * 0.13f;
        c.drawCircle(cx - rad * 0.35f, cy - rad * 0.25f, e, fill);
        c.drawCircle(cx + rad * 0.35f, cy - rad * 0.25f, e, fill);
        stroke.setColor(ACCENT);
        stroke.setStrokeWidth(rad * 0.14f);
        r.set(cx - rad * 0.48f, cy - rad * 0.35f, cx + rad * 0.48f, cy + rad * 0.55f);
        c.drawArc(r, 25, 130, false, stroke);
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter cf) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}

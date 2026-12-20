package app.superqwerty;

import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** El teclado Superqwerty: español / inglés, 3 sugerencias, emojis e Intro. */
public class SuperqwertyService extends InputMethodService {

    // Teclas especiales
    private static final String SHIFT = "SHIFT", DEL = "DEL", SYM = "SYM", ABC = "ABC",
        EMOJI = "EMOJI", LANG = "LANG", SPACE = "SPACE", ENTER = "ENTER";

    // Colores (tema oscuro plano, acento turquesa)
    private static final int BG = 0xFF273238, BAR = 0xFF22272B, KEY = 0xFF3C4749,
        INK = KeyDrawable.INK, MUT = 0xFF9AA3A7, ACCENT = KeyDrawable.ACCENT,
        LINE = 0xFF41464A, EDGE = 0xFF3B464A;

    /** Fila de arriba: mantener pulsado escribe el número que se ve en la esquina. */
    private static final String TOP_ROW = "qwertyuiop";

    private static final String[][] ROWS_ES = {
        {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
        {"a", "s", "d", "f", "g", "h", "j", "k", "l", "ñ"},
        {SHIFT, "z", "x", "c", "v", "b", "n", "m", DEL}};
    private static final String[][] ROWS_EN = {
        {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
        {"a", "s", "d", "f", "g", "h", "j", "k", "l"},
        {SHIFT, "z", "x", "c", "v", "b", "n", "m", DEL}};
    private static final String[][] ROWS_SYM = {
        {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
        {"@", "#", "€", "&", "_", "-", "+", "(", ")", "/"},
        {"¿", "¡", "*", "\"", "'", ":", ";", "!", "?", DEL}};

    /** Opciones al mantener pulsada una tecla (salen en la barra de sugerencias). */
    private static final Map<String, String[]> HOLD = new HashMap<>();
    static {
        HOLD.put("a", new String[]{"á", "à", "ä"});
        HOLD.put("e", new String[]{"é", "3", "è"});
        HOLD.put("i", new String[]{"í", "8", "ï"});
        HOLD.put("o", new String[]{"ó", "9", "ö"});
        HOLD.put("u", new String[]{"ú", "7", "ü"});
        HOLD.put("q", new String[]{"1"});
        HOLD.put("w", new String[]{"2"});
        HOLD.put("r", new String[]{"4"});
        HOLD.put("t", new String[]{"5"});
        HOLD.put("y", new String[]{"6"});
        HOLD.put("p", new String[]{"0"});
        HOLD.put("n", new String[]{"ñ"});
        HOLD.put("c", new String[]{"ç"});
        HOLD.put(".", new String[]{"?", "!", "…"});
        HOLD.put(",", new String[]{";", ":", "\""});
        HOLD.put("?", new String[]{"¿"});
        HOLD.put("!", new String[]{"¡"});
        HOLD.put("€", new String[]{"$", "£", "¥"});
        HOLD.put("-", new String[]{"–", "—"});
    }

    private static final String[] EMOJI_TABS = {"Recientes", "Caras", "Gestos", "Corazones", "Navidad", "Comida", "Animales", "Objetos"};
    private static final String[] EMOJI_DATA = {
        "",
        "😀 😃 😄 😁 😆 😅 😂 🤣 😊 😇 🙂 😉 😍 🥰 😘 😗 😋 😛 😜 🤪 😎 🤩 🥳 😏 😒 😔 😢 😭 😤 😡 🤯 😳 🥺 😱 🤔 🤭 🤫 😴 🤤 😷 🤒 🤢 🥶 🥵 😬 🙄 😐 😶 🫠 🫡",
        "👍 👎 👌 🤌 ✌️ 🤞 🫶 🤟 🤘 👋 👏 🙌 🙏 💪 👀 🤷 🤦 🙋 💁 🙆 🙅 🫂 👊 ✋ 🖐️ ☝️ 👉 👈",
        "❤️ 🧡 💛 💚 💙 💜 🖤 🤍 🤎 💔 ❣️ 💕 💞 💓 💗 💖 💘 💝 ❤️‍🔥 💋",
        "🎄 🎅 🤶 ⛄ ❄️ 🎁 🔔 ⭐ 🌟 ✨ 🎉 🎊 🥂 🍾 🕯️ 🦌 🍪 🥛 🧦 🎆",
        "🍕 🍔 🍟 🌮 🌯 🥗 🍝 🍣 🍱 🥘 🍳 🥐 🍞 🧀 🍗 🥩 🍤 🍰 🎂 🍫 🍩 🍦 🍓 🍉 🍌 🍎 🥑 ☕ 🍺 🍷 🍹 🧃",
        "🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🐔 🐧 🐦 🦄 🐝 🦋 🐢 🐍 🐙 🐬 🐳 🌸 🌻 🌹 🌳 🌈 ☀️ 🌙 🔥 💧",
        "📱 💻 ⌚ 📷 🎧 🎮 ⚽ 🏀 🚗 ✈️ 🚀 🏠 🏖️ 💡 📚 ✏️ 📌 💰 🎵 🎶 ✅ ❌ ⚠️ ❓ ❗ 💯 🆗 🔜"
    };

    private String lang = "es";
    private int layer = 0;          // 0 letras, 1 símbolos, 2 emojis
    private int shift = 0;          // 0 no, 1 una vez, 2 bloqueado
    private long lastShiftTap = 0;
    private boolean autoSpace = false;
    private boolean privateField = false;   // contraseñas: ni sugerencias ni aprendizaje
    private boolean noLearn = false;        // modo incógnito de la app: no se guarda nada
    private boolean autoCapField = true;
    private boolean holdMode = false;
    private String emojiTab = "Caras";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences prefs;
    private Predictor predictor;
    private int gen = 0;                    // sube cuando borras lo aprendido

    private FrameLayout body;
    private final TextView[] sug = new TextView[3];
    private final String[] sugWords = {"", "", ""};
    private final List<TextView> letterKeys = new ArrayList<>();
    private TextView shiftKey, langKey;
    private String pressedKey;
    private View pressedView;
    private boolean longDone;

    // ---------- ciclo de vida ----------

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("superqwerty", MODE_PRIVATE);
        lang = prefs.getString("lang", "es");
        predictor = new Predictor(prefs);
    }

    @Override
    public boolean onEvaluateFullscreenMode() {
        return false;
    }

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(BAR);
        bar.setPadding(dp(4), 0, 0, 0);
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(INK);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            t.setSingleLine(true);
            t.setEllipsize(TextUtils.TruncateAt.END);
            if (i == 1) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            t.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                onSuggestion(idx);
            });
            bar.addView(t, new LinearLayout.LayoutParams(0, dp(44), 1));
            sug[i] = t;
            if (i < 2) {
                View d = new View(this);
                d.setBackgroundColor(LINE);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(24));
                lp.gravity = Gravity.CENTER_VERTICAL;
                bar.addView(d, lp);
            }
        }
        // Idioma: donde otros teclados ponen el micrófono
        langKey = new TextView(this);
        langKey.setGravity(Gravity.CENTER);
        langKey.setTextColor(MUT);
        langKey.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        langKey.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        langKey.setText(label(LANG));
        langKey.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            onKey(LANG);
        });
        bar.addView(langKey, new LinearLayout.LayoutParams(dp(52), dp(44)));
        root.addView(bar);

        View edge = new View(this);
        edge.setBackgroundColor(EDGE);
        root.addView(edge, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.7f))));

        body = new FrameLayout(this);
        body.setPadding(dp(2), dp(2), dp(2), dp(6));

        // Android 15+ dibuja el teclado detrás de la barra de navegación (la rayita, ⌄ y el globo).
        // Sin este hueco, esos botones tapaban la fila de abajo y se comían las pulsaciones.
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener((v, insets) -> {
                int bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                v.setPadding(0, 0, 0, bottom);
                return insets;
            });
        }
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        build();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        if (prefs.getInt("gen", 0) != gen) {
            gen = prefs.getInt("gen", 0);
            predictor = new Predictor(prefs);
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        boolean textPass = cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
            || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD);
        boolean numPass = cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        privateField = textPass || numPass;
        noLearn = privateField
            || (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
            || !prefs.getBoolean("learn", true);
        autoCapField = cls == InputType.TYPE_CLASS_TEXT && !privateField
            && var != InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            && var != InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS
            && var != InputType.TYPE_TEXT_VARIATION_URI;
        layer = (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME) ? 1 : 0;
        shift = 0;
        autoSpace = false;
        holdMode = false;
        build();
        updateCaps();
        updateSuggestions();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        cancelPending();
        super.onFinishInputView(finishingInput);
    }

    @Override
    public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd,
                                  int candidatesStart, int candidatesEnd) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        updateCaps();
        updateSuggestions();
    }

    // ---------- construcción del teclado ----------

    private void build() {
        if (body == null) return;
        cancelPending();
        body.removeAllViews();
        letterKeys.clear();
        shiftKey = null;

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        if (layer == 2) {
            buildEmoji(col);
        } else {
            String[][] rows = layer == 1 ? ROWS_SYM : (lang.equals("es") ? ROWS_ES : ROWS_EN);
            for (String[] r : rows) {
                LinearLayout row = row();
                boolean indent = r.length == 9 && !r[0].equals(SHIFT);
                if (indent) spacer(row);
                for (String k : r) row.addView(key(k));
                if (indent) spacer(row);
                col.addView(row, rowLp());
            }
            LinearLayout bottom = row();
            for (String k : new String[]{layer == 1 ? ABC : SYM, ",", EMOJI, SPACE, ".", ENTER}) bottom.addView(key(k));
            col.addView(bottom, rowLp());
        }
        body.addView(col);
        relabel();
    }

    private void buildEmoji(LinearLayout col) {
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = new LinearLayout(this);
        for (String tab : EMOJI_TABS) {
            TextView t = new TextView(this);
            t.setText(tab);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            t.setPadding(dp(12), dp(6), dp(12), dp(6));
            boolean on = tab.equals(emojiTab);
            t.setTextColor(on ? ACCENT : MUT);
            if (on) t.setBackground(round(KEY, 14));
            t.setOnClickListener(v -> { emojiTab = tab; build(); });
            tabs.addView(t);
        }
        hs.addView(tabs);
        col.addView(hs);

        ScrollView sv = new ScrollView(this);
        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        List<String> list = emojis(emojiTab);
        if (list.isEmpty()) {
            TextView e = new TextView(this);
            e.setText("Aquí aparecerán tus emojis recientes.");
            e.setTextColor(MUT);
            e.setPadding(dp(8), dp(16), dp(8), dp(8));
            grid.addView(e);
        }
        int per = 8;
        LinearLayout row = null;
        for (int i = 0; i < list.size(); i++) {
            if (i % per == 0) {
                row = new LinearLayout(this);
                grid.addView(row);
            }
            final String em = list.get(i);
            TextView t = new TextView(this);
            t.setText(em);
            t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                commitEmoji(em);
            });
            row.addView(t, new LinearLayout.LayoutParams(0, dp(46), 1));
        }
        if (row != null) {
            for (int i = row.getChildCount(); i < per; i++) row.addView(new View(this), new LinearLayout.LayoutParams(0, dp(46), 1));
        }
        sv.addView(grid);
        col.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150)));

        LinearLayout bottom = row();
        for (String k : new String[]{ABC, SPACE, DEL, ENTER}) bottom.addView(key(k));
        col.addView(bottom, rowLp());
    }

    private List<String> emojis(String tab) {
        List<String> out = new ArrayList<>();
        String data = tab.equals("Recientes")
            ? prefs.getString("recent", "")
            : EMOJI_DATA[Arrays.asList(EMOJI_TABS).indexOf(tab)];
        for (String s : data.split(" ")) if (!s.isEmpty()) out.add(s);
        return out;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        return lp;
    }

    private void spacer(LinearLayout row) {
        row.addView(new View(this), new LinearLayout.LayoutParams(0, dp(KEY_H), 0.5f));
    }

    private static boolean isFn(String k) {
        return k.equals(SHIFT) || k.equals(DEL) || k.equals(SYM) || k.equals(ABC) || k.equals(EMOJI)
            || k.equals(LANG) || k.equals(SPACE) || k.equals(ENTER);
    }

    private static float weight(String k) {
        switch (k) {
            case SHIFT: case DEL: return 1.5f;
            case SYM: case ABC: return 1.5f;
            case SPACE: return 4f;
            case ENTER: return 1.5f;
            default: return 1f;
        }
    }

    private static final int KEY_H = 56;

    private TextView key(String k) {
        TextView t = new TextView(this);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setTextColor(k.equals(SPACE) ? MUT : INK);
        boolean small = k.equals(SYM) || k.equals(ABC) || k.equals(SPACE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, small ? 17 : 25);
        int shape = k.equals(SPACE) ? KeyDrawable.PILL
            : (k.equals(ENTER) || k.equals(EMOJI)) ? KeyDrawable.CIRCLE : KeyDrawable.PLAIN;
        int icon = k.equals(SHIFT) ? KeyDrawable.SHIFT : k.equals(DEL) ? KeyDrawable.DEL
            : k.equals(ENTER) ? KeyDrawable.ENTER : k.equals(EMOJI) ? KeyDrawable.EMOJI : KeyDrawable.NO_ICON;
        int top = layer == 0 && k.length() == 1 ? TOP_ROW.indexOf(k) : -1;
        String hint = top >= 0 ? String.valueOf((top + 1) % 10) : null;
        float density = getResources().getDisplayMetrics().density;
        t.setBackground(new KeyDrawable(density, shape, icon, hint, BG));
        t.setTag(k);
        t.setText(label(k));
        t.setOnTouchListener(touch);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(KEY_H), weight(k));
        t.setLayoutParams(lp);
        if (!isFn(k) && layer == 0) letterKeys.add(t);
        if (k.equals(SHIFT)) shiftKey = t;
        return t;
    }

    private String label(String k) {
        switch (k) {
            case SHIFT: case DEL: case EMOJI: case ENTER: return "";
            case SYM: return "?123";
            case ABC: return "ABC";
            case LANG: return lang.equals("es") ? "ES" : "EN";
            case SPACE: return lang.equals("es") ? "Español" : "English";
            default: return k;
        }
    }

    /** Cambia mayúsculas/minúsculas sin reconstruir el teclado. */
    private void relabel() {
        boolean up = shift > 0;
        for (TextView t : letterKeys) {
            String k = (String) t.getTag();
            t.setText(up ? k.toUpperCase(locale()) : k);
        }
        if (shiftKey != null && shiftKey.getBackground() instanceof KeyDrawable) {
            ((KeyDrawable) shiftKey.getBackground()).setShiftState(shift);
        }
    }

    // ---------- toques ----------

    private final Runnable repeatDel = new Runnable() {
        @Override public void run() {
            onKey(DEL);
            handler.postDelayed(this, 60);
        }
    };

    private final Runnable longPress = new Runnable() {
        @Override public void run() {
            longDone = true;
            if (SPACE.equals(pressedKey)) {
                // Igual que en FlorisBoard: mantener el espacio abre el selector de teclados
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showInputMethodPicker();
            } else if (pressedKey != null) {
                String[] opts = HOLD.get(pressedKey);
                if (opts != null && opts.length == 1 && Character.isDigit(opts[0].charAt(0))) {
                    onKey(opts[0]);   // número de la fila de arriba, directo
                } else {
                    showHoldOptions(pressedKey);
                }
            }
        }
    };

    private void cancelPending() {
        handler.removeCallbacks(repeatDel);
        handler.removeCallbacks(longPress);
    }

    private final View.OnTouchListener touch = (v, e) -> {
        String k = (String) v.getTag();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelPending();
                // Escritura rápida: si otra tecla sigue pulsada, se escribe ya, para no perderla ni desordenarla
                if (pressedView != null && pressedView != v) {
                    View prev = pressedView;
                    String pk = pressedKey;
                    boolean done = longDone;
                    pressedView = null;
                    setPressed(prev, false);
                    if (!done && pk != null) onKey(pk);
                }
                pressedKey = k;
                pressedView = v;
                longDone = false;
                setPressed(v, true);
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                if (k.equals(DEL)) {
                    onKey(DEL);
                    longDone = true;
                    handler.postDelayed(repeatDel, 400);
                } else if (k.equals(SPACE)) {
                    handler.postDelayed(longPress, 450);
                } else if (HOLD.containsKey(k) && !(k.equals("n") && lang.equals("es"))) {
                    handler.postDelayed(longPress, 380);
                }
                return true;
            case MotionEvent.ACTION_UP:
                setPressed(v, false);
                if (v != pressedView) return true;   // ya se escribió al pulsar la siguiente
                cancelPending();
                if (!longDone) onKey(k);
                pressedKey = null;
                pressedView = null;
                return true;
            case MotionEvent.ACTION_CANCEL:
                setPressed(v, false);
                if (v != pressedView) return true;
                cancelPending();
                pressedKey = null;
                pressedView = null;
                return true;
            default:
                return true;
        }
    };

    private static void setPressed(View v, boolean on) {
        if (v.getBackground() instanceof KeyDrawable) ((KeyDrawable) v.getBackground()).setPressed(on);
        else v.setAlpha(on ? 0.6f : 1f);
    }

    private void showHoldOptions(String k) {
        String[] opts = HOLD.get(k);
        if (opts == null) return;
        boolean up = shift > 0 && layer == 0;
        holdMode = true;
        for (int i = 0; i < 3; i++) {
            String s = i < opts.length ? (up ? opts[i].toUpperCase(locale()) : opts[i]) : "";
            sugWords[i] = s;
            sug[i].setText(s);
        }
    }

    // ---------- escritura ----------

    private void onSuggestion(int i) {
        String w = sugWords[i];
        if (w == null || w.isEmpty()) return;
        if (holdMode) {
            holdMode = false;
            if (Character.isLetter(w.charAt(0))) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) ic.commitText(w, 1);
                if (shift == 1) { shift = 0; relabel(); }
            } else {
                onKey(w);
            }
            updateSuggestions();
            return;
        }
        pick(w);
    }

    private void pick(String w) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        String[] c = ctx();
        ic.beginBatchEdit();
        if (!c[0].isEmpty()) ic.deleteSurroundingText(c[0].length(), 0);
        ic.commitText(w + " ", 1);
        ic.endBatchEdit();
        if (!noLearn) predictor.learn(lang, w, c[1]);
        autoSpace = true;
        if (shift == 1) { shift = 0; relabel(); }
    }

    private void commitEmoji(String em) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(em, 1);
        if (noLearn) return;
        List<String> rec = new ArrayList<>(emojis("Recientes"));
        rec.remove(em);
        rec.add(0, em);
        if (rec.size() > 32) rec = rec.subList(0, 32);
        prefs.edit().putString("recent", TextUtils.join(" ", rec)).apply();
    }

    private void onKey(String k) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        boolean wasAuto = autoSpace;
        autoSpace = false;
        switch (k) {
            case SHIFT: {
                long now = SystemClock.uptimeMillis();
                if (shift == 0) shift = 1;
                else if (shift == 1 && now - lastShiftTap < 350) shift = 2;
                else shift = 0;
                lastShiftTap = now;
                relabel();
                return;
            }
            case DEL: {
                CharSequence sel = ic.getSelectedText(0);
                if (sel != null && sel.length() > 0) ic.commitText("", 1);
                else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                return;
            }
            case SYM: layer = 1; build(); return;
            case ABC: layer = 0; build(); updateCaps(); return;
            case EMOJI: layer = 2; build(); return;
            case LANG:
                lang = lang.equals("es") ? "en" : "es";
                prefs.edit().putString("lang", lang).apply();
                if (langKey != null) langKey.setText(label(LANG));
                build();
                updateSuggestions();
                return;
            case SPACE: {
                CharSequence b = ic.getTextBeforeCursor(2, 0);
                String s = b == null ? "" : b.toString();
                if (wasAuto && s.endsWith(" ")) return; // la sugerencia ya puso el espacio
                if (s.length() == 2 && s.charAt(1) == ' ' && Character.isLetterOrDigit(s.charAt(0))) {
                    ic.deleteSurroundingText(1, 0);   // doble espacio = punto
                    ic.commitText(". ", 1);
                    return;
                }
                learnCurrent();
                ic.commitText(" ", 1);
                return;
            }
            case ENTER:
                learnCurrent();
                enter(ic);
                return;
            default: {
                boolean punct = k.length() == 1 && ",.!?;:…".indexOf(k.charAt(0)) >= 0;
                if (punct && wasAuto) {
                    CharSequence b = ic.getTextBeforeCursor(1, 0);
                    if (b != null && b.toString().equals(" ")) ic.deleteSurroundingText(1, 0);
                }
                if (punct) learnCurrent();
                String c = (layer == 0 && shift > 0) ? k.toUpperCase(locale()) : k;
                ic.commitText(c, 1);
                if (punct && wasAuto) { ic.commitText(" ", 1); autoSpace = true; }
                if (shift == 1 && layer == 0) { shift = 0; relabel(); }
            }
        }
    }

    /** Intro: salto de línea en campos de varias líneas; si no, la acción del campo (enviar, buscar…). */
    private void enter(InputConnection ic) {
        EditorInfo ei = getCurrentInputEditorInfo();
        if (ei == null) { ic.commitText("\n", 1); return; }
        boolean multi = (ei.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0;
        boolean noAction = (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0;
        int action = ei.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (multi) {
            ic.commitText("\n", 1);
        } else if (!noAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(action);
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
        }
    }

    private void learnCurrent() {
        if (noLearn) return;
        String[] c = ctx();
        if (c[0].length() >= 2) predictor.learn(lang, c[0], c[1]);
    }

    private static boolean isWordChar(char c) {
        return Character.isLetter(c) || c == '\'' || c == '’';
    }

    /** [palabra a medias, palabra anterior, texto antes del cursor] */
    private String[] ctx() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return new String[]{"", "", ""};
        CharSequence cs = ic.getTextBeforeCursor(80, 0);
        String t = cs == null ? "" : cs.toString();
        int i = t.length();
        while (i > 0 && isWordChar(t.charAt(i - 1))) i--;
        String part = t.substring(i);
        String before = t.substring(0, i);
        int j = before.length(), spaces = 0;
        while (j > 0 && before.charAt(j - 1) == ' ') { j--; spaces++; }
        String prev = "";
        if (spaces > 0) {
            int s = j;
            while (s > 0 && isWordChar(before.charAt(s - 1))) s--;
            prev = before.substring(s, j).toLowerCase(Locale.ROOT);
        }
        return new String[]{part, prev, t};
    }

    private void updateCaps() {
        if (shift == 2 || body == null) return;
        int ns = 0;
        if (autoCapField && layer == 0) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                CharSequence cs = ic.getTextBeforeCursor(3, 0);
                String t = cs == null ? "" : cs.toString();
                if ((t.trim().isEmpty() && t.length() < 3) || t.endsWith("\n")
                    || t.matches("(?s).*[.!?]\\s+") || t.endsWith("¿") || t.endsWith("¡")) ns = 1;
            }
        }
        if (ns != shift) { shift = ns; relabel(); }
    }

    private void updateSuggestions() {
        if (sug[0] == null) return;
        holdMode = false;
        String[] out;
        if (privateField) {
            out = new String[]{"", "", ""};
        } else {
            String[] c = ctx();
            out = predictor.suggest(lang, c[0], c[1], c[2].trim().isEmpty(), shift > 0 && layer == 0);
        }
        for (int i = 0; i < 3; i++) {
            sugWords[i] = i < out.length && out[i] != null ? out[i] : "";
            sug[i].setText(sugWords[i]);
        }
    }

    // ---------- utilidades ----------

    private Locale locale() {
        return lang.equals("es") ? new Locale("es", "ES") : Locale.US;
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable round(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }
}

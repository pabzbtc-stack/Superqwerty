package app.superqwerty;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Pantalla de inicio: activar el teclado y probarlo. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);

        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        title.setText("Superqwerty");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        ll.addView(title);

        TextView steps = new TextView(this);
        steps.setTextSize(16);
        steps.setPadding(0, pad / 2, 0, pad / 2);
        steps.setText(
            "1. Pulsa «Activar teclado» y enciende Superqwerty.\n\n" +
            "2. Pulsa «Elegir teclado» y selecciona Superqwerty.\n\n" +
            "3. Para cambiar a FlorisBoard u otro teclado, mantén pulsada la barra espaciadora.\n\n" +
            "Trucos: mantén pulsada una vocal y elige la tilde en la barra de arriba. " +
            "Toca dos veces ⇧ para bloquear mayúsculas. Doble espacio escribe un punto.");
        ll.addView(steps);

        Button enable = new Button(this);
        enable.setText("Activar teclado");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        ll.addView(enable);

        Button pick = new Button(this);
        pick.setText("Elegir teclado");
        pick.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        ll.addView(pick);

        SharedPreferences prefs = getSharedPreferences("superqwerty", MODE_PRIVATE);

        TextView priv = new TextView(this);
        priv.setTextSize(15);
        priv.setPadding(0, pad, 0, pad / 3);
        priv.setText("Privacidad: Superqwerty no tiene permiso de Internet, así que no puede enviar nada fuera del móvil. " +
            "Las palabras que aprende se guardan solo en su almacenamiento privado, sin copia de seguridad. " +
            "En contraseñas y en el modo incógnito de las apps no guarda nada.");
        ll.addView(priv);

        Switch learn = new Switch(this);
        learn.setText("Aprender las palabras que escribo");
        learn.setChecked(prefs.getBoolean("learn", true));
        learn.setOnCheckedChangeListener((b, on) -> prefs.edit().putBoolean("learn", on).apply());
        ll.addView(learn);

        Button wipe = new Button(this);
        wipe.setText("Borrar palabras aprendidas y emojis recientes");
        wipe.setOnClickListener(v -> {
            boolean keepLearn = prefs.getBoolean("learn", true);
            String keepLang = prefs.getString("lang", "es");
            int g = prefs.getInt("gen", 0) + 1;
            prefs.edit().clear().putBoolean("learn", keepLearn).putString("lang", keepLang).putInt("gen", g).commit();
            Toast.makeText(this, "Borrado", Toast.LENGTH_SHORT).show();
        });
        ll.addView(wipe);

        EditText test = new EditText(this);
        test.setHint("Prueba el teclado aquí");
        test.setMinLines(3);
        ll.addView(test);

        ScrollView sv = new ScrollView(this);
        sv.addView(ll);
        setContentView(sv);
    }
}

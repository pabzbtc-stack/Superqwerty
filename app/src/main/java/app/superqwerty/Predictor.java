package app.superqwerty;

import android.content.SharedPreferences;

import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Texto predictivo sencillo: diccionario base + palabras que aprende de lo que escribes. */
final class Predictor {

    private static final String ES =
        "de la que el en y a los se del las un por con no una su para es al lo como más pero sus le ha me si sin sobre este ya entre cuando todo esta ser son dos también fue había era muy años hasta desde está mi porque qué solo han yo hay vez puede todos así nos ni parte tiene él uno donde bien tiempo mismo ese ahora cada vida otro después te otros aunque esa eso hace otra siempre día tanto ella tres sí dijo sido gran país menos mundo año antes estado contra nada hacer estaba poco estos mayor algo hacia casa ellos ayer hecho primera mucho mientras además quien momento esto tú bueno buena buenos buenas días gracias hola vale claro quiero mañana noche noches tarde tardes luego vamos hoy semana trabajo amigo amiga mamá papá favor perdón besos beso genial perfecto vemos comer cena comida tal cómo estás estoy llego tengo puedes quieres sabes creo necesito entonces mejor nunca alguien gente cosa cosas hora horas minutos dinero coche calle ciudad familia hijo hija niños feliz navidad cumpleaños acuerdo pronto llegando llamo echo haces vas muchas muchos gusto encanta gusta parece verdad igual hablamos dónde cuándo cuánto abrazo fiesta regalo regalos finde vacaciones voy vienes viene ir venir sale salgo";

    private static final String EN =
        "the be to of and a in that have i it for not on with he as you do at this but his by from they we say her she or an will my one all would there their what so up out if about who get which go me when make can like time no just him know take people into year your good some could them see other than then now look only come its over think also back after use two how our work first well way even new want because any these give day most us is are was were am has had been did does yes thanks thank please sorry ok okay hello hi love later tomorrow today tonight morning night home going really great sure maybe need here where why i'm don't can't it's that's you're let's soon luck birthday happy merry christmas year weekend dinner lunch call text meet nice cool awesome fine miss talk tell said done";

    private final Map<String, List<String>> base = new HashMap<>();
    private final Map<String, Map<String, Integer>> rank = new HashMap<>();
    private final Map<String, Map<String, String[]>> bigrams = new HashMap<>();
    private final Map<String, Map<String, Integer>> user = new HashMap<>();
    private final Map<String, Map<String, Map<String, Integer>>> userBi = new HashMap<>();
    private final SharedPreferences prefs;

    Predictor(SharedPreferences prefs) {
        this.prefs = prefs;
        load("es", ES);
        load("en", EN);

        Map<String, String[]> es = new HashMap<>();
        es.put("buenos", new String[]{"días"});
        es.put("buenas", new String[]{"noches", "tardes"});
        es.put("muchas", new String[]{"gracias"});
        es.put("te", new String[]{"quiero", "echo", "llamo"});
        es.put("nos", new String[]{"vemos", "vamos"});
        es.put("qué", new String[]{"tal", "haces", "pasa"});
        es.put("cómo", new String[]{"estás", "vas", "está"});
        es.put("por", new String[]{"favor", "qué", "la"});
        es.put("de", new String[]{"nada", "acuerdo", "la"});
        es.put("estoy", new String[]{"bien", "llegando", "en"});
        es.put("feliz", new String[]{"navidad", "cumpleaños", "año"});
        es.put("hasta", new String[]{"luego", "mañana", "pronto"});
        es.put("un", new String[]{"abrazo", "beso", "poco"});
        es.put("me", new String[]{"encanta", "gusta", "parece"});
        es.put("muy", new String[]{"bien", "bueno", "buena"});
        bigrams.put("es", es);

        Map<String, String[]> en = new HashMap<>();
        en.put("thank", new String[]{"you"});
        en.put("thanks", new String[]{"for", "so"});
        en.put("good", new String[]{"morning", "night", "luck"});
        en.put("see", new String[]{"you"});
        en.put("how", new String[]{"are", "is", "about"});
        en.put("are", new String[]{"you"});
        en.put("i", new String[]{"am", "will", "love"});
        en.put("love", new String[]{"you"});
        en.put("merry", new String[]{"christmas"});
        en.put("happy", new String[]{"birthday", "new", "to"});
        en.put("talk", new String[]{"to", "soon", "later"});
        en.put("let", new String[]{"me", "us"});
        en.put("on", new String[]{"my", "the"});
        en.put("i'm", new String[]{"fine", "going", "so"});
        en.put("what", new String[]{"are", "is", "time"});
        en.put("at", new String[]{"home", "the"});
        bigrams.put("en", en);

        for (String l : new String[]{"es", "en"}) {
            user.put(l, readMap(prefs.getString("u_" + l, "{}")));
            Map<String, Map<String, Integer>> bi = new HashMap<>();
            try {
                JSONObject o = new JSONObject(prefs.getString("b_" + l, "{}"));
                Iterator<String> it = o.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    bi.put(k, readMap(o.getJSONObject(k).toString()));
                }
            } catch (Exception ignored) { }
            userBi.put(l, bi);
        }
    }

    private void load(String l, String words) {
        List<String> list = new ArrayList<>(new LinkedHashSet<>(Arrays.asList(words.split(" "))));
        base.put(l, list);
        Map<String, Integer> r = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            if (!r.containsKey(list.get(i))) r.put(list.get(i), i);
        }
        rank.put(l, r);
    }

    private static Map<String, Integer> readMap(String json) {
        Map<String, Integer> m = new HashMap<>();
        try {
            JSONObject o = new JSONObject(json);
            Iterator<String> it = o.keys();
            while (it.hasNext()) {
                String k = it.next();
                m.put(k, o.getInt(k));
            }
        } catch (Exception ignored) { }
        return m;
    }

    static String norm(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private static List<String> sortedKeys(Map<String, Integer> m) {
        List<String> out = new ArrayList<>();
        if (m == null) return out;
        out.addAll(m.keySet());
        out.sort((a, b) -> Integer.compare(m.get(b), m.get(a)));
        return out;
    }

    /** Devuelve 3 sugerencias: [izquierda, centro (la mejor), derecha]. */
    String[] suggest(String l, String part, String prev, boolean atStart, boolean cap) {
        Map<String, Integer> u = user.get(l);
        List<String> ub = sortedKeys(userBi.get(l).get(prev));
        String[] b = bigrams.get(l).get(prev);
        Set<String> biSet = new HashSet<>(ub);
        if (b != null) biSet.addAll(Arrays.asList(b));

        if (part.isEmpty()) {
            List<String> out = new ArrayList<>(ub);
            if (b != null) out.addAll(Arrays.asList(b));
            boolean es = l.equals("es");
            String[] def = atStart
                ? (es ? new String[]{"hola", "vale", "buenos"} : new String[]{"hi", "thanks", "i"})
                : (es ? new String[]{"de", "que", "la", "el", "y", "en"} : new String[]{"i", "the", "to", "you", "and", "it"});
            out.addAll(Arrays.asList(def));
            List<String> d = new ArrayList<>(new LinkedHashSet<>(out));
            String[] res = new String[3];
            int[] order = {1, 0, 2};
            for (int i = 0; i < 3; i++) {
                String w = order[i] < d.size() ? d.get(order[i]) : "";
                res[i] = w.isEmpty() ? "" : fix(l, w, cap ? "A" : "a");
            }
            return res;
        }

        String n = norm(part);
        String pl = part.toLowerCase(Locale.ROOT);
        Set<String> pool = new LinkedHashSet<>(base.get(l));
        pool.addAll(u.keySet());
        List<String> cands = new ArrayList<>();
        for (String w : pool) {
            if (!w.equals(pl) && norm(w).startsWith(n)) cands.add(w);
        }
        int size = base.get(l).size();
        Map<String, Integer> r = rank.get(l);
        Map<String, Double> sc = new HashMap<>();
        for (String w : cands) {
            Integer ri = r.get(w);
            Integer uc = u.get(w);
            double s = (uc != null ? uc * 4.0 : 0)
                + (ri != null ? 12.0 * (1 - ri / (double) size) : 0)
                + (biSet.contains(w) ? 25 : 0)
                - (w.length() - part.length()) * 0.15;
            if (norm(w).equals(n)) s += 8; // misma palabra con tilde: "cancion" -> "canción"
            sc.put(w, s);
        }
        cands.sort((a, c) -> Double.compare(sc.get(c), sc.get(a)));
        String best = cands.size() > 0 ? fix(l, cands.get(0), part) : "";
        String second = cands.size() > 1 ? fix(l, cands.get(1), part) : "";
        if (best.isEmpty()) return new String[]{"", part, ""};
        if (pool.contains(pl)) return new String[]{best, part, second};
        return new String[]{part, best, second};
    }

    /** Copia las mayúsculas de lo que has escrito. */
    private static String fix(String l, String w, String part) {
        boolean all = part.length() > 1 && part.equals(part.toUpperCase(Locale.ROOT)) && !part.equals(part.toLowerCase(Locale.ROOT));
        if (all) return w.toUpperCase(Locale.ROOT);
        boolean first = Character.isUpperCase(part.charAt(0));
        if (first) return w.substring(0, 1).toUpperCase(Locale.ROOT) + w.substring(1);
        if (l.equals("en") && (w.equals("i") || w.startsWith("i'"))) return "I" + w.substring(1);
        return w;
    }

    void learn(String l, String word, String prev) {
        String w = word.toLowerCase(Locale.ROOT);
        if (w.length() < 2 || w.length() > 30) return;
        Map<String, Integer> u = user.get(l);
        if (u.size() > 4000 && !u.containsKey(w)) return;
        Integer c = u.get(w);
        u.put(w, c == null ? 1 : c + 1);
        Map<String, Map<String, Integer>> bi = userBi.get(l);
        if (!prev.isEmpty() && bi.size() < 4000) {
            Map<String, Integer> m = bi.get(prev);
            if (m == null) { m = new HashMap<>(); bi.put(prev, m); }
            Integer bc = m.get(w);
            m.put(w, bc == null ? 1 : bc + 1);
        }
        try {
            JSONObject bo = new JSONObject();
            for (Map.Entry<String, Map<String, Integer>> e : bi.entrySet()) {
                bo.put(e.getKey(), new JSONObject(e.getValue()));
            }
            prefs.edit()
                .putString("u_" + l, new JSONObject(u).toString())
                .putString("b_" + l, bo.toString())
                .apply();
        } catch (Exception ignored) { }
    }
}

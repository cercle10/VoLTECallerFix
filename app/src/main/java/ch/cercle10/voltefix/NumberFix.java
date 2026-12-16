package ch.cercle10.voltefix;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Supprime le numéro du destinataire ajouté au numéro de l'appelant (bug VoLTE). */
public final class NumberFix {
    // Paramètre URI ";phone-context=..." (jusqu'au prochain ';', '@', '>' ou la fin)
    private static final Pattern PHONE_CONTEXT =
            Pattern.compile(";phone-context=[^;@>]*", Pattern.CASE_INSENSITIVE);
    // "+41215550101&+41795550199", "+41215550101+41795550199", "0215550101&0795550199"
    //   -> on garde le premier numéro (et ce qui suit le dernier, ex. "@domaine")
    private static final Pattern DOUBLE =
            Pattern.compile("^(.*?\\+?\\d{4,15})(?:[&,|]?\\+\\d{4,15}|&\\d{4,15})+(.*)$", Pattern.DOTALL);

    private NumberFix() {}

    /** Valeur qui mérite d'être tracée (deux '+' ou un phone-context). */
    public static boolean suspicious(String s) {
        if (s == null) return false;
        int first = s.indexOf('+');
        return (first >= 0 && s.indexOf('+', first + 1) >= 0)
                || s.indexOf('&') >= 0
                || s.toLowerCase().contains("phone-context");
    }

    public static String fix(String s) {
        if (s == null) return null;
        String r = s;
        if (r.toLowerCase().contains("phone-context")) {
            r = PHONE_CONTEXT.matcher(r).replaceAll("");
        }
        int first = r.indexOf('+');
        if ((first >= 0 && r.indexOf('+', first + 1) >= 0) || r.indexOf('&') >= 0) {
            Matcher m = DOUBLE.matcher(r);
            if (m.matches()) r = m.group(1) + m.group(2);
        }
        return r;
    }
}

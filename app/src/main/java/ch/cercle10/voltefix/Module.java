package ch.cercle10.voltefix;

import android.net.Uri;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * VoLTE Caller ID Fix v1.3 (silencieux) : seules les erreurs sont journalisées,
 * aucun numéro de téléphone n'est écrit dans les journaux.
 */
public class Module implements IXposedHookLoadPackage {
    private static final String TAG = "VoLTECallerFix: ";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lp) throws Throwable {
        if (!"com.android.phone".equals(lp.packageName)) return;

        // 1) Identité de l'appelant lue depuis la pile IMS (extra "oi", etc.)
        XC_MethodHook extraHook = new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam p) {
                Object r = p.getResult();
                if (!(r instanceof String)) return;
                String s = (String) r;
                if (!NumberFix.suspicious(s)) return;
                String f = NumberFix.fix(s);
                if (!f.equals(s)) p.setResult(f);
            }
        };
        hook(lp.classLoader, "android.telephony.ims.ImsCallProfile", "getCallExtra",
                String.class, String.class, extraHook);
        hook(lp.classLoader, "android.telephony.ims.ImsCallProfile", "getCallExtra",
                String.class, extraHook);

        // 2) Filet de sécurité : numéro transmis à Telecom (écran d'appel, journal, notifications)
        XC_MethodHook addressHook = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam p) {
                Object a = p.args[0];
                if (!(a instanceof Uri)) return;
                Uri uri = (Uri) a;
                String ssp = uri.getSchemeSpecificPart();
                if (!NumberFix.suspicious(ssp)) return;
                String f = NumberFix.fix(ssp);
                if (!f.equals(ssp)) p.args[0] = Uri.fromParts(uri.getScheme(), f, null);
            }
        };
        hook(lp.classLoader, "android.telecom.Connection", "setAddress",
                "android.net.Uri", int.class, addressHook);
    }

    private static void hook(ClassLoader cl, String cls, String method, Object... argsAndCallback) {
        try {
            XposedHelpers.findAndHookMethod(cls, cl, method, argsAndCallback);
        } catch (Throwable t) {
            XposedBridge.log(TAG + "hook impossible " + cls + "." + method + " : " + t);
        }
    }
}

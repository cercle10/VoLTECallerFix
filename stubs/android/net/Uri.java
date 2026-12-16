package android.net;
public abstract class Uri {
    public abstract String getScheme();
    public abstract String getSchemeSpecificPart();
    public static Uri fromParts(String scheme, String ssp, String fragment) { throw new RuntimeException("stub"); }
}

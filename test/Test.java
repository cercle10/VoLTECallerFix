public class Test {
  public static void main(String[] a) {
    String[][] cases = {
      {"+41215550101+41795550199", "+41215550101"},
      {"+41215550101;phone-context=+41795550199", "+41215550101"},
      {"tel:+41215550101;phone-context=+41795550199", "tel:+41215550101"},
      {"sip:+41215550101;phone-context=+41795550199@ims.swisscom.ch;user=phone", "sip:+41215550101@ims.swisscom.ch;user=phone"},
      {"0215550101;phone-context=+41795550199", "0215550101"},
      {"sip:+41215550101+41795550199@ims.swisscom.ch;user=phone", "sip:+41215550101@ims.swisscom.ch;user=phone"},
      {"+41215550101&+41795550199", "+41215550101"},
      {"tel:+41215550101&+41795550199", "tel:+41215550101"},
      {"0215550101&0795550199", "0215550101"},
      {"+41215550101&+41795550199&+41795550199", "+41215550101"},
      {"sip:+41215550101&+41795550199@ims.swisscom.ch;user=phone", "sip:+41215550101@ims.swisscom.ch;user=phone"},
      {"+41215550101", "+41215550101"},
      {"+41 21 555 01 01", "+41 21 555 01 01"},
      {"Tom & Jerry", "Tom & Jerry"},
      {"0215550101", "0215550101"},
      {"Jean Dupont", "Jean Dupont"},
      {"", ""},
    };
    int bad=0;
    for (String[] c : cases) { String r = ch.cercle10.voltefix.NumberFix.fix(c[0]); boolean ok=r.equals(c[1]); if(!ok)bad++; System.out.println((ok?"OK   ":"FAIL ")+c[0]+" -> "+r); }
    System.exit(bad);
  }
}

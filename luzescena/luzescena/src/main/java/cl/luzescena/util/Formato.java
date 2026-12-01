package cl.luzescena.util;

import java.util.Locale;

public final class Formato {
    private Formato() {
    }

    /** Entrega un monto en pesos chilenos, por ejemplo 12000 -> "$12.000". */
    public static String pesos(int monto) {
        return "$" + String.format(Locale.US, "%,d", monto).replace(',', '.');
    }
}

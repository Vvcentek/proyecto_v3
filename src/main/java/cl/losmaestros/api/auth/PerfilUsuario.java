package cl.losmaestros.api.auth;

import cl.losmaestros.api.common.ApiException;
import java.util.Locale;

// Normaliza los campos opcionales y verifica el digito del RUN chileno por modulo 11.
public final class PerfilUsuario {
    private PerfilUsuario() {}

    public static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public static String normalizarRun(String valor) {
        String run = textoOpcional(valor);
        if (run == null) return null;
        if (!run.matches("(?:[1-9][0-9]{0,7}|[1-9][0-9]{0,2}(?:\\.[0-9]{3}){1,2})-?[0-9Kk]")) {
            throw ApiException.badRequest("El RUN no tiene un formato valido.");
        }
        run = run.replace(".", "").replace("-", "").toUpperCase(Locale.ROOT);
        if (!run.matches("[1-9][0-9]{0,7}[0-9K]")) throw ApiException.badRequest("El RUN no tiene un formato valido.");
        int suma = 0, factor = 2;
        for (int i = run.length() - 2; i >= 0; i--) {
            suma += (run.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resultado = 11 - suma % 11;
        char digito = resultado == 11 ? '0' : resultado == 10 ? 'K' : (char) ('0' + resultado);
        if (run.charAt(run.length() - 1) != digito) throw ApiException.badRequest("El digito verificador del RUN no es valido.");
        return run;
    }
}

package utils;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;

public class FechaUtils {

    // Formato estricto: dos digitos para dia y mes, cuatro para el anio
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // Convierte el Date que guarda Mongo en un LocalDate
    public static LocalDate aLocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        return fecha.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
    }

    // Convierte un LocalDate en el Date que se guarda en Mongo (00:00 UTC)
    public static Date aDate(LocalDate fecha) {
        if (fecha == null) {
            return null;
        }
        return Date.from(fecha.atStartOfDay(ZoneOffset.UTC).toInstant());
    }

    public static String formatear(LocalDate fecha) {
        if (fecha == null) {
            return "";
        }
        return fecha.format(FORMATO);
    }

    // Devuelve null si el texto no es una fecha valida
    public static LocalDate parsear(String texto) {
        try {
            return LocalDate.parse(texto, FORMATO);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
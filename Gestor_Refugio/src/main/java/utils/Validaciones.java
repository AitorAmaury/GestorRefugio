package utils;

public class Validaciones {

    public static boolean esTextoValido(String texto) {
        if (texto == null) {
            return false;
        }
        if (texto.trim().isEmpty()) {
            return false;
        }
        if (texto.length() > 100) {
            return false;
        }
        return true;
    }

    // Una letra, siete numeros y un numero o letra de control
    public static boolean esCifValido(String cif) {
        if (cif == null) {
            return false;
        }
        return cif.matches("[A-Za-z][0-9]{7}[0-9A-Za-z]");
    }

    public static boolean esCodigoPostalValido(String codigoPostal) {
        if (codigoPostal == null) {
            return false;
        }
        return codigoPostal.matches("[0-9]{5}");
    }

    public static boolean esTelefonoValido(String telefono) {
        if (telefono == null) {
            return false;
        }
        return telefono.matches("[0-9]{9}");
    }

    public static boolean esEmailValido(String email) {
        if (email == null) {
            return false;
        }
        return email.matches("^[A-Za-z0-9._+-]+@[A-Za-z0-9-]+\\.[A-Za-z0-9.-]+$");
    }
}
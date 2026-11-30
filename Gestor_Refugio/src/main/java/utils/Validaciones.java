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

    public static boolean esSexoValido(String sexo) {
        if (sexo == null) {
            return false;
        }
        if (sexo.equalsIgnoreCase("Macho")) {
            return true;
        }
        if (sexo.equalsIgnoreCase("Hembra")) {
            return true;
        }
        return false;
    }

    public static boolean esEdadValida(int edad) {
        if (edad < 0) {
            return false;
        }
        if (edad > 40) {
            return false;
        }
        return true;
    }

    public static boolean esDniNieValido(String documento) {
        if (documento == null) {
            return false;
        }

        String texto = documento.toUpperCase();
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";

        if (texto.matches("[0-9]{8}[A-Z]")) {
            int numero = Integer.parseInt(texto.substring(0, 8));
            char letraCorrecta = letras.charAt(numero % 23);
            if (texto.charAt(8) == letraCorrecta) {
                return true;
            }
            return false;
        }

        if (texto.matches("[XYZ][0-9]{7}[A-Z]")) {
            // En el NIE la letra inicial se sustituye por un numero: X=0, Y=1, Z=2
            String primerNumero = "0";
            if (texto.charAt(0) == 'Y') {
                primerNumero = "1";
            }
            if (texto.charAt(0) == 'Z') {
                primerNumero = "2";
            }
            int numero = Integer.parseInt(primerNumero + texto.substring(1, 8));
            char letraCorrecta = letras.charAt(numero % 23);
            if (texto.charAt(8) == letraCorrecta) {
                return true;
            }
            return false;
        }

        return false;
    }
}
import conexion.ConexionMongo;
import menu.MenuPrincipal;
import utils.CargadorDatos;

public class Main {

    public static void main(String[] args) {
        ConexionMongo conexion = ConexionMongo.getInstancia();

        if (conexion.probarConexion()) {
            try {
                CargadorDatos.cargarDatosIniciales();

                MenuPrincipal menu = new MenuPrincipal();
                menu.iniciar();
            } catch (RuntimeException e) {
                System.out.println("Error inesperado, la aplicacion se cerrara: " + e.getMessage());
            }
        } else {
            System.out.println("La aplicacion no puede continuar sin la base de datos");
        }

        conexion.cerrar();
    }
}
import conexion.ConexionMongo;
import menu.MenuPrincipal;
import utils.CargadorDatos;

public class Main {

    public static void main(String[] args) {
        ConexionMongo conexion = ConexionMongo.getInstancia();

        if (conexion.probarConexion()) {
            CargadorDatos.cargarDatosIniciales();

            MenuPrincipal menu = new MenuPrincipal();
            menu.iniciar();
        } else {
            System.out.println("La aplicacion no puede continuar sin la base de datos");
        }

        conexion.cerrar();
    }
}
//comprobar el ejecutable y seguir haciendo
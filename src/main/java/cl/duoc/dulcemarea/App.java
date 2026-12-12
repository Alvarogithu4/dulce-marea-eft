package cl.duoc.dulcemarea;

import cl.duoc.dulcemarea.conexion.ConexionBD;
import cl.duoc.dulcemarea.controller.MainController;
import cl.duoc.dulcemarea.dao.ClienteDAOImpl;
import cl.duoc.dulcemarea.dao.PedidoDAOImpl;
import cl.duoc.dulcemarea.repository.ClienteRepository;
import cl.duoc.dulcemarea.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Clase principal JavaFX de Pastelería Dulce Marea.
 * Es el único punto de la aplicación que instancia las implementaciones concretas del DAO
 * y las inyecta en los repositorios, manteniendo desacoplados los controladores.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        PedidoRepository pedidoRepository = new PedidoRepository(new PedidoDAOImpl());
        ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAOImpl());

        if (!ConexionBD.probarConexion()) {
            Alert aviso = new Alert(Alert.AlertType.ERROR);
            aviso.setTitle("Base de datos");
            aviso.setHeaderText("No se pudo conectar a la base de datos MySQL");
            aviso.setContentText(
                    "Verifica que el servicio MySQL esté activo, que el script scripts/dulce_marea_mysql.sql "
                            + "haya sido ejecutado y que el usuario/clave en ConexionBD.java sean correctos.");
            aviso.showAndWait();
        }

        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(pedidoRepository, clienteRepository));

        Scene scene = new Scene(loader.load());
        stage.setTitle("Pastelería Dulce Marea — Gestión de pedidos por encargo");
        stage.setMinWidth(1180);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

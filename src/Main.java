
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Database.initialize();

        Parent root = FXMLLoader.load(
                getClass().getResource("/view/LoginView.fxml")
        );

        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Apex Bank - Banking System");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}



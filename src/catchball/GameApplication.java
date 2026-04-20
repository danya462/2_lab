package catchball;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class GameApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(GameApplication.class.getResource("game-view.fxml"));
        BorderPane root = loader.load();
        GameController controller = loader.getController();

        Scene scene = new Scene(root, 900, 680);

        stage.setTitle("\u041b\u043e\u0432\u0438 \u0448\u0430\u0440\u0438\u043a");
        stage.setMinWidth(760);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();

        controller.afterStageShown();
        stage.setOnCloseRequest(event -> controller.shutdown());
    }

    public static void main(String[] args) {
        launch(args);
    }
}

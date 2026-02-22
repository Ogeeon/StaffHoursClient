package staffhours;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Optional;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/RootPane.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add("/styles.css");
        try {
            primaryStage.getIcons().add(new Image(getClass().getResource("/StaffHours.png").toExternalForm()));
        } catch (Exception e) {
            System.out.println("Failed to load application icon: " + e.getMessage());
        }
        primaryStage.setScene(scene);
        Platform.runLater(() -> primaryStage.setTitle("Ввод трудозатрат"));
        primaryStage.setOnCloseRequest(event -> {
            if (((RootPaneView) loader.getController()).haveDirtyTSRVs()) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Подтвердите выход");
                alert.setHeaderText("В таблице трудозатрат есть несохраненные данные.\nВыйти без сохранения?");
                ButtonType btnYes = new ButtonType("Да");
                ButtonType btnNo = new ButtonType("Нет");
                alert.getButtonTypes().setAll(btnYes, btnNo);
                ((Button) alert.getDialogPane().lookupButton(btnYes)).setDefaultButton(false);
                ((Button) alert.getDialogPane().lookupButton(btnNo)).setDefaultButton(true);
                Optional<ButtonType> result = alert.showAndWait();
                if (result.get() == btnNo) {
                    event.consume();
                    return;
                }
                Platform.exit();
            }
        });
        primaryStage.show();
        if (!((RootPaneView) loader.getController()).connect())
            Platform.exit();
        if (!((RootPaneView) loader.getController()).loadExecutors())
            Platform.exit();
        if (!((RootPaneView) loader.getController()).loadTasks())
            Platform.exit();
        ((RootPaneView) loader.getController()).loadTSRVs();
    }


    public static void main(String[] args) {
        launch(args);
    }
}

package edu.itc.salesreport.ui.fx;

import edu.itc.salesreport.ui.ErrorDisplay;
import edu.itc.salesreport.ui.ReportController;
import edu.itc.salesreport.ui.SalesModel;
import edu.itc.salesreport.ui.mvp.ReportPresenter;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.Clock;

public class ReportMvpApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SalesModel model = new SalesModel();
        FxReportScreen screen = new FxReportScreen();

        Path dataDir = Path.of("data");
        Clock clock = Clock.systemDefaultZone();

        ErrorDisplay errors = new ErrorDisplay() {
            @Override
            public void showError(String message) {
                screen.showError(message);
            }

            @Override
            public void clearError() {
                screen.showError("");
            }
        };
        ReportController controller = new ReportController(model, dataDir, clock, errors);
        ReportPresenter presenter = new ReportPresenter(model, screen, controller);
        model.addListener(presenter);
        screen.attach(presenter);

        presenter.monthEntered("2026-09");

        Scene scene = new Scene(screen, 1024, 680);
        primaryStage.setTitle("Angkor Mart Monthly Sales Report (MVP Passive View)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


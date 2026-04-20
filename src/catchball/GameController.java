package catchball;

import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class GameController {
    private static final String SCORE_PREFIX = "\u0421\u0447\u0435\u0442: ";
    private static final String STATUS_ACTIVE = "\u0421\u0442\u0430\u0442\u0443\u0441: \u0430\u043a\u0442\u0438\u0432\u043d\u0430";
    private static final String STATUS_PAUSE = "\u0421\u0442\u0430\u0442\u0443\u0441: \u043f\u0430\u0443\u0437\u0430";
    private static final String TRAJECTORY_PREFIX = "\u0422\u0440\u0430\u0435\u043a\u0442\u043e\u0440\u0438\u044f: ";

    @FXML
    private Pane gamePane;

    @FXML
    private Circle ball;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label modeLabel;

    @FXML
    private Label speedValueLabel;

    @FXML
    private Slider speedSlider;

    private final GameModel gameModel = new GameModel();
    private final PauseTransition singleClickDelay = new PauseTransition(Duration.millis(220));

    @FXML
    private void initialize() {
        ball.centerXProperty().bind(gameModel.ballXProperty());
        ball.centerYProperty().bind(gameModel.ballYProperty());

        scoreLabel.textProperty().bind(Bindings.concat(SCORE_PREFIX, gameModel.scoreProperty()));
        statusLabel.textProperty().bind(
                Bindings.when(gameModel.gameActiveProperty())
                        .then(STATUS_ACTIVE)
                        .otherwise(STATUS_PAUSE)
        );
        modeLabel.textProperty().bind(
                Bindings.createStringBinding(
                        () -> TRAJECTORY_PREFIX + gameModel.getMovementMode().getTitle(),
                        gameModel.movementModeProperty()
                )
        );
        speedValueLabel.textProperty().bind(
                Bindings.createStringBinding(
                        () -> Integer.toString(gameModel.getBallSpeed()),
                        gameModel.ballSpeedProperty()
                )
        );

        speedSlider.setValue(gameModel.getBallSpeed());
        speedSlider.valueProperty().addListener((observable, oldValue, newValue) ->
                gameModel.setBallSpeed((int) Math.round(newValue.doubleValue()))
        );

        gamePane.widthProperty().addListener((observable, oldValue, newValue) ->
                gameModel.setPlayArea(newValue.doubleValue(), gamePane.getHeight())
        );
        gamePane.heightProperty().addListener((observable, oldValue, newValue) ->
                gameModel.setPlayArea(gamePane.getWidth(), newValue.doubleValue())
        );
    }

    public void afterStageShown() {
        gameModel.setPlayArea(gamePane.getWidth(), gamePane.getHeight());
        gameModel.startNewGame();
        gameModel.startGameLoop();
    }

    public void shutdown() {
        gameModel.stopGameLoop();
    }

    @FXML
    private void handleGameClick(MouseEvent event) {
        double clickX = event.getX();
        double clickY = event.getY();
        boolean ballHit = gameModel.isBallHit(clickX, clickY);

        if (event.getClickCount() >= 2) {
            singleClickDelay.stop();

            if (ballHit) {
                gameModel.togglePause();
            } else {
                gameModel.toggleMovementMode();
            }

            event.consume();
            return;
        }

        if (!ballHit) {
            return;
        }

        singleClickDelay.stop();
        singleClickDelay.setOnFinished(actionEvent -> gameModel.registerBallHit());
        singleClickDelay.playFromStart();
        event.consume();
    }

    @FXML
    private void handleMouseMove(MouseEvent event) {
        gameModel.reactToCursor(event.getX(), event.getY());
    }

    @FXML
    private void handleNewGame() {
        singleClickDelay.stop();
        gameModel.startNewGame();
    }
}

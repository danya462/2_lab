package catchball;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class GameModel {
    public static final double BALL_RADIUS = 30.0;

    private static final double MIN_AREA_SIZE = BALL_RADIUS * 2 + 40.0;
    private static final double RANDOM_VELOCITY_LIMIT = 8.0;
    private static final double RANDOM_JITTER = 0.35;
    private static final double FLEE_DISTANCE = 140.0;
    private static final double FLEE_PUSH = 3.4;
    private static final double WAVE_AMPLITUDE = 100.0;

    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private final BooleanProperty gameActive = new SimpleBooleanProperty(true);
    private final IntegerProperty ballSpeed = new SimpleIntegerProperty(45);
    private final DoubleProperty ballX = new SimpleDoubleProperty(BALL_RADIUS + 120.0);
    private final DoubleProperty ballY = new SimpleDoubleProperty(BALL_RADIUS + 120.0);
    private final ObjectProperty<MovementMode> movementMode =
            new SimpleObjectProperty<MovementMode>(MovementMode.RANDOM);

    private final Random random = new Random();

    private Timer timer;
    private double areaWidth = 800.0;
    private double areaHeight = 560.0;
    private double velocityX = 4.5;
    private double velocityY = 3.2;
    private double waveDirection = 1.0;

    public GameModel() {
        ballSpeed.addListener((observable, oldValue, newValue) -> {
            if (timer != null) {
                restartTimer();
            }
        });
    }

    public IntegerProperty scoreProperty() {
        return score;
    }

    public BooleanProperty gameActiveProperty() {
        return gameActive;
    }

    public IntegerProperty ballSpeedProperty() {
        return ballSpeed;
    }

    public DoubleProperty ballXProperty() {
        return ballX;
    }

    public DoubleProperty ballYProperty() {
        return ballY;
    }

    public ObjectProperty<MovementMode> movementModeProperty() {
        return movementMode;
    }

    public int getBallSpeed() {
        return ballSpeed.get();
    }

    public MovementMode getMovementMode() {
        return movementMode.get();
    }

    public void setBallSpeed(int speedMillis) {
        int clampedSpeed = Math.max(15, Math.min(90, speedMillis));
        ballSpeed.set(clampedSpeed);
    }

    public void setPlayArea(double width, double height) {
        areaWidth = Math.max(width, MIN_AREA_SIZE);
        areaHeight = Math.max(height, MIN_AREA_SIZE);

        if (movementMode.get() == MovementMode.WAVE) {
            setWavePosition(ballX.get());
        } else {
            setBallPosition(ballX.get(), ballY.get());
        }
    }

    public void startGameLoop() {
        restartTimer();
    }

    public void stopGameLoop() {
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
        }
    }

    public void startNewGame() {
        score.set(0);
        gameActive.set(true);
        movementMode.set(MovementMode.RANDOM);
        randomizeVelocity();
        setBallPosition(areaWidth / 2.0, areaHeight / 2.0);
    }

    public void togglePause() {
        gameActive.set(!gameActive.get());
    }

    public void toggleMovementMode() {
        if (movementMode.get() == MovementMode.RANDOM) {
            movementMode.set(MovementMode.WAVE);
            waveDirection = velocityX >= 0 ? 1.0 : -1.0;
            setWavePosition(ballX.get());
        } else {
            movementMode.set(MovementMode.RANDOM);
            randomizeVelocity();
        }
    }

    public boolean isBallHit(double x, double y) {
        double dx = x - ballX.get();
        double dy = y - ballY.get();
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= BALL_RADIUS;
    }

    public void registerBallHit() {
        if (!gameActive.get()) {
            return;
        }

        score.set(score.get() + 1);
        moveBallToRandomPosition();
        randomizeVelocity();
    }

    public void reactToCursor(double mouseX, double mouseY) {
        if (!gameActive.get()) {
            return;
        }

        double dx = ballX.get() - mouseX;
        double dy = ballY.get() - mouseY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0.0 || distance > FLEE_DISTANCE) {
            return;
        }

        double factor = (FLEE_DISTANCE - distance) / FLEE_DISTANCE;

        if (movementMode.get() == MovementMode.RANDOM) {
            velocityX += (dx / distance) * FLEE_PUSH * factor;
            velocityY += (dy / distance) * FLEE_PUSH * factor;
            limitRandomVelocity();
        } else {
            waveDirection = dx >= 0 ? 1.0 : -1.0;
            double escapedX = ballX.get() + waveDirection * (18.0 * factor + 4.0);
            setWavePosition(escapedX);
        }
    }

    private void restartTimer() {
        stopGameLoop();
        timer = new Timer("GameTimer", true);

        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> updateBallPosition());
            }
        };

        timer.scheduleAtFixedRate(task, 0L, ballSpeed.get());
    }

    private void updateBallPosition() {
        if (!gameActive.get()) {
            return;
        }

        if (movementMode.get() == MovementMode.RANDOM) {
            moveRandomly();
        } else {
            moveInWave();
        }
    }

    private void moveRandomly() {
        velocityX += random.nextDouble() * (2 * RANDOM_JITTER) - RANDOM_JITTER;
        velocityY += random.nextDouble() * (2 * RANDOM_JITTER) - RANDOM_JITTER;
        limitRandomVelocity();

        double nextX = ballX.get() + velocityX;
        double nextY = ballY.get() + velocityY;

        if (nextX <= BALL_RADIUS || nextX >= areaWidth - BALL_RADIUS) {
            velocityX = -velocityX;
            nextX = clampX(nextX);
        }

        if (nextY <= BALL_RADIUS || nextY >= areaHeight - BALL_RADIUS) {
            velocityY = -velocityY;
            nextY = clampY(nextY);
        }

        setBallPosition(nextX, nextY);
    }

    private void moveInWave() {
        double step = Math.max(4.0, 300.0 / ballSpeed.get());
        double nextX = ballX.get() + waveDirection * step;

        if (nextX <= BALL_RADIUS || nextX >= areaWidth - BALL_RADIUS) {
            waveDirection = -waveDirection;
            nextX = clampX(nextX);
        }

        setWavePosition(nextX);
    }

    private void setWavePosition(double x) {
        double clampedX = clampX(x);
        double middleY = areaHeight / 2.0;
        double amplitudeLimit = Math.max(0.0, middleY - BALL_RADIUS - 12.0);
        double amplitude = Math.min(WAVE_AMPLITUDE, amplitudeLimit);
        double newY = middleY + amplitude * Math.sin(clampedX / 50.0);
        setBallPosition(clampedX, newY);
    }

    private void moveBallToRandomPosition() {
        double newX = BALL_RADIUS + random.nextDouble() * (areaWidth - 2 * BALL_RADIUS);

        if (movementMode.get() == MovementMode.WAVE) {
            setWavePosition(newX);
            return;
        }

        double newY = BALL_RADIUS + random.nextDouble() * (areaHeight - 2 * BALL_RADIUS);
        setBallPosition(newX, newY);
    }

    private void randomizeVelocity() {
        velocityX = randomDirection(3.5, 6.0);
        velocityY = randomDirection(2.5, 5.5);
        waveDirection = velocityX >= 0 ? 1.0 : -1.0;
    }

    private double randomDirection(double min, double max) {
        double value = min + random.nextDouble() * (max - min);
        return random.nextBoolean() ? value : -value;
    }

    private void limitRandomVelocity() {
        double currentSpeed = Math.sqrt(velocityX * velocityX + velocityY * velocityY);

        if (currentSpeed > RANDOM_VELOCITY_LIMIT) {
            double factor = RANDOM_VELOCITY_LIMIT / currentSpeed;
            velocityX *= factor;
            velocityY *= factor;
        }
    }

    private void setBallPosition(double x, double y) {
        ballX.set(clampX(x));
        ballY.set(clampY(y));
    }

    private double clampX(double x) {
        return Math.max(BALL_RADIUS, Math.min(x, areaWidth - BALL_RADIUS));
    }

    private double clampY(double y) {
        return Math.max(BALL_RADIUS, Math.min(y, areaHeight - BALL_RADIUS));
    }
}

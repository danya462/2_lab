package catchball;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JOptionPane;

public final class GameIdeLauncher {
    private static final String[] JAVA8_CANDIDATES = {
            "C:\\Program Files\\Java\\jre1.8.0_51\\bin\\java.exe",
            "C:\\ProgramData\\Oracle\\Java\\javapath\\java.exe"
    };

    private GameIdeLauncher() {
    }

    public static void main(String[] args) {
        if (isJava8Runtime()) {
            GameApplication.main(args);
            return;
        }

        try {
            launchOnJava8(args);
        } catch (IOException exception) {
            showLaunchError(exception);
            throw new RuntimeException("Failed to start the game from IDE.", exception);
        }
    }

    private static boolean isJava8Runtime() {
        String version = System.getProperty("java.specification.version", "");
        return version.startsWith("1.8");
    }

    private static void launchOnJava8(String[] args) throws IOException {
        String java8Path = findExistingPath(JAVA8_CANDIDATES);

        if (java8Path == null) {
            throw new IOException("Java 8 runtime was not found on this machine.");
        }

        List<String> command = new ArrayList<String>();
        command.add(java8Path);
        command.add("-Dfile.encoding=UTF-8");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("catchball.GameApplication");
        command.addAll(Arrays.asList(args));

        Process process = new ProcessBuilder(command)
                .directory(new File(System.getProperty("user.dir")))
                .inheritIO()
                .start();

        try {
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("Java 8 process finished with exit code " + exitCode + ".");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("IDE launch was interrupted.", exception);
        }
    }

    private static String findExistingPath(String[] candidates) {
        for (String candidate : candidates) {
            if (new File(candidate).exists()) {
                return candidate;
            }
        }

        return null;
    }

    private static void showLaunchError(IOException exception) {
        JOptionPane.showMessageDialog(
                null,
                "Could not start the game from IDE.\n" +
                        "Make sure Java 8 runtime is installed.\n\n" +
                        exception.getMessage(),
                "CatchBall IDE launch error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

package com.duongzx.commandlog;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandLogClient implements ClientModInitializer {
    private static final Pattern[] COMMAND_PATTERNS = new Pattern[] {
            Pattern.compile("^\\s*(?:\\[[^\\]\\r\\n]{1,40}\\]\\s*)?<?([A-Za-z0-9_]{1,16})>?\\s*(?::|->)\\s*(/\\S.*)$"),
            Pattern.compile("^\\s*(?:\\[[^\\]\\r\\n]{1,40}\\]\\s*)?<?([A-Za-z0-9_]{1,16})>?\\s+(?:executed|used|issued|ran|performed)\\s+(?:a\\s+|the\\s+)?(?:server\\s+)?command\\s*:?\\s*(/\\S.*)$")
    };
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static Path receivedDirectory;
    private static Path parsedDirectory;

    @Override
    public void onInitializeClient() {
        Path config = MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("commandlog");
        receivedDirectory = config.resolve("received");
        parsedDirectory = config.resolve("logs");
        try {
            Files.createDirectories(receivedDirectory);
            Files.createDirectories(parsedDirectory);
        } catch (IOException e) {
            System.err.println("[CommandLog] Could not create log directories: " + e.getMessage());
        }
        System.out.println("[CommandLog] Initialized. Recording only messages delivered to this client.");
    }

    public static void onIncomingGameMessage(Text message) {
        if (message == null || receivedDirectory == null || parsedDirectory == null) return;

        LocalDateTime now = LocalDateTime.now();
        String timestamp = now.format(TIME);
        String date = now.toLocalDate().toString();
        String server = getServerAddress();
        String raw = message.getString();

        append(receivedDirectory.resolve(date + ".txt"),
                "[" + timestamp + "] [" + server + "] " + raw.replace("\r", "\\r").replace("\n", "\\n"));

        for (String line : raw.split("\\r?\\n")) {
            String parsed = parseCommandLog(line);
            if (parsed != null) {
                append(parsedDirectory.resolve(date + ".log"),
                        "[" + timestamp + "] [" + server + "] " + parsed);
            }
        }
    }

    private static String parseCommandLog(String line) {
        for (Pattern pattern : COMMAND_PATTERNS) {
            Matcher matcher = pattern.matcher(line);
            if (matcher.matches()) return matcher.group(1) + ": " + matcher.group(2);
        }
        return null;
    }

    private static String getServerAddress() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getCurrentServerEntry() == null) return "singleplayer/unknown";
        return client.getCurrentServerEntry().address;
    }

    private static void append(Path file, String line) {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND)) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[CommandLog] Could not write log: " + e.getMessage());
        }
    }
}

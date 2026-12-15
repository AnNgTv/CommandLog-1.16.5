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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandLogClient implements ClientModInitializer {
    private static final Pattern COMMAND_LINE =
            Pattern.compile("^\\s*([A-Za-z0-9_]{1,16})\\s*:\\s*(/\\S.*)$");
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
        System.out.println("[CommandLog] Client logger initialized. Only messages delivered to this client can be recorded.");
    }

    public static void onIncomingGameMessage(Text message) {
        if (message == null) return;
        String raw = message.getString();
        String timestamp = LocalDateTime.now().format(TIME);
        String server = getServerAddress();
        append(receivedDirectory.resolve(LocalDate.now() + ".txt"),
                "[" + timestamp + "] [" + server + "] " + raw);

        Matcher matcher = COMMAND_LINE.matcher(raw);
        if (matcher.matches()) {
            append(parsedDirectory.resolve(LocalDate.now() + ".log"),
                    "[" + timestamp + "] [" + server + "] " + matcher.group(1) + ": " + matcher.group(2));
        }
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

package com.uprfvx.random.gamedata;

import com.uprfvx.romio.RootPath;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Reads data/national_dex.csv beside the release. Columns are game name, display name, National Dex ID,
 * generation, and game-specific species ID. The game column must match {@code RomHandler.getROMName()}.
 */
public final class NationalDexDatabase {
    private static final String DEFAULT_FILE = "data/national_dex.csv";
    private static final List<String> HEADER =
            List.of("game", "name", "national_dex_id", "generation", "game_species_id");

    public record Entry(String game, String name, int nationalDexId, int generation, int gameSpeciesId) {}

    private NationalDexDatabase() {}

    public static Path defaultPath() {
        return Path.of(RootPath.path, DEFAULT_FILE);
    }

    public static List<Entry> read(Path path) throws IOException {
        List<Entry> entries = new ArrayList<>();
        Set<String> keys = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            List<String> columns;
            try {
                columns = header == null ? List.of() : parseCsvLine(header);
            } catch (IllegalArgumentException ex) {
                throw new IOException("Invalid National Dex database header.", ex);
            }
            if (!columns.equals(HEADER)) {
                throw new IOException("Expected CSV header: " + String.join(",", HEADER));
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                List<String> fields;
                try {
                    fields = parseCsvLine(line);
                    if (fields.size() != HEADER.size()) {
                        throw new IllegalArgumentException("Expected " + HEADER.size() + " columns.");
                    }
                    String game = fields.get(0).trim();
                    String name = fields.get(1).trim();
                    int nationalDexId = Integer.parseInt(fields.get(2).trim());
                    int generation = Integer.parseInt(fields.get(3).trim());
                    int gameSpeciesId = Integer.parseInt(fields.get(4).trim());
                    if (game.isEmpty() || name.isEmpty()) {
                        throw new IllegalArgumentException("Game and Pokémon name must not be empty.");
                    }
                    if (nationalDexId < 1 || nationalDexId > 1025) {
                        throw new IllegalArgumentException("National Dex ID must be between 1 and 1025.");
                    }
                    if (generation < 1 || generation > 9) {
                        throw new IllegalArgumentException("Generation must be between 1 and 9.");
                    }
                    if (gameSpeciesId < 0) {
                        throw new IllegalArgumentException("Game-specific species ID must not be negative.");
                    }

                    String key = game + '\0' + nationalDexId;
                    if (!keys.add(key)) {
                        throw new IllegalArgumentException("Duplicate game and National Dex ID.");
                    }
                    entries.add(new Entry(game, name, nationalDexId, generation, gameSpeciesId));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Invalid National Dex database row " + lineNumber + ": " + ex.getMessage(), ex);
                }
            }
        }

        entries.sort(Comparator.comparing(Entry::game).thenComparingInt(Entry::nationalDexId));
        return List.copyOf(entries);
    }

    public static List<Entry> entriesForGame(List<Entry> entries, String game) {
        String canonicalGame = canonicalGameName(game);
        return entries.stream()
                .filter(entry -> canonicalGameName(entry.game()).equals(canonicalGame))
                .toList();
    }

    private static String canonicalGameName(String game) {
        if (game == null) {
            return "";
        }

        String name = game.trim();
        int parenthesis = name.indexOf(" (");
        if (parenthesis >= 0) {
            name = name.substring(0, parenthesis);
        }
        int speedChoice = name.indexOf(" SpeedChoice");
        if (speedChoice >= 0) {
            name = name.substring(0, speedChoice);
        }

        if (name.equals("Pokemon Green")) {
            return "Pokemon Red";
        }
        return name;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);
            if (quoted) {
                if (current == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        quoted = false;
                        quoteClosed = true;
                    }
                } else {
                    field.append(current);
                }
            } else if (current == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (current == '"' && field.isEmpty() && !quoteClosed) {
                quoted = true;
            } else if (quoteClosed) {
                throw new IllegalArgumentException("Unexpected character after a quoted field.");
            } else {
                field.append(current);
            }
        }

        if (quoted) {
            throw new IllegalArgumentException("Unclosed quoted field.");
        }
        fields.add(field.toString());
        return fields;
    }
}

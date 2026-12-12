package com.uprfvx.random.gamedata;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NationalDexDatabaseTest {
    @TempDir
    Path tempDir;

    @Test
    void readsGameSpecificRowsAndQuotedNames() throws IOException {
        Path database = tempDir.resolve("national_dex.csv");
        Files.writeString(database, "game,name,national_dex_id,generation,game_species_id\n"
                + "\"Pokemon Test, Version\",\"Mr. \"\"Mime\"\"\",122,1,0\n");

        assertEquals(new NationalDexDatabase.Entry("Pokemon Test, Version", "Mr. \"Mime\"", 122, 1, 0),
                NationalDexDatabase.read(database).getFirst());
    }

    @Test
    void rejectsDuplicateNationalDexIdsForOneGame() throws IOException {
        Path database = tempDir.resolve("national_dex.csv");
        Files.writeString(database, """
                game,name,national_dex_id,generation,game_species_id
                Test,First,1,1,1
                Test,Duplicate,1,1,2
                """);

        assertThrows(IOException.class, () -> NationalDexDatabase.read(database));
    }

    @Test
    void matchesRomEntryNamesToCanonicalGameNames() throws IOException {
        Path database = tempDir.resolve("national_dex.csv");
        Files.writeString(database, """
                game,name,national_dex_id,generation,game_species_id
                Pokemon Red,Bulbasaur,1,1,1
                Pokemon Fire Red,Bulbasaur,1,1,1
                Pokemon Crystal,Tyranitar,248,2,248
                """);

        List<NationalDexDatabase.Entry> entries = NationalDexDatabase.read(database);
        assertEquals(1, NationalDexDatabase.entriesForGame(entries, "Pokemon Red (U)").size());
        assertEquals(1, NationalDexDatabase.entriesForGame(entries, "Pokemon Fire Red (U) 1.1").size());
        assertEquals(1, NationalDexDatabase.entriesForGame(entries, "Pokemon Crystal SpeedChoice v8").size());
        assertEquals(1, NationalDexDatabase.entriesForGame(entries, "Pokemon Green (J)").size());
    }
}

package com.uprfvx.random;

import com.uprfvx.romio.gamedata.ExpCurve;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsNationalDexTest {
    @Test
    void nationalDexSelectionSurvivesSettingsStringRoundTrip() {
        Settings original = new Settings();
        original.setRomName("Pokemon Test");
        original.setSelectedEXPCurve(ExpCurve.MEDIUM_FAST);
        original.setNationalDexLimitEnabled(true);
        original.setNationalDexAllowEvolutionaryRelatives(true);
        original.setNationalDexSpeciesIds(Set.of(1, 25, 151, 1025));

        Settings restored = Settings.fromString(original.toString());

        assertTrue(restored.isNationalDexLimitEnabled());
        assertTrue(restored.isNationalDexAllowEvolutionaryRelatives());
        assertEquals(Set.of(1, 25, 151, 1025), restored.getNationalDexSpeciesIds());
        assertEquals("Pokemon Test", restored.getRomName());
    }
}

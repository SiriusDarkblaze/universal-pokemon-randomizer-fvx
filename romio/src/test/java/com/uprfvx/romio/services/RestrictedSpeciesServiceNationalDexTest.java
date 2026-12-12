package com.uprfvx.romio.services;

import com.uprfvx.romio.gamedata.Species;
import com.uprfvx.romio.gamedata.SpeciesSet;
import com.uprfvx.romio.gamedata.Evolution;
import com.uprfvx.romio.gamedata.EvolutionType;
import com.uprfvx.romio.gamedata.GenRestrictions;
import com.uprfvx.romio.romhandlers.RomHandler;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RestrictedSpeciesServiceNationalDexTest {
    @Test
    void filtersSpeciesByNationalDexId() {
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(new Species(1), new Species(25), new Species(151)));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);

        service.setRestrictions(null, Set.of(25), true);

        assertEquals(new SpeciesSet(new Species(25)), service.getAll(false));
    }

    @Test
    void nationalDexSelectionCanIncludeEvolutionaryFamily() {
        Species eevee = new Species(133);
        Species jolteon = new Species(135);
        eevee.getEvolutionsFrom().add(new Evolution(eevee, jolteon, EvolutionType.STONE, 0));
        jolteon.getEvolutionsTo().add(new Evolution(eevee, jolteon, EvolutionType.STONE, 0));
        eevee.saveOriginalData();
        jolteon.saveOriginalData();
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(eevee, jolteon));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);

        service.setRestrictions(null, Set.of(133), true, true);

        assertEquals(new SpeciesSet(Set.of(eevee, jolteon)), service.getAll(false));
    }

    @Test
    void evolutionaryFamilyBypassesGenerationRestrictionsForNationalDexSelection() {
        Species eevee = new Species(133);
        Species jolteon = new Species(135);
        eevee.getEvolutionsFrom().add(new Evolution(eevee, jolteon, EvolutionType.STONE, 0));
        jolteon.getEvolutionsTo().add(new Evolution(eevee, jolteon, EvolutionType.STONE, 0));
        eevee.saveOriginalData();
        jolteon.saveOriginalData();
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(eevee, jolteon));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);
        GenRestrictions restrictions = new GenRestrictions();
        for (int generation = 1; generation <= GenRestrictions.MAX_GENERATION; generation++) {
            restrictions.setGenAllowed(generation, false);
        }

        service.setRestrictions(restrictions, Set.of(133), true, true);

        assertEquals(new SpeciesSet(Set.of(eevee, jolteon)), service.getAll(false));
    }

    @Test
    void evolutionaryFamilyUsesCurrentEvolutionsBeforeOriginalDataIsSaved() {
        Species rhydon = new Species(112);
        Species rhyhorn = new Species(111);
        Species rhyperior = new Species(464);
        rhyhorn.getEvolutionsFrom().add(new Evolution(rhyhorn, rhydon, EvolutionType.LEVEL, 42));
        rhydon.getEvolutionsTo().add(new Evolution(rhyhorn, rhydon, EvolutionType.LEVEL, 42));
        rhydon.getEvolutionsFrom().add(new Evolution(rhydon, rhyperior, EvolutionType.TRADE_ITEM, 0));
        rhyperior.getEvolutionsTo().add(new Evolution(rhydon, rhyperior, EvolutionType.TRADE_ITEM, 0));
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(rhyhorn, rhydon, rhyperior));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);

        service.setRestrictions(null, Set.of(112), true, true);

        assertEquals(gameSpecies, service.getAll(false));
    }

    @Test
    void noGenerationOrNationalDexSelectionUsesAllSpecies() {
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(new Species(1), new Species(25), new Species(151)));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);

        service.setRestrictions(null, Set.of(), false);

        assertEquals(gameSpecies, service.getAll(false));
    }

    @Test
    void enabledFilterWithNoSpeciesIsRejected() {
        SpeciesSet gameSpecies = new SpeciesSet(Set.of(new Species(1)));
        RomHandler handler = (RomHandler) Proxy.newProxyInstance(
                RomHandler.class.getClassLoader(),
                new Class<?>[]{RomHandler.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getSpeciesSetInclFormes" -> gameSpecies;
                    case "getAltFormes" -> new SpeciesSet();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        RestrictedSpeciesService service = new RestrictedSpeciesService(handler);

        assertThrows(IllegalArgumentException.class, () -> service.setRestrictions(null, Set.of(), true));
    }
}

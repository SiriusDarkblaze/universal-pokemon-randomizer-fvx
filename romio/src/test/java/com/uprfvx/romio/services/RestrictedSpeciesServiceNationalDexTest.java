package com.uprfvx.romio.services;

import com.uprfvx.romio.gamedata.Species;
import com.uprfvx.romio.gamedata.SpeciesSet;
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

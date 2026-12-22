package io.github.tylrex.yaranmodernarmors.armor;

import static io.github.tylrex.yaranmodernarmors.armor.ArmorCatalog.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class LoadoutTest {
    @Test void mixing() {
        var mixed = new Loadout(HEAVY, SPECIAL, SPECIAL, HEAVY, false);
        assertTrue(mixed.recovery());
        assertEquals(-.075, mixed.speed(), 1e-9);
        assertFalse(new Loadout(VISOR_BLACK, SPECIAL, SPECIAL, HEAVY, false).recovery());
        assertEquals(0, new Loadout(MODERN_1, MODERN_2, MODERN_1, MODERN_1, false).speed());
    }

    @Test void officerRejectsForeignBoots() {
        assertTrue(new Loadout(OFFICER, OFFICER, null, null, true).officer());
        assertFalse(new Loadout(OFFICER, OFFICER, null, null, false).officer());
    }
}

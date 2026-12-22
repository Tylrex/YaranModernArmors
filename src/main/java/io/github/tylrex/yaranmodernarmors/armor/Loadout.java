package io.github.tylrex.yaranmodernarmors.armor;

import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import static io.github.tylrex.yaranmodernarmors.armor.ArmorCatalog.*;

/** Missing and foreign items grant no bonus. Officer needs genuinely empty lower slots. */
public record Loadout(ArmorCatalog head, ArmorCatalog chest, ArmorCatalog legs, ArmorCatalog feet,
                      boolean lowerEmpty) {
    public boolean full(ArmorCatalog set) {
        return head == set && chest == set && legs == set && feet == set;
    }

    public boolean officer() { return head == OFFICER && chest == OFFICER && lowerEmpty; }

    public boolean recovery() {
        return special(head) && special(chest) && special(legs) && special(feet);
    }

    private static boolean special(ArmorCatalog set) { return set == SPECIAL || set == HEAVY; }

    public double speed() {
        if (full(MODERN_1)) return ServerConfig.get().modern1();
        if (full(MODERN_2)) return ServerConfig.get().modern2();
        return penalty(head) + penalty(chest) + penalty(legs) + penalty(feet);
    }

    public static double penalty(ArmorCatalog set) {
        if (set == SPECIAL) return ServerConfig.get().special() / 4;
        if (set == HEAVY) return ServerConfig.get().heavy() / 4;
        if (set == FLAME) return ServerConfig.get().flame() / 4;
        if (set == VISOR_WHITE || set == VISOR_BLACK) return ServerConfig.get().visor();
        return 0;
    }
}

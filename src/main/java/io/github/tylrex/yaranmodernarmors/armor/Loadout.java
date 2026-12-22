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
        var rules = ServerConfig.get();
        if (full(MODERN_1)) return rules.modern1();
        if (full(MODERN_2)) return rules.modern2();
        return penalty(head, rules) + penalty(chest, rules) + penalty(legs, rules) + penalty(feet, rules);
    }

    static double penalty(ArmorCatalog set, ServerConfig.Rules rules) {
        if (set == SPECIAL) return rules.special() / 4;
        if (set == HEAVY) return rules.heavy() / 4;
        if (set == FLAME) return rules.flame() / 4;
        if (set == VISOR_WHITE || set == VISOR_BLACK) return rules.visor();
        return 0;
    }
}

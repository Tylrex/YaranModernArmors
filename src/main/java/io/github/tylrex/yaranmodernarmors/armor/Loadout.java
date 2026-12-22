package io.github.tylrex.yaranmodernarmors.armor;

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
        if (full(MODERN_1)) return .05;
        if (full(MODERN_2)) return .03;
        return penalty(head) + penalty(chest) + penalty(legs) + penalty(feet);
    }

    private static double penalty(ArmorCatalog set) {
        if (set == SPECIAL) return -.05 / 4;
        if (set == HEAVY) return -.10 / 4;
        if (set == FLAME) return -.07 / 4;
        if (set == VISOR_WHITE || set == VISOR_BLACK) return -.02;
        return 0;
    }
}

package io.github.tylrex.yaranmodernarmors.armor;

import java.util.Locale;
import java.util.Map;
import net.minecraft.world.item.ArmorItem.Type;

/** Slot values follow the equipment guide, not Minecraft's enum order. */
public enum ArmorCatalog {
    FIELD_1("gear", 12, 0, 1, 5, 3, 1),
    FIELD_2("rig", 16, 0, 2, 6, 4, 2),
    MODERN_1("scout", 20, 0.5f, 1, 6, 3, 2),
    MODERN_2("guard", 24, 1, 2, 7, 5, 2),
    GHILLIE("ghillie", 10, 0, 1, 3, 2, 1),
    SPECIAL("special", 35, 2.5f, 4, 9, 7, 4),
    HEAVY("heavy", 40, 3, 4, 11, 7, 4),
    OFFICER("officer", 28, 2.5f, 3, 10, 0, 0),
    FLAME("flame", 32, 2, 3, 8, 6, 3),
    SLIT_WHITE("slit_white", 24, 1, 3, 0, 0, 0),
    SLIT_BLACK("slit_black", 24, 1, 3, 0, 0, 0),
    VISOR_WHITE("visor_white", 30, 2, 4, 0, 0, 0),
    VISOR_BLACK("visor_black", 30, 2, 4, 0, 0, 0);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final String model;
    public final int durability;
    public final float toughness;
    public final Map<Type, Integer> defense;

    ArmorCatalog(String model, int durability, float toughness, int head, int body, int legs, int feet) {
        this.model = "yara_" + model;
        this.durability = durability;
        this.toughness = toughness;
        defense = Map.of(Type.HELMET, head, Type.CHESTPLATE, body, Type.LEGGINGS, legs, Type.BOOTS, feet);
    }

    public String itemId(Type type) {
        return defense.get(Type.CHESTPLATE) == 0 ? id : id + "_" + type.getName();
    }
}

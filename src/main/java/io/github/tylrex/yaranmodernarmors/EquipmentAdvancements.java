package io.github.tylrex.yaranmodernarmors;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Award only after a server action. Data packs can remove any entry. */
public final class EquipmentAdvancements {
    private EquipmentAdvancements() {}

    public static void award(Player player, String path) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        var id = ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "equipment/" + path);
        var entry = serverPlayer.server.getAdvancements().get(id);
        if (entry != null) serverPlayer.getAdvancements().award(entry, "earned");
    }
}

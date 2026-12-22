package io.github.tylrex.yaranmodernarmors.compat.tacz;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class TaczPistols {
    private static ResourceLocation pistol(ItemStack stack) {
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) return null;
        var id = gun.getGunId(stack);
        if (id == null || id.toString().length() > 256) return null;
        return TimelessAPI.getCommonGunIndex(id).filter(index -> "pistol".equals(index.getType())).isPresent() ? id : null;
    }

    public static ResourceLocation select(Player player) {
        if (pistol(player.getMainHandItem()) != null || pistol(player.getOffhandItem()) != null) return null;
        var inventory = player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (i == inventory.selected) continue;
            var id = pistol(inventory.getItem(i));
            if (id != null) return id;
        }
        return null;
    }
}

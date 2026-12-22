package io.github.tylrex.yaranmodernarmors.compat.tacz;

import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import io.github.tylrex.yaranmodernarmors.network.HolsterView;
import io.github.tylrex.yaranmodernarmors.network.HolsterView.Anchor;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Registered only in profiles that include TaCZ. */
public final class HolsterTracker {
    private final Map<ServerPlayer, HolsterView> previous = new WeakHashMap<>();

    private HolsterView snapshot(ServerPlayer player) {
        Anchor anchor = ServerConfig.get().holster() ? HolsterView.anchorFor(player) : Anchor.NONE;
        var gun = anchor == Anchor.NONE ? null : TaczPistols.select(player);
        return new HolsterView(player.getId(), player.getUUID(), gun == null ? Anchor.NONE : anchor, gun);
    }

    private void refresh(ServerPlayer player, boolean force) {
        var view = snapshot(player);
        if (force || !view.equals(previous.get(player))) {
            previous.put(player, view);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, view);
        }
    }

    @SubscribeEvent public void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer wearer) {
            PacketDistributor.sendToPlayer(viewer, snapshot(wearer));
        }
    }

    @SubscribeEvent public void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 5 == 0
                && (HolsterView.anchorFor(player) != Anchor.NONE || previous.get(player) != null && previous.get(player).gun() != null)) {
            refresh(player, false);
        }
    }

    @SubscribeEvent public void equipment(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) refresh(player, false);
    }

    private void resend(PlayerEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) refresh(player, true);
    }

    @SubscribeEvent public void login(PlayerEvent.PlayerLoggedInEvent e) { resend(e); }
    @SubscribeEvent public void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { resend(e); }
    @SubscribeEvent public void respawn(PlayerEvent.PlayerRespawnEvent e) { resend(e); }
    @SubscribeEvent public void logout(PlayerEvent.PlayerLoggedOutEvent e) { previous.remove(e.getEntity()); }
}

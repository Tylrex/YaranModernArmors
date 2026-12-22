package io.github.tylrex.yaranmodernarmors.network;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig.Rules;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** NeoForge syncs the file during connection, not the rules retained after a failed reload. */
public record BalanceView(Rules rules) implements CustomPacketPayload {
    public static final Type<BalanceView> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "balance_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BalanceView> CODEC =
            StreamCodec.ofMember(BalanceView::write, BalanceView::read);
    private static volatile Rules received;

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (view, context) -> received = view.rules);
    }

    public static void send(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new BalanceView(ServerConfig.get()));
    }

    public static Rules tooltipRules() {
        Rules snapshot = received;
        return snapshot == null ? ServerConfig.get() : snapshot;
    }

    public static void clear() {
        received = null;
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeDouble(rules.modern1());
        buf.writeDouble(rules.modern2());
        buf.writeDouble(rules.special());
        buf.writeDouble(rules.heavy());
        buf.writeDouble(rules.flame());
        buf.writeDouble(rules.visor());
        buf.writeInt(rules.delay());
        buf.writeInt(rules.interval());
        buf.writeDouble(rules.health());
        buf.writeDouble(rules.detection());
        buf.writeDouble(rules.heat());
        buf.writeBoolean(rules.holster());
    }

    private static BalanceView read(RegistryFriendlyByteBuf buf) {
        return new BalanceView(new Rules(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readInt(), buf.readInt(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readBoolean()));
    }

    @Override
    public Type<BalanceView> type() {
        return TYPE;
    }
}

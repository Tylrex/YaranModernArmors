package io.github.tylrex.yaranmodernarmors.network;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import io.github.tylrex.yaranmodernarmors.armor.UniformItem;
import java.util.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The snapshot has no inventory data. Entity identity also scopes the client cache to one world. */
public record HolsterView(int entity, UUID uuid, Anchor anchor, ResourceLocation gun) implements CustomPacketPayload {
    public enum Anchor { NONE, BELT, LEFT_THIGH, RIGHT_THIGH }
    private static final Map<Player, HolsterView> VIEWS = new WeakHashMap<>();
    public static final Type<HolsterView> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, "holster_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HolsterView> CODEC = StreamCodec.ofMember(HolsterView::write, HolsterView::read);

    public HolsterView {
        if ((anchor == Anchor.NONE) != (gun == null) || gun != null && gun.toString().length() > 256) {
            throw new IllegalArgumentException("Invalid holster view");
        }
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(entity);
        buf.writeUUID(uuid);
        buf.writeEnum(anchor);
        if (gun != null) buf.writeUtf(gun.toString(), 256);
    }

    private static HolsterView read(RegistryFriendlyByteBuf buf) {
        int id = buf.readVarInt();
        UUID uuid = buf.readUUID();
        Anchor anchor = buf.readEnum(Anchor.class);
        return new HolsterView(id, uuid, anchor, anchor == Anchor.NONE ? null : ResourceLocation.parse(buf.readUtf(256)));
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (view, context) -> {
            if (context.player().level().getEntity(view.entity) instanceof Player wearer && wearer.getUUID().equals(view.uuid)) {
                if (view.gun == null) VIEWS.remove(wearer);
                else VIEWS.put(wearer, view);
            }
        });
    }

    public static Anchor anchorFor(Player player) {
        var legs = player.getItemBySlot(EquipmentSlot.LEGS).getItem();
        if (legs instanceof UniformItem item && item.getEquipmentSlot() == EquipmentSlot.LEGS) {
            switch (item.uniform) {
                case FIELD_1, FIELD_2, MODERN_1, MODERN_2 -> { return Anchor.RIGHT_THIGH; }
            }
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof UniformItem item
                && item.getEquipmentSlot() == EquipmentSlot.CHEST && item.uniform == io.github.tylrex.yaranmodernarmors.armor.ArmorCatalog.OFFICER) {
            return Anchor.BELT;
        }
        return Anchor.NONE;
    }

    public static HolsterView forPlayer(Player player) { return VIEWS.get(player); }
    public static void forget(Player player) { VIEWS.remove(player); }
    public Type<HolsterView> type() { return TYPE; }
}

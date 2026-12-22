package io.github.tylrex.yaranmodernarmors.effects;

import io.github.tylrex.yaranmodernarmors.YaranModernArmors;
import static io.github.tylrex.yaranmodernarmors.EquipmentAdvancements.award;
import io.github.tylrex.yaranmodernarmors.armor.*;
import io.github.tylrex.yaranmodernarmors.config.ServerConfig;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.warden.Warden;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = YaranModernArmors.ID)
public final class EquipmentEvents {
    private static final Map<UUID, Long> NEXT_HEAL = new HashMap<>();

    private static ArmorCatalog piece(LivingEntity entity, EquipmentSlot slot) {
        return entity.getItemBySlot(slot).getItem() instanceof UniformItem item && item.getEquipmentSlot() == slot
                ? item.uniform : null;
    }

    private static Loadout worn(LivingEntity player) {
        return new Loadout(piece(player, EquipmentSlot.HEAD), piece(player, EquipmentSlot.CHEST),
                piece(player, EquipmentSlot.LEGS), piece(player, EquipmentSlot.FEET),
                player.getItemBySlot(EquipmentSlot.LEGS).isEmpty() && player.getItemBySlot(EquipmentSlot.FEET).isEmpty());
    }

    private static void update(AttributeInstance attribute, String path, double value, AttributeModifier.Operation op) {
        var id = ResourceLocation.fromNamespaceAndPath(YaranModernArmors.ID, path);
        if (value == 0) attribute.removeModifier(id);
        else attribute.addOrUpdateTransientModifier(new AttributeModifier(id, value, op));
    }

    public static void reload(ServerPlayer player, boolean resetTimer) {
        if (resetTimer) NEXT_HEAL.remove(player.getUUID());
        reconcile(player);
    }

    private static void reconcile(LivingEntity player) {
        if (!(player instanceof ServerPlayer server)) return;
        var set = worn(server);
        if (set.full(ArmorCatalog.FIELD_1) || set.full(ArmorCatalog.FIELD_2)) award(server, "field");
        if (set.full(ArmorCatalog.MODERN_1) || set.full(ArmorCatalog.MODERN_2)) award(server, "modern");
        if (set.full(ArmorCatalog.GHILLIE)) award(server, "ghillie");
        if (set.officer()) award(server, "officer");
        update(server.getAttribute(Attributes.ARMOR), "officer_armor", set.officer() ? 12 : 0, AttributeModifier.Operation.ADD_VALUE);
        update(server.getAttribute(Attributes.ARMOR_TOUGHNESS), "officer_toughness", set.officer() ? 5 : 0, AttributeModifier.Operation.ADD_VALUE);
        update(server.getAttribute(Attributes.MOVEMENT_SPEED), "mobility", set.speed(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (set.recovery()) NEXT_HEAL.putIfAbsent(server.getUUID(), server.level().getGameTime() + ServerConfig.get().delay());
        else NEXT_HEAL.remove(server.getUUID());
    }

    @SubscribeEvent
    public static void changed(LivingEquipmentChangeEvent event) {
        if (event.getSlot().isArmor()) reconcile(event.getEntity());
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) {
            reconcile(player);
            io.github.tylrex.yaranmodernarmors.network.BalanceView.send(player);
        }
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { reconcile(e.getEntity()); }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) reload(player, true);
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { NEXT_HEAL.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) NEXT_HEAL.remove(player.getUUID());
    }
    @SubscribeEvent public static void stop(net.neoforged.neoforge.event.server.ServerStoppedEvent e) { NEXT_HEAL.clear(); }

    @SubscribeEvent
    public static void damage(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0 && NEXT_HEAL.containsKey(player.getUUID())) {
            NEXT_HEAL.put(player.getUUID(), player.level().getGameTime() + ServerConfig.get().delay());
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Long next = NEXT_HEAL.get(player.getUUID());
        if (next == null || player.level().getGameTime() < next || !player.isAlive() || player.getHealth() >= player.getMaxHealth()) return;
        if (!worn(player).recovery()) {
            NEXT_HEAL.remove(player.getUUID());
            return;
        }
        float before = player.getHealth();
        player.heal((float) ServerConfig.get().health());
        if (player.getHealth() > before) award(player, "special");
        NEXT_HEAL.put(player.getUUID(), player.level().getGameTime() + ServerConfig.get().interval());
    }

    @SubscribeEvent
    public static void heat(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().is(DamageTypeTags.IS_FIRE)
                && event.getNewDamage() > 0 && worn(player).full(ArmorCatalog.FLAME)) {
            event.setNewDamage(event.getNewDamage() * (float) ServerConfig.get().heat());
            award(player, "flame");
        }
    }

    @SubscribeEvent
    public static void conceal(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getLookingEntity() instanceof Mob mob
                && !(mob instanceof Warden) && !mob.getType().is(Tags.EntityTypes.BOSSES)
                && mob.getTarget() != player && worn(player).full(ArmorCatalog.GHILLIE)) event.modifyVisibility(ServerConfig.get().detection());
    }
}

package io.github.tylrex.yaranmodernarmors.config;

import io.github.tylrex.yaranmodernarmors.effects.EquipmentEvents;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.DoubleValue MODERN1 = BUILDER.defineInRange("mobility.modern_1", .05, 0, .25);
    private static final ModConfigSpec.DoubleValue MODERN2 = BUILDER.defineInRange("mobility.modern_2", .03, 0, .25);
    private static final ModConfigSpec.DoubleValue SPECIAL = BUILDER.defineInRange("mobility.special", -.05, -.5, 0);
    private static final ModConfigSpec.DoubleValue HEAVY = BUILDER.defineInRange("mobility.heavy", -.10, -.5, 0);
    private static final ModConfigSpec.DoubleValue FLAME = BUILDER.defineInRange("mobility.flame", -.07, -.5, 0);
    private static final ModConfigSpec.DoubleValue VISOR = BUILDER.defineInRange("mobility.visor", -.02, -.25, 0);
    private static final ModConfigSpec.IntValue DELAY = BUILDER.defineInRange("recovery.delayTicks", 160, 20, 12000);
    private static final ModConfigSpec.IntValue INTERVAL = BUILDER.defineInRange("recovery.intervalTicks", 120, 20, 12000);
    private static final ModConfigSpec.DoubleValue HEALTH = BUILDER.defineInRange("recovery.health", 1.0, 0, 4);
    private static final ModConfigSpec.DoubleValue DETECTION = BUILDER.defineInRange("ghillie.detectionMultiplier", .65, .1, 1);
    private static final ModConfigSpec.DoubleValue HEAT = BUILDER.defineInRange("flame.damageMultiplier", .25, 0, 1);
    private static final ModConfigSpec.BooleanValue HOLSTER = BUILDER.define("holster.enabled", true);
    public static final ModConfigSpec SPEC = BUILDER.build();

    public record Rules(double modern1, double modern2, double special, double heavy, double flame,
                        double visor, int delay, int interval, double health, double detection,
                        double heat, boolean holster) {}

    public static final Rules DEFAULTS = new Rules(.05, .03, -.05, -.10, -.07, -.02, 160, 120, 1, .65, .25, true);
    private static volatile Rules current = DEFAULTS;

    public static Rules get() { return current; }

    public static void changed(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        if (event instanceof ModConfigEvent.Unloading) {
            current = DEFAULTS;
            return;
        }
        Rules next = new Rules(MODERN1.get(), MODERN2.get(), SPECIAL.get(), HEAVY.get(), FLAME.get(),
                VISOR.get(), DELAY.get(), INTERVAL.get(), HEALTH.get(), DETECTION.get(), HEAT.get(), HOLSTER.get());
        Rules old = current;
        current = next;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && event instanceof ModConfigEvent.Reloading) {
            server.execute(() -> server.getPlayerList().getPlayers().forEach(player ->
                    EquipmentEvents.reload(player, old.delay != next.delay || old.interval != next.interval)));
        }
    }
}

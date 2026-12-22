package io.github.tylrex.yaranmodernarmors.config;

import io.github.tylrex.yaranmodernarmors.effects.EquipmentEvents;
import io.github.tylrex.yaranmodernarmors.network.BalanceView;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final Setting MODERN1 = setting("mobility.modern_1", .05, 0, .25);
    private static final Setting MODERN2 = setting("mobility.modern_2", .03, 0, .25);
    private static final Setting SPECIAL = setting("mobility.special", -.05, -.5, 0);
    private static final Setting HEAVY = setting("mobility.heavy", -.10, -.5, 0);
    private static final Setting FLAME = setting("mobility.flame", -.07, -.5, 0);
    private static final Setting VISOR = setting("mobility.visor", -.02, -.25, 0);
    private static final Setting DELAY = setting("recovery.delayTicks", 160, 20, 12000);
    private static final Setting INTERVAL = setting("recovery.intervalTicks", 120, 20, 12000);
    private static final Setting HEALTH = setting("recovery.health", 1.0, 0, 4);
    private static final Setting DETECTION = setting("ghillie.detectionMultiplier", .65, .1, 1);
    private static final Setting HEAT = setting("flame.damageMultiplier", .25, 0, 1);
    private static final ModConfigSpec.ConfigValue<Object> HOLSTER =
            BUILDER.<Object>define("holster.enabled", true, java.util.Objects::nonNull);
    public static final ModConfigSpec SPEC = BUILDER.build();

    public record Rules(double modern1, double modern2, double special, double heavy, double flame,
                        double visor, int delay, int interval, double health, double detection,
                        double heat, boolean holster) {
        // The config reader and clientbound codec share the same bounds.
        public Rules {
            MODERN1.check(modern1);
            MODERN2.check(modern2);
            SPECIAL.check(special);
            HEAVY.check(heavy);
            FLAME.check(flame);
            VISOR.check(visor);
            DELAY.check(delay);
            INTERVAL.check(interval);
            HEALTH.check(health);
            DETECTION.check(detection);
            HEAT.check(heat);
        }
    }

    public static final Rules DEFAULTS = new Rules(.05, .03, -.05, -.10, -.07, -.02, 160, 120, 1, .65, .25, true);
    private static volatile Rules current = DEFAULTS;

    // NeoForge clamps defineInRange values before the reload event. Keep the input intact
    // until all fields have passed validation, so one bad edit cannot partially apply.
    private static Setting setting(String path, Number fallback, double min, double max) {
        var value = BUILDER.comment("Range: " + min + " to " + max)
                .<Object>define(path, fallback, java.util.Objects::nonNull);
        return new Setting(path, value, min, max);
    }

    private record Setting(String path, ModConfigSpec.ConfigValue<Object> value, double min, double max) {
        double get() {
            if (value.get() instanceof Number number) return number.doubleValue();
            throw new IllegalArgumentException(path + " must be a number");
        }

        void check(double input) {
            if (!Double.isFinite(input) || input < min || input > max) {
                throw new IllegalArgumentException(path + " must be a finite number between " + min + " and " + max);
            }
        }

        int ticks() {
            double input = get();
            if (input != Math.rint(input)) throw new IllegalArgumentException(path + " requires whole ticks");
            return (int) input;
        }
    }

    private static Rules readRules() {
        if (!(HOLSTER.get() instanceof Boolean enabled)) {
            throw new IllegalArgumentException("holster.enabled must be true or false");
        }
        return new Rules(MODERN1.get(), MODERN2.get(), SPECIAL.get(), HEAVY.get(), FLAME.get(),
                VISOR.get(), DELAY.ticks(), INTERVAL.ticks(), HEALTH.get(), DETECTION.get(), HEAT.get(), enabled);
    }

    public static Rules get() { return current; }

    public static void changed(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        if (event instanceof ModConfigEvent.Unloading) {
            current = DEFAULTS;
            BalanceView.clear();
            return;
        }
        Rules next;
        try {
            next = readRules();
        } catch (IllegalArgumentException invalid) {
            com.mojang.logging.LogUtils.getLogger().warn("Keeping previous armor settings: {}", invalid.getMessage());
            return;
        }
        Rules old = current;
        current = next;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && event instanceof ModConfigEvent.Reloading && !old.equals(next)) {
            server.execute(() -> server.getPlayerList().getPlayers().forEach(player -> {
                EquipmentEvents.reload(player, old.delay != next.delay || old.interval != next.interval);
                BalanceView.send(player);
            }));
        }
    }
}

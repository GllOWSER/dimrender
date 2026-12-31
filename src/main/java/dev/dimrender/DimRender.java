package dev.dimrender;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public final class DimRender {
    private static RegistryKey<World> lastDimension;
    private static int lastApplied;

    public static int maxDistance() {
        boolean big = MinecraftClient.getInstance().is64Bit()
                && Runtime.getRuntime().maxMemory() >= 1_000_000_000L;
        return big ? 32 : 16;
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null) {
            lastDimension = null;
            return;
        }
        RegistryKey<World> dimension = client.world.getRegistryKey();
        SimpleOption<Integer> vanilla = client.options.getViewDistance();
        DimConfig config = DimConfig.get();

        // The vanilla slider was moved: remember it for the current dimension
        if (dimension == lastDimension && vanilla.getValue() != lastApplied) {
            set(config, dimension, vanilla.getValue());
        }

        int target = Math.max(2, Math.min(get(config, dimension), maxDistance()));
        if (dimension != lastDimension || target != lastApplied) {
            vanilla.setValue(target);
            client.options.sendClientSettings();
            lastDimension = dimension;
            lastApplied = target;
        }
    }

    // Modded dimensions share the Overworld value
    private static int get(DimConfig c, RegistryKey<World> d) {
        if (d == World.NETHER) return c.nether;
        if (d == World.END) return c.end;
        return c.overworld;
    }

    private static void set(DimConfig c, RegistryKey<World> d, int value) {
        if (d == World.NETHER) c.nether = value;
        else if (d == World.END) c.end = value;
        else c.overworld = value;
        c.save();
    }

    public static SimpleOption<Integer> slider(String key, int current, java.util.function.IntConsumer setter) {
        int max = maxDistance();
        return new SimpleOption<>(
                key,
                SimpleOption.emptyTooltip(),
                (label, value) -> Text.translatable("options.generic_value", label,
                        Text.translatable("options.chunks", value)),
                new SimpleOption.ValidatingIntSliderCallbacks(2, max),
                Math.max(2, Math.min(current, max)),
                value -> {
                    setter.accept(value);
                    DimConfig.get().save();
                });
    }
}

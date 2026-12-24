package de.xray;

import com.mojang.blaze3d.platform.InputConstants;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import java.util.HashSet;
import java.util.Set;

public final class XrayClient implements ClientModInitializer {
    // Sodium builds chunks on worker threads: publish immutable snapshots.
    public static volatile boolean enabled;
    public static volatile boolean fullBright = true;
    private static volatile Set<Block> selected = Set.of();

    public static Set<Block> defaults() {
        Set<Block> blocks = new HashSet<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals("minecraft")) continue;
            String path = id.getPath();
            if (path.endsWith("_ore") || path.equals("ancient_debris") || path.matches("raw_(iron|gold|copper)_block")
                || path.equals("chest") || path.endsWith("_chest") || path.equals("spawner")
                || path.equals("trial_spawner") || path.equals("lava")) blocks.add(block);
        }
        return Set.copyOf(blocks);
    }
    public static Set<Block> selected() { return selected; }
    public static void setSelected(Set<Block> blocks) { selected = Set.copyOf(blocks); }
    public static boolean isVisible(BlockState state) { return state.isAir() || selected.contains(state.getBlock()); }
    public static BlockState visibleState(BlockState state) {
        return !enabled || isVisible(state) ? state : Blocks.AIR.defaultBlockState();
    }
    public static void refresh() {
        var renderer = SodiumWorldRenderer.instanceNullable();
        if (renderer != null) renderer.reload();
    }
    @Override public void onInitializeClient() {
        XrayConfig.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("xray", "general"));
        var toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.xray.toggle_v", InputConstants.Type.KEYBOARD, InputConstants.KEY_V, category));
        var menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.xray.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (enabled && client.level == null) enabled = false;
            while (toggle.consumeClick()) {
                if (client.player == null || client.level == null || client.gui.screen() != null) continue;
                enabled = !enabled;
                refresh();
                client.player.sendSystemMessage(Component.literal("X-Ray: " + (enabled ? "AN" : "AUS")));
            }
            while (menu.consumeClick()) {
                if (client.player == null || client.level == null || client.gui.screen() != null) continue;
                client.setScreenAndShow(new XrayScreen());
            }
        });
    }
}

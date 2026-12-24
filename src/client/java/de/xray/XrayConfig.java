package de.xray;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;

public final class XrayConfig {
    private static final Logger LOG = LoggerFactory.getLogger("singleplayer_xray");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("singleplayer-xray.json");
    private static boolean canSave = true;
    private XrayConfig() {}
    public static void load() {
        XrayClient.setSelected(XrayClient.defaults());
        XrayClient.fullBright = true;
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            boolean bright = root.has("fullBright") ? root.get("fullBright").getAsBoolean() : true;
            Set<Block> blocks = new HashSet<>();
            if (!root.has("selectedBlocks") || !root.get("selectedBlocks").isJsonArray()) throw new IllegalArgumentException("selectedBlocks fehlt");
            for (JsonElement element : root.getAsJsonArray("selectedBlocks")) {
                Identifier id = Identifier.tryParse(element.getAsString());
                if (id != null) BuiltInRegistries.BLOCK.get(id).ifPresent(holder -> blocks.add(holder.value()));
            }
            XrayClient.fullBright = bright;
            XrayClient.setSelected(blocks);
        } catch (Exception e) {
            canSave = false;
            LOG.error("X-Ray-Konfiguration konnte nicht gelesen werden. Sie wird nicht überschrieben: {}", FILE, e);
        }
    }
    public static boolean save() {
        if (!canSave) return false;
        Path tmp = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("fullBright", XrayClient.fullBright);
            JsonArray array = new JsonArray();
            XrayClient.selected().stream().map(BuiltInRegistries.BLOCK::getKey).map(Identifier::toString).sorted().forEach(array::add);
            root.add("selectedBlocks", array);
            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                new GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
            try { Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING); }
            return true;
        } catch (Exception e) {
            LOG.error("X-Ray-Konfiguration konnte nicht gespeichert werden: {}", FILE, e);
            return false;
        }
    }
}

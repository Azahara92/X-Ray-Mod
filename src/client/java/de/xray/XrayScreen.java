package de.xray;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.*;

public final class XrayScreen extends Screen {
    private static final Logger LOG = LoggerFactory.getLogger("singleplayer_xray");
    private final List<Block> allBlocks = new ArrayList<>();
    private final Map<String, String> german = new HashMap<>();
    private final List<Button> rows = new ArrayList<>();
    private List<Block> matches = List.of();
    private EditBox search;
    private Button previous, next, brightness;
    private String query = "";
    private int page;
    private int pageSize;
    private int left;
    private int panelWidth;
    private boolean dirty;
    private boolean saveFailed;

    public XrayScreen() { super(Component.literal("X-Ray – Blockauswahl")); }

    private void loadBlockNames() {
        german.clear();
        // Use German resources even when the client's currently selected language is English.
        for (String namespace : minecraft.getResourceManager().getNamespaces()) {
            Identifier id = Identifier.fromNamespaceAndPath(namespace, "lang/de_de.json");
            for (Resource resource : minecraft.getResourceManager().getResourceStack(id)) {
                try (var reader = resource.openAsReader()) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                    for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                        if (e.getValue().isJsonPrimitive()) german.put(e.getKey(), e.getValue().getAsString());
                    }
                } catch (Exception e) { LOG.warn("Deutsche Sprache konnte nicht geladen werden: {}", id, e); }
            }
        }
        allBlocks.clear();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block != Blocks.AIR && block != Blocks.CAVE_AIR && block != Blocks.VOID_AIR) allBlocks.add(block);
        }
        allBlocks.sort(Comparator.comparing(this::name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(b -> BuiltInRegistries.BLOCK.getKey(b).toString()));
    }
    private String name(Block block) {
        return german.getOrDefault(block.getDescriptionId(), block.getName().getString());
    }
    private static String normalize(String s) { return s.toLowerCase(Locale.ROOT).trim(); }
    private static Component label(String s) { return Component.literal(s); }

    @Override protected void init() {
        loadBlockNames();
        rows.clear();
        panelWidth = Math.max(150, Math.min(width - 24, 420));
        left = (width - panelWidth) / 2;
        pageSize = Math.max(1, (height - 150) / 22);
        search = addRenderableWidget(new EditBox(font, left, 32, panelWidth, 20, label("Suche")));
        search.setMaxLength(100);
        search.setHint(label("Suche: Deutsch oder ID, z. B. gold_ore"));
        brightness = addRenderableWidget(Button.builder(label(""), b -> {
            XrayClient.fullBright = !XrayClient.fullBright;
            dirty = true;
            saveFailed = !XrayConfig.save();
            updateBrightness();
        }).bounds(left, 56, panelWidth, 20).build());
        updateBrightness();
        int footer = height - 50;
        previous = addRenderableWidget(Button.builder(label("< Zurück"), b -> { page--; refreshRows(); })
            .bounds(left, footer, panelWidth / 2 - 3, 20).build());
        next = addRenderableWidget(Button.builder(label("Weiter >"), b -> { page++; refreshRows(); })
            .bounds(left + panelWidth / 2 + 3, footer, panelWidth / 2 - 3, 20).build());
        addRenderableWidget(Button.builder(label("Fertig"), b -> onClose())
            .bounds(left, height - 26, panelWidth, 20).build());
        search.setValue(query);
        search.setResponder(value -> { query = value; page = 0; refreshRows(); });
        refreshRows();
        setInitialFocus(search);
    }
    private void updateBrightness() {
        brightness.setMessage(label("Volle Helligkeit: " + (XrayClient.fullBright ? "AN" : "AUS")));
    }
    private void refreshRows() {
        for (Button row : rows) removeWidget(row);
        rows.clear();
        String needle = normalize(query);
        matches = allBlocks.stream().filter(block -> {
            String id = BuiltInRegistries.BLOCK.getKey(block).toString();
            return normalize(id).contains(needle) || normalize(name(block)).contains(needle)
                || normalize(block.getName().getString()).contains(needle);
        }).toList();
        int pages = Math.max(1, (matches.size() + pageSize - 1) / pageSize);
        page = Math.max(0, Math.min(page, pages - 1));
        previous.active = page > 0;
        next.active = page + 1 < pages;
        int end = Math.min(matches.size(), (page + 1) * pageSize);
        for (int i = page * pageSize; i < end; i++) {
            Block block = matches.get(i);
            int y = 82 + (i - page * pageSize) * 22;
            String text = (XrayClient.selected().contains(block) ? "[✓] " : "[ ] ") + name(block)
                + " (" + BuiltInRegistries.BLOCK.getKey(block) + ")";
            Button row = addRenderableWidget(Button.builder(label(text), b -> {
                Set<Block> selection = new HashSet<>(XrayClient.selected());
                if (!selection.remove(block)) selection.add(block);
                XrayClient.setSelected(selection);
                dirty = true;
                saveFailed = !XrayConfig.save();
                refreshRows();
            }).bounds(left, y, panelWidth, 20).build());
            rows.add(row);
        }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 16, 0xFFFFFFFF);
        String info = matches.size() + " Treffer  |  Seite " + (page + 1) + "/" + Math.max(1, (matches.size() + pageSize - 1) / pageSize);
        graphics.centeredText(font, info, width / 2, height - 64, 0xFFFFFFFF);
        if (saveFailed) graphics.centeredText(font, "Speichern fehlgeschlagen – Log prüfen!", width / 2, height - 78, 0xFFFF5555);
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void removed() {
        super.removed();
        if (dirty && XrayClient.enabled && minecraft.level != null) XrayClient.refresh();
        dirty = false;
    }
}

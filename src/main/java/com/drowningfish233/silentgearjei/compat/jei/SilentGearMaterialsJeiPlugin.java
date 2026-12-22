package com.drowningfish233.silentgearjei.compat.jei;

import com.drowningfish233.silentgearjei.SilentGearJei;
import com.drowningfish233.silentgearjei.Utils.JEI.LocalizationKeys;
import com.drowningfish233.silentgearjei.Utils.JEI.SilentGearJeiUtils;
import static com.drowningfish233.silentgearjei.Utils.JEI.JeiLayoutConstants.*;
import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.ConsumedInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.MouseDrag;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.property.GearProperty;
import net.silentchaos512.gear.api.property.TraitListProperty;
import net.silentchaos512.gear.api.property.TraitListPropertyValue;
import net.silentchaos512.gear.api.traits.TraitInstance;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearTypes;
import net.silentchaos512.gear.setup.gear.PartTypes;
import org.joml.Matrix4f;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@JeiPlugin
public class SilentGearMaterialsJeiPlugin implements IModPlugin {
    public static final String MODID = SilentGearJei.MODID;
    private static final ResourceLocation PLUGIN_UID = ResourceLocation.tryParse(MODID + ":silentgear_materials");

    public static final RecipeType<Material> MATERIAL_TYPE =
            RecipeType.create(MODID, "silentgear_material", Material.class);

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.#");

    private static final Map<ResourceLocation, List<ItemStack>> MATERIAL_DISPLAY_CACHE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, CachedContent> MATERIAL_CONTENT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Character, Integer> CHAR_WIDTH_CACHE = new HashMap<>();
    private static List<GearProperty<?, ?>> ALL_PROPERTIES = null;
    private static List<PartType> ALL_PART_TYPES = null;







    private static final ResourceLocation SCROLLBAR_BACKGROUND_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/jei_scrollbar_background.png");
    private static final ResourceLocation SCROLLBAR_MARKER_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/jei_scrollbar_marker.png");




    /**
     * A piece of a single-line text run. {@code trait} is only set for the hoverable part of a
     * trait entry on the material page (e.g. the "[Malleable III]" token), so the widget can
     * show that trait's description when the mouse is over it.
     */
    private record Run(String text, int color, TraitInstance trait) {
        Run(String text, int color) {
            this(text, color, null);
        }
    }

    private static final class RichLine {
        final int y;
        final List<Run> runs;
        final boolean bold;

        RichLine(int y, List<Run> runs, boolean bold) {
            this.y = y;
            this.runs = runs;
            this.bold = bold;
        }
    }

    private static final class CachedContent {
        final List<RichLine> lines;
        final int contentHeight;
        final String materialName;
        final String materialId;
        final String materialType;

        CachedContent(List<RichLine> lines, int contentHeight,
                      String materialName, String materialId, String materialType) {
            this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
            this.contentHeight = contentHeight;
            this.materialName = materialName;
            this.materialId = materialId;
            this.materialType = materialType;
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MaterialCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        buildCache();

        List<Material> recipes = SilentGearJeiUtils.getAllMaterialsSorted();
        registration.addRecipes(MATERIAL_TYPE, recipes);
    }

    private static void buildCache() {
        MATERIAL_DISPLAY_CACHE.clear();
        MATERIAL_CONTENT_CACHE.clear();
        CHAR_WIDTH_CACHE.clear();

        if (ALL_PROPERTIES == null) {
            ALL_PROPERTIES = new ArrayList<>();
            for (GearProperty<?, ?> property : SgRegistries.GEAR_PROPERTY) {
                ALL_PROPERTIES.add(property);
            }
        }

        if (ALL_PART_TYPES == null) {
            ALL_PART_TYPES = new ArrayList<>();
            for (PartType partType : SgRegistries.PART_TYPE) {
                ALL_PART_TYPES.add(partType);
            }
        }

        List<Material> allMaterials = SgRegistries.MATERIAL.getValues(true);
        for (Material material : allMaterials) {
            ResourceLocation materialId = SilentGearJeiUtils.getMaterialId(material);
            if (materialId == null) continue;

            MATERIAL_DISPLAY_CACHE.computeIfAbsent(materialId, id ->
                    computeMaterialDisplayStacks(material)
            );

            MATERIAL_CONTENT_CACHE.computeIfAbsent(materialId, id ->
                    buildContentInternal(material)
            );
        }
    }

    private static List<ItemStack> computeMaterialDisplayStacks(Material material) {
        List<ItemStack> displayStacks = new ArrayList<>();

        ItemStack displayStack = SilentGearJeiUtils.getMaterialDisplayStack(material);
        if (!displayStack.isEmpty()) {
            displayStacks.add(displayStack);
        }

        MaterialInstance materialInstance = MaterialInstance.of(material);
        Ingredient ingredient = materialInstance.getIngredient();
        for (ItemStack stack : ingredient.getItems()) {
            if (!stack.isEmpty() && !displayStacks.contains(stack)) {
                displayStacks.add(stack);
            }
        }

        return displayStacks;
    }

    private static List<ItemStack> getMaterialDisplayStacks(Material material) {
        ResourceLocation materialId = SilentGearJeiUtils.getMaterialId(material);
        if (materialId == null) return Collections.emptyList();

        List<ItemStack> stacks = MATERIAL_DISPLAY_CACHE.get(materialId);
        return stacks != null ? stacks : Collections.emptyList();
    }

    private static CachedContent getCachedContent(Material material) {
        ResourceLocation materialId = SilentGearJeiUtils.getMaterialId(material);
        if (materialId == null) return buildContentInternal(material);

        CachedContent cached = MATERIAL_CONTENT_CACHE.get(materialId);
        return cached != null ? cached : buildContentInternal(material);
    }

    private static CachedContent buildContentInternal(Material material) {
        Font font = Minecraft.getInstance().font;
        List<RichLine> lines = new ArrayList<>();

        String materialName = SilentGearJeiUtils.getMaterialDisplayName(material, PartTypes.MAIN.get()).getString();
        ResourceLocation idResource = SilentGearJeiUtils.getMaterialId(material);
        String materialId = idResource != null
                ? idResource.toString()
                : Component.translatable(LocalizationKeys.UNKNOWN).getString();
        String materialType = material.isSimple()
                ? Component.translatable(LocalizationKeys.TYPE_SIMPLE).getString()
                : Component.translatable(LocalizationKeys.TYPE_COMPOUND).getString();

        int y = 2;

        Material parent = SilentGearJeiUtils.getMaterialParent(material);
        if (parent != null) {
            String parentName = SilentGearJeiUtils.getMaterialDisplayName(parent, PartTypes.MAIN.get()).getString();
            y = addText(lines, font, y, labelValueRuns(translation(LocalizationKeys.PARENT), parentName));
        }

        String source = SilentGearJeiUtils.getMaterialPackName(material);
        y = addText(lines, font, y, labelValueRuns(translation(LocalizationKeys.SOURCE), source));

        List<String> categories = SilentGearJeiUtils.getMaterialCategories(material);
        if (!categories.isEmpty()) {
            y = addText(lines, font, y, labelValueRuns(translation(LocalizationKeys.CATEGORIES),
                    String.join(", ", categories)));
        }

        List<PartType> partTypes = SilentGearJeiUtils.getAllowedPartTypes(material);
        List<GearProperty<?, ?>> properties = ALL_PROPERTIES;

        boolean hasAnyProperty = false;

        for (PartType partType : partTypes) {
            boolean hasPartProperties = false;

            for (GearProperty<?, ?> prop : properties) {
                String rawValue = SilentGearJeiUtils.getMaterialPropertyValue(material, partType, prop);
                if (!shouldShowProperty(prop, rawValue)) continue;

                if (!hasPartProperties) {
                    y += SECTION_GAP;
                    y = addText(lines, font, y,
                            List.of(new Run(partType.getDisplayName().getString(), COLOR_SECTION)), true);
                    hasPartProperties = true;
                    hasAnyProperty = true;
                }

                List<Run> valueRuns;
                if (prop instanceof TraitListProperty traitListProperty) {
                    valueRuns = traitValueRuns(material, partType, rawValue, traitListProperty);
                } else {
                    valueRuns = List.of(valueRun(getPropertyDisplayValue(prop, rawValue)));
                }
                y = addBulletLine(lines, font, y, getPropertyDisplayName(prop), valueRuns);
            }

            if (hasPartProperties) {
                y += 2;
            }
        }

        if (!hasAnyProperty) {
            y += SECTION_GAP;
            y = addText(lines, font, y,
                    List.of(new Run(Component.translatable(LocalizationKeys.NO_PROPERTIES).getString(),
                            COLOR_LABEL)));
        }

        int contentHeight = Math.max(y + CONTENT_BOTTOM_PADDING, VIEWPORT_HEIGHT);

        return new CachedContent(lines, contentHeight, materialName, materialId, materialType);
    }

    private static List<Run> labelValueRuns(String label, String value) {
        return List.of(
                new Run(label + "  ", COLOR_LABEL),
                valueRun(value)
        );
    }

    private static Run valueRun(String value) {
        if (value == null || value.isEmpty()) {
            return new Run("", COLOR_VALUE);
        }
        try {
            double num = Double.parseDouble(value.trim());
            String formatted = DECIMAL_FORMAT.format(num);
            if (num > 0) {
                return new Run("+" + formatted, COLOR_POSITIVE);
            }
            if (num < 0) {
                return new Run(formatted, COLOR_NEGATIVE);
            }
            return new Run(formatted, COLOR_VALUE);
        } catch (NumberFormatException ignored) {
            return new Run(value, COLOR_VALUE);
        }
    }

    private static String translation(String key) {
        return Component.translatable(key).getString();
    }

    private static int addText(List<RichLine> out, Font font, int startY, List<Run> runs) {
        return addText(out, font, startY, runs, false);
    }

    private static int addText(List<RichLine> out, Font font, int startY, List<Run> runs, boolean bold) {
        List<List<Run>> wrapped = wrapRuns(font, runs, TEXT_WIDTH, null);
        int y = startY;
        for (List<Run> lineRuns : wrapped) {
            if (!lineRuns.isEmpty()) {
                out.add(new RichLine(y, lineRuns, bold));
            }
            y += LINE_HEIGHT;
        }
        return y;
    }

    private static int addBulletLine(List<RichLine> out, Font font, int startY, String name, String value) {
        return addBulletLine(out, font, startY, name, List.of(valueRun(value)));
    }

    private static int addBulletLine(List<RichLine> out, Font font, int startY, String name, List<Run> valueRuns) {
        List<Run> runs = new ArrayList<>();
        runs.add(new Run("\u2022 ", COLOR_BULLET));
        runs.add(new Run(name + ": ", COLOR_LABEL));
        runs.addAll(valueRuns);
        List<List<Run>> wrapped = wrapRuns(font, runs, TEXT_WIDTH, new Run("   ", COLOR_BULLET));
        int y = startY;
        for (List<Run> lineRuns : wrapped) {
            if (!lineRuns.isEmpty()) {
                out.add(new RichLine(y, lineRuns, false));
            }
            y += LINE_HEIGHT;
        }
        return y;
    }

    /**
     * Builds the value runs for Silent Gear's trait-list property ("特性: [Malleable III]").
     * The visible text is still exactly {@code rawValue}; each trait token inside it is attached
     * to the matching {@link TraitInstance} so it can be used as a hover target for the trait
     * description. Trait names are resolved from the same property modifiers Silent Gear formatted
     * into {@code rawValue}, keeping level suffixes and the {@code *} conditional marker intact.
     */
    private static List<Run> traitValueRuns(Material material, PartType partType,
                                            String rawValue, TraitListProperty property) {
        if (rawValue == null || rawValue.isEmpty()) {
            return List.of(new Run("", COLOR_VALUE));
        }

        List<TraitInstance> candidates = new ArrayList<>();
        var modifiers = MaterialInstance.of(material)
                .getPropertyModifiers(partType, PropertyKey.of(property, GearTypes.ALL.get()));
        // Mirror GearProperty.formatModifiers: a single modifier is formatted as-is, while
        // several modifiers are first combined (and sorted) by the property's sortForDisplay.
        Collection<TraitListPropertyValue> displayModifiers = modifiers.size() == 1
                ? modifiers
                : property.sortForDisplay(modifiers);
        for (TraitListPropertyValue modifier : displayModifiers) {
            List<TraitInstance> instances = modifier.value();
            if (instances != null) {
                candidates.addAll(instances);
            }
        }

        TraitInstance[] hoverByChar = new TraitInstance[rawValue.length()];
        int searchFrom = 0;
        for (TraitInstance trait : candidates) {
            if (trait == null) continue;
            String displayName = SilentGearJeiUtils.FORMAT_CODES.matcher(
                    trait.getDisplayName().getString()).replaceAll("");
            if (displayName.isEmpty()) continue;

            int index = rawValue.indexOf(displayName, searchFrom);
            if (index < 0) {
                index = rawValue.indexOf(displayName);
            }
            if (index < 0) continue;

            int end = Math.min(index + displayName.length(), rawValue.length());
            for (int i = index; i < end; i++) {
                if (hoverByChar[i] == null) {
                    hoverByChar[i] = trait;
                }
            }
            searchFrom = end;
        }

        List<Run> runs = new ArrayList<>();
        int plainStart = 0;
        int cursor = 0;
        while (cursor < rawValue.length()) {
            TraitInstance trait = hoverByChar[cursor];
            if (trait == null) {
                cursor++;
                continue;
            }
            if (cursor > plainStart) {
                runs.add(new Run(rawValue.substring(plainStart, cursor), COLOR_VALUE));
            }
            int end = cursor;
            while (end < rawValue.length() && hoverByChar[end] == trait) {
                end++;
            }
            runs.add(new Run(rawValue.substring(cursor, end), COLOR_VALUE, trait));
            cursor = end;
            plainStart = end;
        }
        if (plainStart < rawValue.length()) {
            runs.add(new Run(rawValue.substring(plainStart), COLOR_VALUE));
        }
        if (runs.isEmpty()) {
            runs.add(new Run(rawValue, COLOR_VALUE));
        }
        return runs;
    }

    private static List<List<Run>> wrapRuns(Font font, List<Run> runs, int firstWidth, Run continuationIndent) {
        List<Character> chars = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        List<TraitInstance> traits = new ArrayList<>();
        for (Run run : runs) {
            for (int i = 0; i < run.text().length(); i++) {
                chars.add(run.text().charAt(i));
                colors.add(run.color());
                traits.add(run.trait());
            }
        }

        int indentWidth = continuationIndent == null ? 0 : font.width(continuationIndent.text());
        int restWidth = Math.max(firstWidth - indentWidth, 8);

        List<List<Run>> result = new ArrayList<>();
        int index = 0;
        boolean firstLine = true;

        while (index < chars.size()) {
            int limit = firstLine ? firstWidth : restWidth;
            int start = index;
            int width = 0;
            int lastSpace = -1;
            int probe = index;

            while (probe < chars.size()) {
                char c = chars.get(probe);
                int charWidth = charWidth(font, c);
                if (width + charWidth > limit && probe > start) {
                    break;
                }
                width += charWidth;
                if (c == ' ') {
                    lastSpace = probe;
                }
                probe++;
            }

            int end = probe;
            if (probe < chars.size() && lastSpace > start) {
                end = lastSpace;
                probe = lastSpace + 1;
            }
            if (probe == start) {
                probe = start + 1;
                end = probe;
            }
            while (end > start && chars.get(end - 1) == ' ') {
                end--;
            }

            List<Run> line = new ArrayList<>();
            if (!firstLine && continuationIndent != null && end > start) {
                line.add(continuationIndent);
            }

            int cursor = start;
            while (cursor < end) {
                int color = colors.get(cursor);
                TraitInstance trait = traits.get(cursor);
                StringBuilder sb = new StringBuilder();
                while (cursor < end && colors.get(cursor) == color && traits.get(cursor) == trait) {
                    sb.append(chars.get(cursor));
                    cursor++;
                }
                line.add(new Run(sb.toString(), color, trait));
            }

            if (!line.isEmpty()) {
                result.add(line);
            }
            index = probe;
            firstLine = false;
        }

        if (result.isEmpty()) {
            result.add(new ArrayList<>());
        }
        return result;
    }

    private static int charWidth(Font font, char c) {
        Integer cached = CHAR_WIDTH_CACHE.get(c);
        if (cached != null) {
            return cached;
        }
        int width = font.width(String.valueOf(c));
        CHAR_WIDTH_CACHE.put(c, width);
        return width;
    }

    private static final Pattern LEVEL_HINT_PATTERN = Pattern.compile("level_hint\"\\s*:\\s*\"(\\d+)\"");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+)");

    private static boolean hasValue(String value) {
        return value != null &&
                !value.isEmpty() &&
                !value.equals("0") &&
                !value.equals("0.0") &&
                !value.equals("0.00") &&
                !value.equals("{}");
    }

    private static boolean isHarvestTierProperty(GearProperty<?, ?> prop) {
        if (prop == null) return false;

        ResourceLocation registryKey = SgRegistries.GEAR_PROPERTY.getKey(prop);
        if (registryKey == null) return false;

        String path = registryKey.getPath();
        return path.equals("harvest_tier") || path.equals("harvest_level");
    }

    private static String formatHarvestTierValue(String rawValue) {
        if (rawValue == null || rawValue.isEmpty() || rawValue.equals("{}")) {
            return "0";
        }

        try {
            Matcher matcher = LEVEL_HINT_PATTERN.matcher(rawValue);
            if (matcher.find()) {
                return matcher.group(1);
            }

            matcher = NUMBER_PATTERN.matcher(rawValue);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception ignored) {
        }

        return "0";
    }

    private static boolean shouldShowProperty(GearProperty<?, ?> prop, String value) {
        if (value == null) return false;

        if (isHarvestTierProperty(prop)) {
            return !value.isEmpty() && !value.equals("{}");
        }

        return hasValue(value);
    }

    private static String getPropertyDisplayValue(GearProperty<?, ?> prop, String rawValue) {
        if (isHarvestTierProperty(prop)) {
            return formatHarvestTierValue(rawValue);
        }
        return rawValue;
    }

    private static String getPropertyDisplayName(GearProperty<?, ?> prop) {
        if (isHarvestTierProperty(prop)) {
            return Component.translatable("jei.silentgearjei.harvest_level").getString();
        }
        return prop.getDisplayName().getString();
    }

    private static void drawPanel(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x, y, x + width, y + height, PANEL_BORDER_DARK);
        guiGraphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, PANEL_BORDER_LIGHT);
        guiGraphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, PANEL_FILL);
    }

    private static String ellipsize(Font font, String text, int maxWidth) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (font.width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        int available = Math.max(maxWidth - font.width(ellipsis), 0);
        return font.plainSubstrByWidth(text, available) + ellipsis;
    }

    private static void drawMetaLine(GuiGraphics guiGraphics, Font font, String label, String value, int y) {
        String shown = ellipsize(font, value, Math.max(HEADER_TEXT_WIDTH - font.width(label + "  "), 1));
        guiGraphics.drawString(font, label, HEADER_TEXT_X, y, COLOR_META_LABEL, false);
        guiGraphics.drawString(font, shown, HEADER_TEXT_X + font.width(label + "  "), y, COLOR_META_VALUE, false);
    }

    private static final class MaterialScrollWidget implements IRecipeWidget, IJeiInputHandler, IInputTarget {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final List<RichLine> lines;
        private final int contentHeight;

        private float scrollY;
        private boolean dragging;
        private double dragOriginY;

        MaterialScrollWidget(int x, int y, int width, int height, List<RichLine> lines, int contentHeight) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.lines = lines;
            this.contentHeight = Math.max(contentHeight, height);
        }

        @Override
        public ScreenPosition getPosition() {
            return new ScreenPosition(0, 0);
        }

        @Override
        public ScreenRectangle getArea() {
            return new ScreenRectangle(0, 0, CATEGORY_WIDTH, CATEGORY_HEIGHT);
        }

        @Override
        public Optional<IInputInteraction> beginInput(Screen screen, UserInput input, IInternalKeyMappings keyBindings) {
            if (input.getKey().getType() != InputConstants.Type.MOUSE || input.getKey().getValue() != 0) {
                return Optional.empty();
            }
            double mouseX = input.getMouseX() - x;
            double mouseY = input.getMouseY() - y;
            int barX = width - SCROLLBAR_WIDTH;
            if (mouseX < barX || hiddenAmount() <= 0) {
                return Optional.empty();
            }
            if (isOverArrow(mouseX, mouseY, true)) {
                scrollBy(-ARROW_SCROLL_STEP);
                return Optional.of(ConsumedInput.INSTANCE);
            }
            if (isOverArrow(mouseX, mouseY, false)) {
                scrollBy(ARROW_SCROLL_STEP);
                return Optional.of(ConsumedInput.INSTANCE);
            }
            int[] marker = markerGeometry();
            if (mouseY < marker[0] || mouseY >= marker[0] + marker[1]) {
                moveMarkerTo(mouseY - marker[1] / 2.0);
            }
            double grabOffset = mouseY - markerGeometry()[0];
            return Optional.of(MouseDrag.forWidget(
                    (dragMouseX, dragMouseY, button, dragX, dragY) -> moveMarkerTo(dragMouseY - grabOffset),
                    () -> {
                    }
            ));
        }

        @Override
        public boolean scroll(double mouseX, double mouseY, double scrollX, double scrollY) {
            return handleMouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }

        @Override
        public void resetInput() {
            this.dragging = false;
        }

        private int hiddenAmount() {
            return Math.max(contentHeight - height, 0);
        }

        @Override
        public void drawWidget(GuiGraphics guiGraphics, double mouseX, double mouseY) {
            double localX = mouseX - x;
            double localY = mouseY - y;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(x, y, 0.0F);
            drawContent(guiGraphics);
            drawScrollbar(guiGraphics, localX, localY);
            guiGraphics.pose().popPose();
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
            // Coordinates are recipe-relative; this widget is positioned at (0, 0) inside the category.
            double localX = mouseX - x;
            double localY = mouseY - y;
            if (localX < 0 || localX >= width - SCROLLBAR_WIDTH || localY < 0 || localY >= height) {
                return;
            }

            Font font = Minecraft.getInstance().font;
            for (RichLine line : lines) {
                double lineScreenY = line.y - scrollY;
                if (localY < lineScreenY || localY >= lineScreenY + LINE_HEIGHT) {
                    continue;
                }
                if (lineScreenY + LINE_HEIGHT <= 0 || lineScreenY >= height) {
                    continue;
                }

                int cursorX = TEXT_LEFT_PAD;
                for (Run run : line.runs) {
                    int runWidth = font.width(run.text());
                    if (run.trait() != null && localX >= cursorX && localX < cursorX + runWidth) {
                        addTraitTooltip(tooltip, run.trait());
                        return;
                    }
                    cursorX += runWidth;
                }
                return;
            }
        }

        private static void addTraitTooltip(ITooltipBuilder tooltip, TraitInstance trait) {
            Component displayName = trait.getDisplayName();
            if (displayName != null && !displayName.getString().isEmpty()) {
                tooltip.add(displayName);
            }
            Component description = trait.getDescription();
            if (description == null) {
                return;
            }
            String text = description.getString();
            if (text.isBlank()) {
                return;
            }
            if (text.indexOf('\n') < 0 && text.indexOf('\r') < 0) {
                tooltip.add(description);
                return;
            }
            for (String line : text.split("\\R")) {
                if (!line.isBlank()) {
                    tooltip.add(Component.literal(line).withStyle(description.getStyle()));
                }
            }
        }

        private void drawContent(GuiGraphics guiGraphics) {
            Font font = Minecraft.getInstance().font;

            Matrix4f matrix = guiGraphics.pose().last().pose();
            float originX = matrix.m30();
            float originY = matrix.m31();
            guiGraphics.enableScissor(
                    Math.round(originX),
                    Math.round(originY),
                    Math.round(originX + width - SCROLLBAR_WIDTH),
                    Math.round(originY + height)
            );
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, -scrollY, 0.0F);

            for (RichLine line : lines) {
                if (line.y + LINE_HEIGHT < scrollY || line.y > scrollY + height) {
                    continue;
                }
                int cursorX = TEXT_LEFT_PAD;
                for (Run run : line.runs) {
                    if (run.text().isEmpty()) continue;
                    String text = line.bold ? "\u00a7l" + run.text() : run.text();
                    guiGraphics.drawString(font, text, cursorX, line.y, run.color(), false);
                    cursorX += font.width(run.text());
                }
            }

            guiGraphics.pose().popPose();
            guiGraphics.disableScissor();
        }

        private void drawScrollbar(GuiGraphics guiGraphics, double mouseX, double mouseY) {
            int barX = width - SCROLLBAR_WIDTH;
            drawScrollbarTrack(guiGraphics, barX, 0, SCROLLBAR_WIDTH, height);

            int[] marker = markerGeometry();
            drawScrollbarMarker(guiGraphics, barX + 1, marker[0], SCROLLBAR_WIDTH - 2, marker[1]);

            drawArrowButton(guiGraphics, barX, 0, mouseX, mouseY, true);
            drawArrowButton(guiGraphics, barX, height - SCROLLBAR_ARROW_HEIGHT, mouseX, mouseY, false);
        }

        private void drawArrowButton(GuiGraphics guiGraphics, int x, int y, double mouseX, double mouseY,
                                     boolean up) {
            boolean hovered = isOverArrow(mouseX, mouseY, up);
            int fill = hovered ? 0xFFDCDCDC : 0xFFC9C9C9;
            guiGraphics.fill(x + 1, y, x + SCROLLBAR_WIDTH - 1, y + SCROLLBAR_ARROW_HEIGHT, fill);
            guiGraphics.renderOutline(x + 1, y, SCROLLBAR_WIDTH - 2, SCROLLBAR_ARROW_HEIGHT, 0xFF8C8C8C);

            int centerX = x + SCROLLBAR_WIDTH / 2;
            int top = y + (SCROLLBAR_ARROW_HEIGHT - 5) / 2;
            for (int row = 0; row < 5; row++) {
                int half = up ? row : 4 - row;
                guiGraphics.fill(centerX - half, top + row, centerX + half + 1, top + row + 1, 0xFF4A4A4A);
            }
        }

        private static void drawScrollbarTrack(GuiGraphics guiGraphics, int x, int y, int w, int h) {
            final int slice = 6;
            final int textureHeight = 50;
            final int sourceMiddle = textureHeight - slice * 2;
            int middle = Math.max(h - slice * 2, 0);

            guiGraphics.blit(SCROLLBAR_BACKGROUND_TEXTURE, x, y, w, slice,
                    0.0F, 0.0F, w, slice, w, textureHeight);
            if (middle > 0) {
                guiGraphics.blit(SCROLLBAR_BACKGROUND_TEXTURE, x, y + slice, w, middle,
                        0.0F, (float) slice, w, sourceMiddle, w, textureHeight);
            }
            guiGraphics.blit(SCROLLBAR_BACKGROUND_TEXTURE, x, y + h - slice, w, slice,
                    0.0F, (float) (textureHeight - slice), w, slice, w, textureHeight);
        }

        private static void drawScrollbarMarker(GuiGraphics guiGraphics, int x, int y, int w, int h) {
            final int textureHeight = 15;
            final int bodyTop = 2;
            final int bodyRows = 12;
            final int bodyBottom = y + h - 1;

            guiGraphics.blit(SCROLLBAR_MARKER_TEXTURE, x, y, w, bodyTop,
                    0.0F, 0.0F, w, bodyTop, w, textureHeight);

            int cursor = y + bodyTop;
            while (cursor < bodyBottom) {
                int rows = Math.min(bodyRows, bodyBottom - cursor);
                guiGraphics.blit(SCROLLBAR_MARKER_TEXTURE, x, cursor, w, rows,
                        0.0F, (float) bodyTop, w, rows, w, textureHeight);
                cursor += rows;
            }

            guiGraphics.blit(SCROLLBAR_MARKER_TEXTURE, x, bodyBottom, w, 1,
                    0.0F, (float) (textureHeight - 1), w, 1, w, textureHeight);
        }

        private int[] markerGeometry() {
            int trackTop = SCROLLBAR_ARROW_HEIGHT + 1;
            int trackHeight = height - SCROLLBAR_ARROW_HEIGHT * 2 - 2;
            int hidden = hiddenAmount();

            if (hidden <= 0) {
                return new int[]{trackTop, trackHeight};
            }

            int markerHeight = Math.round(trackHeight * (float) height / (height + hidden));
            markerHeight = Math.max(SCROLLBAR_MIN_MARKER, Math.min(markerHeight, trackHeight));
            int travel = trackHeight - markerHeight;
            int markerY = trackTop + Math.round(travel * (scrollY / (float) hidden));
            return new int[]{markerY, markerHeight};
        }

        private void moveMarkerTo(double markerTopY) {
            int trackTop = SCROLLBAR_ARROW_HEIGHT + 1;
            int trackHeight = height - SCROLLBAR_ARROW_HEIGHT * 2 - 2;
            int[] marker = markerGeometry();
            int travel = Math.max(trackHeight - marker[1], 1);
            float offset = (float) ((markerTopY - trackTop) / travel);
            float hidden = hiddenAmount();
            if (offset < 0.0F) {
                offset = 0.0F;
            } else if (offset > 1.0F) {
                offset = 1.0F;
            }
            scrollY = offset * hidden;
        }

        private boolean isOverArrow(double mouseX, double mouseY, boolean up) {
            int x = width - SCROLLBAR_WIDTH;
            int y = up ? 0 : height - SCROLLBAR_ARROW_HEIGHT;
            return mouseX >= x && mouseX < x + SCROLLBAR_WIDTH
                    && mouseY >= y && mouseY < y + SCROLLBAR_ARROW_HEIGHT;
        }

        private void scrollBy(float delta) {
            scrollY += delta;
            int hidden = hiddenAmount();
            if (scrollY < 0) {
                scrollY = 0;
            } else if (scrollY > hidden) {
                scrollY = hidden;
            }
        }

        @Override
        public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input) {
            InputConstants.Key key = input.getKey();
            if (key.getType() != InputConstants.Type.MOUSE || key.getValue() != 0) {
                return false;
            }

            int barX = width - SCROLLBAR_WIDTH;
            if (mouseX < barX || hiddenAmount() <= 0) {
                return false;
            }

            boolean overUp = isOverArrow(mouseX, mouseY, true);
            boolean overDown = isOverArrow(mouseX, mouseY, false);
            int[] marker = markerGeometry();
            boolean overMarker = !overUp && !overDown
                    && mouseY >= marker[0] && mouseY < marker[0] + marker[1];

            if (input.isSimulate()) {
                return true;
            }

            dragging = false;
            if (overUp) {
                scrollBy(-ARROW_SCROLL_STEP);
                return true;
            }
            if (overDown) {
                scrollBy(ARROW_SCROLL_STEP);
                return true;
            }
            if (overMarker) {
                dragging = true;
                dragOriginY = mouseY - marker[0];
                return true;
            }

            moveMarkerTo(mouseY - marker[1] / 2.0);
            dragging = true;
            dragOriginY = mouseY - markerGeometry()[0];
            return true;
        }

        @Override
        public boolean handleMouseScrolled(double mouseX, double mouseY,
                                           double scrollDeltaX, double scrollDeltaY) {
            return scrollFromWheel(scrollDeltaY);
        }

        private boolean scrollFromWheel(double scrollDeltaY) {
            if (hiddenAmount() <= 0 || scrollDeltaY == 0) {
                return false;
            }
            scrollBy((float) (-scrollDeltaY * WHEEL_SCROLL_STEP));
            return true;
        }

        @Override
        public boolean handleMouseDragged(double mouseX, double mouseY,
                                          InputConstants.Key mouseKey, double dragX, double dragY) {
            if (!dragging || mouseKey.getValue() != InputConstants.MOUSE_BUTTON_LEFT) {
                return false;
            }
            moveMarkerTo(mouseY - dragOriginY);
            return true;
        }
    }

    private static final class PageScrollRelay implements IJeiInputHandler {
        private final MaterialScrollWidget widget;

        private PageScrollRelay(MaterialScrollWidget widget) {
            this.widget = widget;
        }

        @Override
        public ScreenRectangle getArea() {
            return new ScreenRectangle(0, 0, CATEGORY_WIDTH, CATEGORY_HEIGHT);
        }

        @Override
        public boolean handleMouseScrolled(double mouseX, double mouseY,
                                           double scrollDeltaX, double scrollDeltaY) {
            return widget.scrollFromWheel(scrollDeltaY);
        }
    }

    public static class MaterialCategory implements IRecipeCategory<Material> {
        private final IDrawable icon;
        private final Component localizedName;

        public MaterialCategory(IGuiHelper guiHelper) {
            this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                    new ItemStack(Items.IRON_INGOT));
            this.localizedName = Component.translatable(LocalizationKeys.JEI_MATERIALS);
        }

        @Override
        public RecipeType<Material> getRecipeType() {
            return MATERIAL_TYPE;
        }

        @Override
        public Component getTitle() {
            return localizedName;
        }

        @Override
        public int getWidth() {
            return CATEGORY_WIDTH;
        }

        @Override
        public int getHeight() {
            return CATEGORY_HEIGHT;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Material material, IFocusGroup focuses) {
            List<ItemStack> displayStacks = getMaterialDisplayStacks(material);

            if (!displayStacks.isEmpty()) {
                Ingredient combinedIngredient = Ingredient.of(displayStacks.toArray(new ItemStack[0]));
                builder.addSlot(RecipeIngredientRole.INPUT, HEADER_SLOT_X, HEADER_SLOT_Y)
                        .setStandardSlotBackground()
                        .addIngredients(combinedIngredient);
            }
        }

        @Override
        public void draw(Material material, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics,
                         double mouseX, double mouseY) {
            CachedContent cached = getCachedContent(material);
            Font font = Minecraft.getInstance().font;

            guiGraphics.fill(0, 0, CATEGORY_WIDTH, CATEGORY_HEIGHT, PAGE_BACKGROUND);

            drawPanel(guiGraphics, HEADER_X, HEADER_Y, HEADER_WIDTH, HEADER_HEIGHT);
            guiGraphics.drawString(font, "\u00a7l" + ellipsize(font, cached.materialName, HEADER_TEXT_WIDTH),
                    HEADER_TEXT_X, HEADER_TITLE_Y, COLOR_TITLE, false);

            drawMetaLine(guiGraphics, font, translation(LocalizationKeys.ID), cached.materialId, HEADER_ID_Y);
            drawMetaLine(guiGraphics, font, translation(LocalizationKeys.TYPE), cached.materialType, HEADER_TYPE_Y);

            drawPanel(guiGraphics, CONTENT_X, CONTENT_Y, CONTENT_WIDTH, CONTENT_HEIGHT);
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, Material material, IFocusGroup focuses) {
            CachedContent cached = getCachedContent(material);

            if (cached.lines.isEmpty()) {
                builder.addText(Component.translatable(LocalizationKeys.NO_INFO),
                                VIEWPORT_WIDTH - SCROLLBAR_WIDTH, VIEWPORT_HEIGHT)
                        .setPosition(VIEWPORT_X, VIEWPORT_Y)
                        .setColor(COLOR_LABEL);
                return;
            }

            MaterialScrollWidget widget = new MaterialScrollWidget(
                    VIEWPORT_X, VIEWPORT_Y, VIEWPORT_WIDTH, VIEWPORT_HEIGHT,
                    cached.lines, cached.contentHeight);
            builder.addWidget(widget);
            builder.addInputHandler(widget);
            builder.addInputHandler(new PageScrollRelay(widget));
        }
    }
}

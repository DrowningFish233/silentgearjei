package com.drowningfish233.silentgearjei.compat.jei;

import com.drowningfish233.silentgearjei.SilentGearJei;
import com.drowningfish233.silentgearjei.Utils.JEI.LocalizationKeys;
import com.drowningfish233.silentgearjei.Utils.JEI.SilentGearJeiUtils;
import static com.drowningfish233.silentgearjei.Utils.JEI.JeiLayoutConstants.*;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.silentchaos512.gear.api.item.GearType;
import net.silentchaos512.gear.api.material.Material;
import net.silentchaos512.gear.api.part.PartType;
import net.silentchaos512.gear.api.traits.TraitInstance;
import net.silentchaos512.gear.api.util.PropertyKey;
import net.silentchaos512.gear.gear.material.MaterialInstance;
import net.silentchaos512.gear.gear.trait.Trait;
import net.silentchaos512.gear.setup.SgRegistries;
import net.silentchaos512.gear.setup.gear.GearProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@JeiPlugin
public class SilentGearTraitsJeiPlugin implements IModPlugin {
    public static final String MODID = SilentGearJei.MODID;
    private static final ResourceLocation PLUGIN_UID = ResourceLocation.tryParse(MODID + ":silentgear_traits");

    public static final RecipeType<Trait> TRAIT_TYPE =
            RecipeType.create(MODID, "silentgear_trait", Trait.class);

    private static final Map<ResourceLocation, List<Material>> TRAIT_TO_MATERIALS_CACHE = new ConcurrentHashMap<>();
    private static final Map<Material, List<ItemStack>> MATERIAL_DISPLAY_CACHE = new ConcurrentHashMap<>();
    private static List<GearType> ALL_GEAR_TYPES = null;
    private static List<PartType> ALL_PART_TYPES = null;

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new TraitCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        buildCache();

        List<Trait> allTraits = SilentGearJeiUtils.getAllTraitsSorted();
        registration.addRecipes(TRAIT_TYPE, allTraits);
    }

    private static void buildCache() {
        TRAIT_TO_MATERIALS_CACHE.clear();
        MATERIAL_DISPLAY_CACHE.clear();

        if (ALL_GEAR_TYPES == null) {
            ALL_GEAR_TYPES = new ArrayList<>();
            Registry<GearType> gearTypeRegistry = SgRegistries.GEAR_TYPE;
            for (GearType gearType : gearTypeRegistry) {
                ALL_GEAR_TYPES.add(gearType);
            }
        }

        if (ALL_PART_TYPES == null) {
            ALL_PART_TYPES = new ArrayList<>();
            for (PartType partType : SgRegistries.PART_TYPE) {
                ALL_PART_TYPES.add(partType);
            }
        }

        var traitProperty = GearProperties.TRAITS.get();

        List<Material> allMaterials = SgRegistries.MATERIAL.getValues(true);

        for (Material material : allMaterials) {
            MaterialInstance instance = MaterialInstance.of(material);

            Set<ResourceLocation> traitsInMaterial = new HashSet<>();

            for (PartType partType : ALL_PART_TYPES) {
                for (GearType gearType : ALL_GEAR_TYPES) {
                    try {
                        var mods = instance.getPropertyModifiers(partType, PropertyKey.of(traitProperty, gearType));

                        for (var mod : mods) {
                            for (TraitInstance traitInstance : mod.value()) {
                                if (traitInstance.isValid()) {
                                    traitsInMaterial.add(traitInstance.getTraitId());
                                }
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }

            for (ResourceLocation traitId : traitsInMaterial) {
                TRAIT_TO_MATERIALS_CACHE
                        .computeIfAbsent(traitId, k -> new ArrayList<>())
                        .add(material);
            }

            computeMaterialDisplayStacks(material);
        }
    }

    private static List<ItemStack> computeMaterialDisplayStacks(Material material) {
        return MATERIAL_DISPLAY_CACHE.computeIfAbsent(material, m -> {
            List<ItemStack> stacks = new ArrayList<>();
            ItemStack displayStack = SilentGearJeiUtils.getMaterialDisplayStack(m);
            if (!displayStack.isEmpty()) {
                stacks.add(displayStack);
            } else {
                MaterialInstance materialInstance = MaterialInstance.of(m);
                Ingredient ingredient = materialInstance.getIngredient();
                ItemStack[] ingredientStacks = ingredient.getItems();
                for (ItemStack stack : ingredientStacks) {
                    if (!stack.isEmpty()) {
                        stacks.add(stack);
                    }
                }
            }
            return stacks;
        });
    }

    private static List<Material> getMaterialsWithTrait(Trait trait) {
        ResourceLocation traitId = SgRegistries.TRAIT.getKey(trait);
        List<Material> materials = TRAIT_TO_MATERIALS_CACHE.get(traitId);
        return materials != null ? materials : Collections.emptyList();
    }

    private static List<ItemStack> getMaterialDisplayStacks(Material material) {
        List<ItemStack> stacks = MATERIAL_DISPLAY_CACHE.get(material);
        return stacks != null ? stacks : Collections.emptyList();
    }

    public static class TraitCategory implements IRecipeCategory<Trait> {

        private final IDrawable icon;
        private final IDrawable slotBackground;
        private final Component localizedName;

        public TraitCategory(IGuiHelper guiHelper) {
            this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
                    new ItemStack(Items.ENCHANTED_BOOK));
            this.slotBackground = guiHelper.getSlotDrawable();
            this.localizedName = Component.translatable(LocalizationKeys.JEI_TRAITS);
        }

        @Override
        public RecipeType<Trait> getRecipeType() {
            return TRAIT_TYPE;
        }

        @Override
        public Component getTitle() {
            return localizedName;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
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
        public void setRecipe(IRecipeLayoutBuilder builder, Trait trait, IFocusGroup focuses) {
            List<ItemStack> materialStacks = collectMaterialStacks(trait);
            if (materialStacks.isEmpty()) {
                return;
            }

            builder.addSlot(RecipeIngredientRole.INPUT, HEADER_SLOT_X, HEADER_SLOT_Y)
                    .addIngredients(Ingredient.of(materialStacks.toArray(new ItemStack[0])))
                    .setStandardSlotBackground();
        }

        private static List<ItemStack> collectMaterialStacks(Trait trait) {
            Map<Item, Integer> counts = new LinkedHashMap<>();
            Map<Item, ItemStack> samples = new LinkedHashMap<>();

            for (Material material : SilentGearTraitsJeiPlugin.getMaterialsWithTrait(trait)) {
                for (ItemStack stack : SilentGearTraitsJeiPlugin.getMaterialDisplayStacks(material)) {
                    if (stack.isEmpty()) {
                        continue;
                    }
                    Item item = stack.getItem();
                    samples.putIfAbsent(item, stack);
                    counts.merge(item, 1, Integer::sum);
                }
            }

            List<ItemStack> result = new ArrayList<>();
            for (Map.Entry<Item, ItemStack> entry : samples.entrySet()) {
                ItemStack display = entry.getValue().copy();
                display.setCount(Math.min(counts.getOrDefault(entry.getKey(), 1), 64));
                result.add(display);
            }
            return result;
        }

        @Override
        public void draw(Trait trait, IRecipeSlotsView slotsView, GuiGraphics guiGraphics,
                         double mouseX, double mouseY) {
            Font font = Minecraft.getInstance().font;

            guiGraphics.fill(0, 0, CATEGORY_WIDTH, CATEGORY_HEIGHT, PAGE_BACKGROUND);

            drawPanel(guiGraphics, HEADER_X, HEADER_Y, HEADER_WIDTH, HEADER_HEIGHT);
            drawPanel(guiGraphics, CONTENT_X, CONTENT_Y, CONTENT_WIDTH, CONTENT_HEIGHT);

            String name = SilentGearJeiUtils.getTraitDisplayName(trait).getString();
            guiGraphics.drawString(font, "\u00a7l" + ellipsize(font, name, HEADER_TEXT_WIDTH),
                    HEADER_TEXT_X, HEADER_TITLE_Y, COLOR_TITLE, false);

            drawMetaLine(guiGraphics, font, Component.translatable(LocalizationKeys.ID),
                    String.valueOf(SilentGearJeiUtils.getTraitId(trait)), HEADER_ID_Y);
            drawMetaLine(guiGraphics, font, Component.translatable(LocalizationKeys.MAX_LEVEL),
                    String.valueOf(trait.getMaxLevel()), HEADER_LEVEL_Y);

            guiGraphics.drawString(font,
                    "\u00a7l" + Component.translatable(LocalizationKeys.DESCRIPTION).getString(),
                    TRAITS_TEXT_LEFT, TRAITS_SECTION_TITLE_Y, COLOR_TITLE, false);

            String description = SilentGearJeiUtils.getTraitDescription(trait).getString();
            if (description == null || description.isBlank()) {
                guiGraphics.drawString(font,
                        Component.translatable(LocalizationKeys.NO_DESCRIPTION).getString(),
                        TRAITS_TEXT_LEFT, TRAITS_DESCRIPTION_Y, COLOR_EMPTY, false);
                return;
            }

            int width = CONTENT_WIDTH - 2 * TRAITS_TEXT_LEFT;
            int bottom = CONTENT_Y + CONTENT_HEIGHT - 4;
            int y = TRAITS_DESCRIPTION_Y;
            for (String paragraph : description.split("\n")) {
                for (FormattedText line : font.getSplitter().splitLines(paragraph, width, Style.EMPTY)) {
                    if (y + LINE_HEIGHT > bottom) {
                        return;
                    }
                    guiGraphics.drawString(font, line.getString(), TRAITS_TEXT_LEFT, y, COLOR_META_VALUE, false);
                    y += LINE_HEIGHT;
                }
            }
        }

        private static void drawPanel(GuiGraphics guiGraphics, int x, int y, int width, int height) {
            guiGraphics.fill(x, y, x + width, y + height, PANEL_BORDER_DARK);
            guiGraphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, PANEL_BORDER_LIGHT);
            guiGraphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, PANEL_FILL);
        }

        private static void drawMetaLine(GuiGraphics guiGraphics, Font font, Component label,
                                         String value, int y) {
            String labelText = label.getString();
            guiGraphics.drawString(font, labelText, HEADER_TEXT_X, y, COLOR_META_LABEL, false);
            int valueX = HEADER_TEXT_X + font.width(labelText) + 4;
            int valueWidth = HEADER_TEXT_X + HEADER_TEXT_WIDTH - valueX;
            guiGraphics.drawString(font, ellipsize(font, value, valueWidth), valueX, y, COLOR_META_VALUE, false);
        }

        private static String ellipsize(Font font, String text, int maxWidth) {
            if (maxWidth <= 0) {
                return "";
            }
            if (font.width(text) <= maxWidth) {
                return text;
            }
            String ellipsis = "...";
            return font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width(ellipsis))) + ellipsis;
        }
    }
}

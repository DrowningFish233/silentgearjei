package com.drowningfish233.silentgearjei.mixin.client;

import com.drowningfish233.silentgearjei.Config;
import com.drowningfish233.silentgearjei.Utils.JEI.PartTypeSearchTerms;
import com.drowningfish233.silentgearjei.Utils.JEI.TraitSearchTerms;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.gui.ingredients.ListElementInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Adds Silent Gear trait / part type names to JEI's ingredient search index.
 * <p>
 * JEI 19.76 builds the searchable strings for a list element in
 * {@code ListElementInfo#getTooltipStrings(IIngredientFilterConfig, IIngredientManager)} and that method
 * is {@code final}, so the old "wrap createFromElement" approach can no longer be used. Instead the
 * strings are appended after the vanilla tooltip strings have been collected.
 */
@Mixin(value = ListElementInfo.class, remap = false)
@OnlyIn(Dist.CLIENT)
public class ListElementInfoMixin {

    @Inject(method = "getTooltipStrings", at = @At("RETURN"), cancellable = true)
    private void silentgearjei$addSearchTerms(IIngredientFilterConfig filterConfig,
                                              IIngredientManager ingredientManager,
                                              CallbackInfoReturnable<Set<String>> cir) {
        if (!Config.CLIENT.enableSearchTerms.get()) {
            return;
        }

        ListElementInfo<?> element = (ListElementInfo<?>) (Object) this;
        ItemStack stack = element.getTypedIngredient().getItemStack().orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) {
            return;
        }

        Set<String> terms = new LinkedHashSet<>();
        if (Config.CLIENT.enableTraitSearch.get()) {
            terms.addAll(TraitSearchTerms.collect(stack));
        }
        if (Config.CLIENT.enablePartTypeSearch.get()) {
            terms.addAll(PartTypeSearchTerms.collect(stack));
        }
        if (terms.isEmpty()) {
            return;
        }

        Set<String> searchStrings = new LinkedHashSet<>(cir.getReturnValue());
        searchStrings.addAll(terms);
        cir.setReturnValue(searchStrings);
    }
}

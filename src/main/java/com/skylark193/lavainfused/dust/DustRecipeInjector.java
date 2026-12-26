package com.skylark193.lavainfused.dust;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.event.ModifyRecipeJsonsEvent;

/**
 * Ensures every detected dust has a smelting recipe to its matching ingot,
 * injecting one when no existing recipe already covers the pair.
 *
 * <p>Coverage deliberately spans every dust detected by {@link DustCatalog}
 * (generated and other mods' dusts with a matching ingot), matching the
 * feature requirement that all detected dusts have a dust-to-ingot smelting
 * recipe. Condition-gated recipes are not treated as coverage because
 * conditions are evaluated after this event and may discard them.</p>
 */
public final class DustRecipeInjector {
    private static final int COOK_TIME_TICKS = 200;
    private static final float EXPERIENCE = 0.1F;

    private DustRecipeInjector() {}

    /** Handles {@link ModifyRecipeJsonsEvent} on the NeoForge event bus. */
    public static void onModifyRecipeJsons(ModifyRecipeJsonsEvent event) {
        Map<Identifier, JsonElement> recipeJsons = event.getRecipeJsons();
        List<DustCatalog.DustEntry> entries = DustCatalog.allEntries();
        List<DustCatalog.DustEntry> missing = new ArrayList<>();
        for (DustCatalog.DustEntry entry : entries) {
            if (!entry.hasIngot()) {
                continue;
            }
            String dustId = entry.dustId().toString();
            String ingotId = entry.ingotId().toString();
            if (!DustRecipeMatcher.hasExistingSmelting(
                    recipeJsons, dustId, entry.material(), ingotId)) {
                missing.add(entry);
            }
        }
        if (missing.isEmpty()) {
            return;
        }

        int injected = 0;
        for (DustCatalog.DustEntry entry : missing) {
            Identifier recipeId = uniqueRecipeId(recipeJsons, entry);
            recipeJsons.put(recipeId, buildSmeltingRecipe(entry));
            injected++;
        }
        LavaInfused.LOGGER.info(
                "Injected {} dust-to-ingot smelting recipe(s) for dusts without a smelting recipe",
                injected);
    }

    private static Identifier uniqueRecipeId(
            Map<Identifier, JsonElement> recipeJsons, DustCatalog.DustEntry entry) {
        String basePath = entry.dustId().getPath() + "_to_" + entry.ingotId().getPath() + "_smelting";
        Identifier candidate = Identifier.fromNamespaceAndPath(LavaInfused.MODID, basePath);
        if (!recipeJsons.containsKey(candidate)) {
            return candidate;
        }
        Identifier prefixed = Identifier.fromNamespaceAndPath(
                LavaInfused.MODID,
                entry.dustId().getNamespace() + "_" + basePath);
        if (!recipeJsons.containsKey(prefixed)) {
            return prefixed;
        }
        int suffix = 2;
        while (true) {
            Identifier numbered = Identifier.fromNamespaceAndPath(
                    LavaInfused.MODID,
                    entry.dustId().getNamespace() + "_" + basePath + "_" + suffix);
            if (!recipeJsons.containsKey(numbered)) {
                return numbered;
            }
            suffix++;
        }
    }

    private static JsonObject buildSmeltingRecipe(DustCatalog.DustEntry entry) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:smelting");
        recipe.addProperty("category", "misc");
        recipe.addProperty("cookingtime", COOK_TIME_TICKS);
        recipe.addProperty("experience", EXPERIENCE);
        recipe.addProperty("ingredient", entry.dustId().toString());

        JsonObject result = new JsonObject();
        result.addProperty("id", entry.ingotId().toString());
        recipe.add("result", result);
        return recipe;
    }
}

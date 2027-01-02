package com.skylark193.lavainfused.dust;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.ModifyRecipeJsonsEvent;
import org.jspecify.annotations.Nullable;

/**
 * Injects runtime recipes derived from the dynamic dust system each time the recipe manager reloads:
 * <ul>
 * <li>a smelting recipe converting each dust into the material's ingot, unless an equivalent recipe already exists</li>
 * <li>a crushing recipe converting each material's raw ore(s) into two dusts</li>
 * </ul>
 * Stateless: nothing is cached between reloads.
 */
public final class DynamicRecipes {
    private static final String SMELTING_TYPE = "minecraft:smelting";
    private static final String CRUSHING_TYPE = LavaInfused.MODID + ":crushing";
    private static final int SMELTING_TIME = 200;
    private static final float SMELTING_EXPERIENCE = 0.1F;
    private static final int CRUSHING_TIME = 200;
    private static final int CRUSHING_COUNT = 2;
    private static final String COMMON_TAG_NAMESPACE = "c";

    private DynamicRecipes() {
    }

    private record IngredientInfo(Set<Identifier> itemIds, Set<Identifier> tagIds) {
        static final IngredientInfo EMPTY = new IngredientInfo(Set.of(), Set.of());
    }

    private record SmeltInfo(IngredientInfo ingredient, @Nullable Identifier resultId) {
    }

    public static void onModifyRecipeJsons(ModifyRecipeJsonsEvent event) {
        if (!DynamicDusts.initialized()) {
            return;
        }
        Collection<DynamicDusts.DustMaterial> materials = DynamicDusts.materials();
        if (materials.isEmpty()) {
            return;
        }

        Map<Identifier, JsonElement> recipeJsons = event.getRecipeJsons();
        Optional<HolderGetter<Item>> itemGetter = event.getOps().getter(Registries.ITEM);
        Map<Identifier, Set<Item>> resolvedTagCache = new HashMap<>();

        // Scan existing smelting recipes once, in deterministic recipe-id order.
        List<Map.Entry<Identifier, JsonElement>> sortedEntries = new ArrayList<>(recipeJsons.entrySet());
        sortedEntries.sort(Comparator.comparing(entry -> entry.getKey().toString()));
        List<SmeltInfo> smeltingRecipes = new ArrayList<>();
        for (Map.Entry<Identifier, JsonElement> entry : sortedEntries) {
            if (!(entry.getValue() instanceof JsonObject recipe)) {
                continue;
            }
            JsonElement type = recipe.get("type");
            if (type == null || !type.isJsonPrimitive() || !type.getAsJsonPrimitive().isString()
                    || !SMELTING_TYPE.equals(type.getAsString())) {
                continue;
            }
            IngredientInfo ingredient = parseIngredient(recipe.get("ingredient"));
            if (ingredient.itemIds().isEmpty() && ingredient.tagIds().isEmpty()) {
                continue;
            }
            Identifier resultId = parseResultId(recipe.get("result"));
            smeltingRecipes.add(new SmeltInfo(ingredient, resultId));
        }

        int smeltingInjected = 0;
        int smeltingAlreadyCovered = 0;
        int smeltingSkippedNoIngot = 0;
        int crushingInjected = 0;
        int crushingAlreadyPresent = 0;

        for (DynamicDusts.DustMaterial material : materials) {
            Identifier dustId = material.dustId();
            if (dustId == null) {
                continue;
            }
            String name = material.material();

            // Resolve raw ore -> ingot from existing smelting recipes, falling back to an ingot item by name.
            Set<Identifier> rawItemIds = new HashSet<>(material.rawOreIds());
            Set<Item> rawItems = new HashSet<>(material.rawOreItems());
            Set<Identifier> rawTagIds = Set.of(
                    Identifier.fromNamespaceAndPath(COMMON_TAG_NAMESPACE, "raw_materials/" + name));

            Identifier fallbackIngot = DynamicDusts.fallbackIngotId(name).orElse(null);
            Identifier ingotId = null;
            // Prefer a raw-ore smelting recipe that produces the material's own ingot; if none matches,
            // fall back to the ingot item found by name, and finally to any raw-ore smelting result.
            for (SmeltInfo smelt : smeltingRecipes) {
                if (smelt.resultId() == null || fallbackIngot == null || !smelt.resultId().equals(fallbackIngot)) {
                    continue;
                }
                if (ingredientMatches(smelt.ingredient(), rawItems, rawItemIds, rawTagIds, itemGetter, resolvedTagCache)) {
                    ingotId = smelt.resultId();
                    break;
                }
            }
            if (ingotId == null) {
                ingotId = fallbackIngot;
            }
            if (ingotId == null) {
                for (SmeltInfo smelt : smeltingRecipes) {
                    if (smelt.resultId() == null) {
                        continue;
                    }
                    if (ingredientMatches(smelt.ingredient(), rawItems, rawItemIds, rawTagIds, itemGetter, resolvedTagCache)) {
                        ingotId = smelt.resultId();
                        break;
                    }
                }
            }

            // Smelting: dust -> ingot, unless an equivalent recipe already exists.
            if (ingotId == null) {
                smeltingSkippedNoIngot++;
            } else {
                Set<Identifier> dustItemIds = Set.of(dustId);
                Set<Item> dustItems = Set.of(material.dustItem());
                Set<Identifier> dustTagIds = Set.of(
                        Identifier.fromNamespaceAndPath(COMMON_TAG_NAMESPACE, "dusts/" + name),
                        Identifier.fromNamespaceAndPath(COMMON_TAG_NAMESPACE, "dusts"));
                boolean covered = false;
                for (SmeltInfo smelt : smeltingRecipes) {
                    if (smelt.resultId() != null
                            && smelt.resultId().equals(ingotId)
                            && ingredientMatches(smelt.ingredient(), dustItems, dustItemIds, dustTagIds, itemGetter, resolvedTagCache)) {
                        covered = true;
                        break;
                    }
                }
                Identifier smeltRecipeId = Identifier.fromNamespaceAndPath(LavaInfused.MODID, name + "_dust_from_smelting");
                if (covered || recipeJsons.containsKey(smeltRecipeId)) {
                    smeltingAlreadyCovered++;
                } else {
                    JsonObject recipe = new JsonObject();
                    recipe.addProperty("type", SMELTING_TYPE);
                    recipe.addProperty("category", "misc");
                    recipe.addProperty("cookingtime", SMELTING_TIME);
                    recipe.addProperty("experience", SMELTING_EXPERIENCE);
                    recipe.addProperty("ingredient", dustId.toString());
                    JsonObject result = new JsonObject();
                    result.addProperty("id", ingotId.toString());
                    recipe.add("result", result);
                    if (recipeJsons.putIfAbsent(smeltRecipeId, recipe) == null) {
                        smeltingInjected++;
                    } else {
                        smeltingAlreadyCovered++;
                    }
                }
            }

            // Crushing: raw ore(s) -> 2 dusts.
            Identifier crushingRecipeId = Identifier.fromNamespaceAndPath(LavaInfused.MODID, name + "_crushing");
            if (recipeJsons.containsKey(crushingRecipeId)) {
                crushingAlreadyPresent++;
            } else {
                List<Identifier> rawOreIds = material.rawOreIds();
                if (rawOreIds.isEmpty()) {
                    continue;
                }
                JsonObject recipe = new JsonObject();
                recipe.addProperty("type", CRUSHING_TYPE);
                if (rawOreIds.size() == 1) {
                    recipe.addProperty("ingredient", rawOreIds.get(0).toString());
                } else {
                    JsonArray ingredients = new JsonArray();
                    for (Identifier rawOreId : rawOreIds) {
                        ingredients.add(rawOreId.toString());
                    }
                    recipe.add("ingredient", ingredients);
                }
                JsonObject result = new JsonObject();
                result.addProperty("id", dustId.toString());
                result.addProperty("count", CRUSHING_COUNT);
                recipe.add("result", result);
                recipe.addProperty("cookingtime", CRUSHING_TIME);
                if (recipeJsons.putIfAbsent(crushingRecipeId, recipe) == null) {
                    crushingInjected++;
                } else {
                    crushingAlreadyPresent++;
                }
            }
        }

        LavaInfused.LOGGER.info(
                "Dynamic dust recipes: injected {} smelting and {} crushing recipes ({} smelting already covered, {} without ingot, {} crushing already present)",
                smeltingInjected,
                crushingInjected,
                smeltingAlreadyCovered,
                smeltingSkippedNoIngot,
                crushingAlreadyPresent);
    }

    private static boolean ingredientMatches(
            IngredientInfo ingredient,
            Set<Item> targetItems,
            Set<Identifier> targetItemIds,
            Set<Identifier> targetTagIds,
            Optional<HolderGetter<Item>> itemGetter,
            Map<Identifier, Set<Item>> resolvedTagCache) {
        for (Identifier itemId : ingredient.itemIds()) {
            if (targetItemIds.contains(itemId)) {
                return true;
            }
        }
        for (Identifier tagId : ingredient.tagIds()) {
            if (targetTagIds.contains(tagId)) {
                return true;
            }
        }
        if (itemGetter.isPresent()) {
            for (Identifier tagId : ingredient.tagIds()) {
                Set<Item> members = resolveTag(itemGetter.get(), tagId, resolvedTagCache);
                if (members.isEmpty()) {
                    continue;
                }
                for (Item target : targetItems) {
                    if (members.contains(target)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static Set<Item> resolveTag(HolderGetter<Item> getter, Identifier tagId, Map<Identifier, Set<Item>> cache) {
        Set<Item> cached = cache.get(tagId);
        if (cached != null) {
            return cached;
        }
        Set<Item> members = Set.of();
        try {
            Optional<HolderSet.Named<Item>> holderSet = getter.get(TagKey.create(Registries.ITEM, tagId));
            if (holderSet.isPresent()) {
                Set<Item> items = new HashSet<>();
                for (Holder<Item> holder : holderSet.get()) {
                    items.add(holder.value());
                }
                members = Set.copyOf(items);
            }
        } catch (RuntimeException ignored) {
            // Tags may not be bound yet during early recipe preparation; direct id/tag matching still applies.
            members = Set.of();
        }
        cache.put(tagId, members);
        return members;
    }

    private static IngredientInfo parseIngredient(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return IngredientInfo.EMPTY;
        }
        Set<Identifier> itemIds = new HashSet<>();
        Set<Identifier> tagIds = new HashSet<>();
        collectIngredient(element, itemIds, tagIds);
        return new IngredientInfo(Set.copyOf(itemIds), Set.copyOf(tagIds));
    }

    private static void collectIngredient(JsonElement element, Set<Identifier> itemIds, Set<Identifier> tagIds) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonPrimitive()) {
            if (element.getAsJsonPrimitive().isString()) {
                parseIngredientString(element.getAsString(), itemIds, tagIds);
            }
            return;
        }
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectIngredient(child, itemIds, tagIds);
            }
            return;
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            for (String key : List.of("item", "id", "tag", "items", "children", "ingredients")) {
                if (object.has(key)) {
                    collectIngredient(object.get(key), itemIds, tagIds);
                }
            }
        }
    }

    private static void parseIngredientString(String raw, Set<Identifier> itemIds, Set<Identifier> tagIds) {
        if (raw.isEmpty()) {
            return;
        }
        if (raw.charAt(0) == '#') {
            Identifier tagId = Identifier.tryParse(raw.substring(1));
            if (tagId != null) {
                tagIds.add(tagId);
            }
        } else {
            Identifier itemId = Identifier.tryParse(raw);
            if (itemId != null) {
                itemIds.add(itemId);
            }
        }
    }

    private static @Nullable Identifier parseResultId(@Nullable JsonElement result) {
        if (result == null || result.isJsonNull()) {
            return null;
        }
        if (result.isJsonPrimitive() && result.getAsJsonPrimitive().isString()) {
            return Identifier.tryParse(result.getAsString());
        }
        if (result.isJsonObject()) {
            JsonObject object = result.getAsJsonObject();
            for (String key : List.of("id", "item")) {
                JsonElement value = object.get(key);
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    Identifier parsed = Identifier.tryParse(value.getAsString());
                    if (parsed != null) {
                        return parsed;
                    }
                }
            }
        }
        return null;
    }
}

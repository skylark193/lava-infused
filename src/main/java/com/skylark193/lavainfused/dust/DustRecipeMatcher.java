package com.skylark193.lavainfused.dust;

import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Pure JSON checks used to detect existing dust-to-ingot smelting recipes.
 *
 * <p>Operates on pre-parsed Gson trees and string ids only so it can be unit
 * tested without Minecraft registries.</p>
 */
public final class DustRecipeMatcher {
    private static final String SMELTING_TYPE = "minecraft:smelting";
    /** Condition-gated recipes may be discarded after this event, so they cannot be trusted as coverage. */
    private static final String CONDITIONS_KEY = "neoforge:conditions";

    private DustRecipeMatcher() {}

    /**
     * Whether any recipe in the map already smelts the given dust into the
     * given ingot, directly or through a common dust tag.
     */
    public static boolean hasExistingSmelting(
            Map<?, JsonElement> recipeJsons,
            String dustId,
            String material,
            String ingotId) {
        if (recipeJsons == null || dustId == null || ingotId == null) {
            return false;
        }
        for (JsonElement element : recipeJsons.values()) {
            if (element != null && element.isJsonObject()
                    && matchesSmelting(element.getAsJsonObject(), dustId, material, ingotId)) {
                return true;
            }
        }
        return false;
    }

    /** Whether one recipe JSON is a smelting recipe for the dust and ingot. */
    public static boolean matchesSmelting(
            JsonObject recipe, String dustId, String material, String ingotId) {
        if (recipe == null) {
            return false;
        }
        try {
            if (recipe.has(CONDITIONS_KEY)) {
                return false;
            }
            if (!isSmeltingType(recipe.get("type"))) {
                return false;
            }
            JsonElement ingredient = recipe.get("ingredient");
            if (ingredient == null || !ingredientCoversDust(ingredient, dustId, material)) {
                return false;
            }
            String result = resultId(recipe.get("result"));
            return ingotId.equals(result);
        } catch (RuntimeException ignored) {
            // Malformed or unexpected recipe shapes must not break recipe loading.
            return false;
        }
    }

    /** Whether an ingredient JSON references the dust item or a common dust tag. */
    public static boolean ingredientCoversDust(
            JsonElement ingredient, String dustId, String material) {
        if (ingredient == null || ingredient.isJsonNull()) {
            return false;
        }
        if (ingredient.isJsonPrimitive()) {
            return valueCoversDust(ingredient.getAsJsonPrimitive(), dustId, material);
        }
        if (ingredient.isJsonArray()) {
            JsonArray array = ingredient.getAsJsonArray();
            for (JsonElement child : array) {
                if (ingredientCoversDust(child, dustId, material)) {
                    return true;
                }
            }
            return false;
        }
        if (ingredient.isJsonObject()) {
            JsonObject object = ingredient.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                String key = entry.getKey();
                JsonElement value = entry.getValue();
                if (value == null || value.isJsonNull()) {
                    continue;
                }
                if (value.isJsonArray() || value.isJsonObject()) {
                    if (ingredientCoversDust(value, dustId, material)) {
                        return true;
                    }
                    continue;
                }
                if (!value.isJsonPrimitive()) {
                    continue;
                }
                JsonPrimitive primitive = value.getAsJsonPrimitive();
                if (!primitive.isString()) {
                    continue;
                }
                String text = primitive.getAsString();
                if ("tag".equals(key)) {
                    if (tagCoversDust(text.startsWith("#") ? text.substring(1) : text, material)) {
                        return true;
                    }
                } else if ("item".equals(key) || "id".equals(key)) {
                    if (valueCoversDust(primitive, dustId, material)) {
                        return true;
                    }
                }
            }
            return false;
        }
        return false;
    }

    /** Extracts the result item id from a recipe result JSON (string or object with {@code id}). */
    public static String resultId(JsonElement result) {
        if (result == null || result.isJsonNull()) {
            return null;
        }
        if (result.isJsonPrimitive() && result.getAsJsonPrimitive().isString()) {
            return result.getAsString();
        }
        if (result.isJsonObject()) {
            JsonObject object = result.getAsJsonObject();
            JsonElement id = object.get("id");
            if (id == null) {
                id = object.get("item");
            }
            if (id != null && id.isJsonPrimitive() && id.getAsJsonPrimitive().isString()) {
                return id.getAsString();
            }
        }
        return null;
    }

    private static boolean isSmeltingType(JsonElement typeElement) {
        if (typeElement == null || !typeElement.isJsonPrimitive()) {
            return false;
        }
        String type = typeElement.getAsString();
        return SMELTING_TYPE.equals(type) || "smelting".equals(type);
    }

    private static boolean valueCoversDust(
            JsonPrimitive primitive, String dustId, String material) {
        if (!primitive.isString()) {
            return false;
        }
        String value = primitive.getAsString();
        if (value.startsWith("#")) {
            return tagCoversDust(value.substring(1), material);
        }
        // Some recipe formats omit the leading '#' for tag ids.
        if (tagCoversDust(value, material)) {
            return true;
        }
        return dustId.equals(value);
    }

    private static boolean tagCoversDust(String tag, String material) {
        if (tag == null || tag.isEmpty()) {
            return false;
        }
        if ("c:dusts".equals(tag) || "forge:dusts".equals(tag)) {
            return true;
        }
        if (material != null && !material.isEmpty()) {
            return ("c:dusts/" + material).equals(tag)
                    || ("forge:dusts/" + material).equals(tag);
        }
        return false;
    }
}

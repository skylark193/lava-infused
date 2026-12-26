package com.skylark193.lavainfused.dust;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class DustRecipeMatcherTest {
    private static final String DUST_ID = "lavainfused:tin_dust";
    private static final String MATERIAL = "tin";
    private static final String INGOT_ID = "mymod:tin_ingot";

    private static JsonElement json(String text) {
        return JsonParser.parseString(text);
    }

    @Test
    void matchesDirectSmeltingWithStringOrObjectResult() {
        JsonObject stringResult = json("""
                {"type":"minecraft:smelting","ingredient":"lavainfused:tin_dust",
                 "result":"mymod:tin_ingot","cookingtime":200,"experience":0.1}
                """).getAsJsonObject();
        assertTrue(DustRecipeMatcher.matchesSmelting(stringResult, DUST_ID, MATERIAL, INGOT_ID));
        assertEquals(INGOT_ID, DustRecipeMatcher.resultId(stringResult.get("result")));

        JsonObject objectResult = json("""
                {"type":"minecraft:smelting","ingredient":{"item":"lavainfused:tin_dust"},
                 "result":{"id":"mymod:tin_ingot","count":1}}
                """).getAsJsonObject();
        assertTrue(DustRecipeMatcher.matchesSmelting(objectResult, DUST_ID, MATERIAL, INGOT_ID));
        assertEquals(INGOT_ID, DustRecipeMatcher.resultId(objectResult.get("result")));
    }

    @Test
    void matchesTagIngredientsForCommonDustConventions() {
        for (String tag : new String[] {
                "#c:dusts/tin", "#forge:dusts/tin", "#c:dusts", "#forge:dusts",
                "c:dusts/tin", "forge:dusts/tin"}) {
            JsonObject recipe = json("""
                    {"type":"minecraft:smelting","ingredient":"%s","result":"mymod:tin_ingot"}
                    """.formatted(tag)).getAsJsonObject();
            assertTrue(DustRecipeMatcher.matchesSmelting(recipe, DUST_ID, MATERIAL, INGOT_ID),
                    "Expected match for ingredient " + tag);
        }
    }

    @Test
    void matchesArraysAndNestedHolderSetObjects() {
        JsonObject arrayIngredient = json("""
                {"type":"minecraft:smelting","ingredient":["minecraft:iron_ingot","lavainfused:tin_dust"],
                 "result":"mymod:tin_ingot"}
                """).getAsJsonObject();
        assertTrue(DustRecipeMatcher.matchesSmelting(arrayIngredient, DUST_ID, MATERIAL, INGOT_ID));

        JsonObject nested = json("""
                {"type":"minecraft:smelting","ingredient":{"values":[{"id":"lavainfused:tin_dust"}]},
                 "result":"mymod:tin_ingot"}
                """).getAsJsonObject();
        assertTrue(DustRecipeMatcher.matchesSmelting(nested, DUST_ID, MATERIAL, INGOT_ID));
    }

    @Test
    void rejectsWrongTypeResultOrIngredient() {
        JsonObject wrongType = json("""
                {"type":"minecraft:blasting","ingredient":"lavainfused:tin_dust","result":"mymod:tin_ingot"}
                """).getAsJsonObject();
        assertFalse(DustRecipeMatcher.matchesSmelting(wrongType, DUST_ID, MATERIAL, INGOT_ID));

        JsonObject wrongIngot = json("""
                {"type":"minecraft:smelting","ingredient":"lavainfused:tin_dust","result":"mymod:lead_ingot"}
                """).getAsJsonObject();
        assertFalse(DustRecipeMatcher.matchesSmelting(wrongIngot, DUST_ID, MATERIAL, INGOT_ID));

        JsonObject wrongDust = json("""
                {"type":"minecraft:smelting","ingredient":"lavainfused:lead_dust","result":"mymod:tin_ingot"}
                """).getAsJsonObject();
        assertFalse(DustRecipeMatcher.matchesSmelting(wrongDust, DUST_ID, MATERIAL, INGOT_ID));

        JsonObject wrongTag = json("""
                {"type":"minecraft:smelting","ingredient":"#c:dusts/lead","result":"mymod:tin_ingot"}
                """).getAsJsonObject();
        assertFalse(DustRecipeMatcher.matchesSmelting(wrongTag, DUST_ID, MATERIAL, INGOT_ID));

        JsonObject conditional = json("""
                {"type":"minecraft:smelting","ingredient":"lavainfused:tin_dust",
                 "result":"mymod:tin_ingot",
                 "neoforge:conditions":[{"type":"neoforge:mod_loaded","modid":"absentmod"}]}
                """).getAsJsonObject();
        assertFalse(DustRecipeMatcher.matchesSmelting(conditional, DUST_ID, MATERIAL, INGOT_ID));

        assertFalse(DustRecipeMatcher.matchesSmelting(new JsonObject(), DUST_ID, MATERIAL, INGOT_ID));
        assertFalse(DustRecipeMatcher.matchesSmelting(null, DUST_ID, MATERIAL, INGOT_ID));
    }

    @Test
    void scansRecipeMapAndIgnoresMalformedEntries() {
        Map<String, JsonElement> recipes = new HashMap<>();
        recipes.put("broken", json("\"just a string\""));
        recipes.put("missing", new JsonObject());
        recipes.put("tin", json("""
                {"type":"minecraft:smelting","ingredient":"lavainfused:tin_dust","result":"mymod:tin_ingot"}
                """));
        assertTrue(DustRecipeMatcher.hasExistingSmelting(recipes, DUST_ID, MATERIAL, INGOT_ID));

        recipes.remove("tin");
        assertFalse(DustRecipeMatcher.hasExistingSmelting(recipes, DUST_ID, MATERIAL, INGOT_ID));
        assertFalse(DustRecipeMatcher.hasExistingSmelting(null, DUST_ID, MATERIAL, INGOT_ID));
    }

    @Test
    void extractsResultIdsSafely() {
        assertNull(DustRecipeMatcher.resultId(null));
        assertNull(DustRecipeMatcher.resultId(json("42")));
        assertNull(DustRecipeMatcher.resultId(json("{}")));
        assertEquals("mymod:tin_ingot", DustRecipeMatcher.resultId(json("\"mymod:tin_ingot\"")));
        assertEquals("mymod:tin_ingot", DustRecipeMatcher.resultId(json("{\"item\":\"mymod:tin_ingot\"}")));
    }
}

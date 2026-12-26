package com.skylark193.lavainfused.dust;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class DustMaterialsTest {
    @Test
    void parsesRawOrePathsInPrefixAndSuffixForm() {
        assertEquals(Optional.of("iron"), DustMaterials.rawMaterial("raw_iron"));
        assertEquals(Optional.of("tungsten_steel"), DustMaterials.rawMaterial("raw_tungsten_steel"));
        assertEquals(Optional.of("tin"), DustMaterials.rawMaterial("tin_raw"));
        assertEquals(Optional.empty(), DustMaterials.rawMaterial("iron_ingot"));
        assertEquals(Optional.empty(), DustMaterials.rawMaterial("raw_"));
        assertEquals(Optional.empty(), DustMaterials.rawMaterial("raw_Iron"));
        assertEquals(Optional.empty(), DustMaterials.rawMaterial(null));
    }

    @Test
    void parsesDustPathsInSuffixAndPrefixForm() {
        assertEquals(Optional.of("iron"), DustMaterials.dustMaterial("iron_dust"));
        assertEquals(Optional.of("netherite_scrap"), DustMaterials.dustMaterial("netherite_scrap_dust"));
        assertEquals(Optional.of("tin"), DustMaterials.dustMaterial("dust_tin"));
        assertEquals(Optional.empty(), DustMaterials.dustMaterial("dust_"));
        assertEquals(Optional.empty(), DustMaterials.dustMaterial("iron_ingot"));
    }

    @Test
    void parsesIngotPathsInSuffixAndPrefixForm() {
        assertEquals(Optional.of("iron"), DustMaterials.ingotMaterial("iron_ingot"));
        assertEquals(Optional.of("tin"), DustMaterials.ingotMaterial("ingot_tin"));
        assertEquals(Optional.empty(), DustMaterials.ingotMaterial("iron_dust"));
        assertEquals(Optional.empty(), DustMaterials.ingotMaterial("ingot_"));
    }

    @Test
    void canonicalPathsPreferStandardNaming() {
        assertEquals("iron_dust", DustMaterials.generatedDustPath("iron"));
        assertTrue(DustMaterials.isCanonicalDustPath("iron_dust", "iron"));
        assertFalse(DustMaterials.isCanonicalDustPath("dust_iron", "iron"));
        assertTrue(DustMaterials.isCanonicalIngotPath("iron_ingot", "iron"));
        assertFalse(DustMaterials.isCanonicalIngotPath("ingot_iron", "iron"));
    }

    @Test
    void buildsReadableDisplayNames() {
        assertEquals("Iron", DustMaterials.displayName("iron"));
        assertEquals("Tungsten Steel", DustMaterials.displayName("tungsten_steel"));
        assertEquals("", DustMaterials.displayName(""));
        assertEquals("Iron Dust", DustMaterials.dustDisplayName("iron"));
        assertEquals("Tungsten Steel Dust", DustMaterials.dustDisplayName("tungsten_steel"));
    }

    @Test
    void knownMaterialsUseStableTintsAndUnknownMaterialsAreDeterministic() {
        assertEquals(0xD8D8D8, DustMaterials.tintColor("iron"));
        assertEquals(0xE0794A, DustMaterials.tintColor("copper"));
        assertEquals(0xF7E15A, DustMaterials.tintColor("gold"));
        assertEquals(DustMaterials.tintColor("mythril"), DustMaterials.tintColor("mithril"));
        assertEquals(DustMaterials.tintColor("iron"), DustMaterials.tintColor("IRON"));

        int first = DustMaterials.tintColor("unobtainium");
        int second = DustMaterials.tintColor("unobtainium");
        assertEquals(first, second);
        assertNotEquals(0, first);
        assertEquals(first, first & 0xFFFFFF);
        assertNotEquals(DustMaterials.tintColor("unobtainium"), DustMaterials.tintColor("vibranium"));
        assertEquals(0xC8C8C8, DustMaterials.tintColor(null));
    }
}

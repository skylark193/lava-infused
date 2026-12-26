package com.skylark193.lavainfused.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaInfusedConfigTest {
    @Test
    void retroactiveGenerationRequiresBothMasterAndTypeToggle() {
        assertFalse(LavaInfusedConfig.isRetroactiveGenerationEnabled(false, false));
        assertFalse(LavaInfusedConfig.isRetroactiveGenerationEnabled(false, true));
        assertFalse(LavaInfusedConfig.isRetroactiveGenerationEnabled(true, false));
        assertTrue(LavaInfusedConfig.isRetroactiveGenerationEnabled(true, true));
    }
}

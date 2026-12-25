package com.skylark193.lavainfused;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void modIdFollowsNeoForgeConstraints() {
        assertTrue(LavaInfused.MODID.matches("[a-z][a-z0-9_]{1,63}"));
        assertEquals("lavainfused", LavaInfused.MODID);
    }
}

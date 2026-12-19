package com.skylark193.lavainfused.gametest;

import java.util.function.Consumer;

import com.skylark193.lavainfused.LavaInfused;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * GameTest function bodies for Lava Infused.
 *
 * <p>In Minecraft 26.1.2 GameTests are data-driven. Each test is described by a JSON file under
 * {@code data/lavainfused/test_instance/<id>.json} that references a function registered here in
 * the {@code test_function} registry (see {@code mod_loads.json}). Tests run headlessly with
 * {@code ./gradlew runGameTestServer}.</p>
 */
public final class ModGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, LavaInfused.MODID);

    /** Baseline smoke test: the mod loaded and the GameTest framework ran a function from it. */
    public static final DeferredHolder<Consumer<GameTestHelper>, Consumer<GameTestHelper>> MOD_LOADS =
            TEST_FUNCTIONS.register("mod_loads", () -> GameTestHelper::succeed);

    private ModGameTests() {}
}

package com.skylark193.lavainfused;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LavaInfused.MOD_ID)
public class LavaInfused {
    public static final String MOD_ID = "lavainfused";

    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAVA_INFUSED_TAB =
            CREATIVE_MODE_TABS.register("lava_infused_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lavainfused.lava_infused_tab"))
                    .icon(() -> Items.LAVA_BUCKET.getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // Add Lava Infused content here as it is implemented.
                    })
                    .build());

    public LavaInfused(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}

package com.skylark193.lavainfused;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(LavaInfused.MODID)
public class LavaInfused {
    public static final String MODID = "lavainfused";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAVA_INFUSED_TAB =
            CREATIVE_MODE_TABS.register("lava_infused_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.lavainfused.lava_infused"))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> Items.LAVA_BUCKET.getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        // Mod content will be added here as features are implemented.
                    })
                    .build());

    public LavaInfused(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}

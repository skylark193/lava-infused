package com.skylark193.lavainfused.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skylark193.lavainfused.LavaInfused;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LavaInfused.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RetroState>> RETRO_STATE = ATTACHMENT_TYPES.register(
            "retro_state",
            () -> AttachmentType.builder(() -> RetroState.NONE)
                    .serialize(RetroState.CODEC, RetroState::isAnyDone)
                    .build());

    private ModAttachments() {
    }

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public record RetroState(boolean stoneDone, boolean deepslateDone) {
        public static final RetroState NONE = new RetroState(false, false);
        public static final RetroState DONE = new RetroState(true, true);

        public static final MapCodec<RetroState> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("stone_done", false).forGetter(RetroState::stoneDone),
                Codec.BOOL.optionalFieldOf("deepslate_done", false).forGetter(RetroState::deepslateDone)
        ).apply(instance, RetroState::new));

        public boolean isAnyDone() {
            return stoneDone || deepslateDone;
        }
    }
}

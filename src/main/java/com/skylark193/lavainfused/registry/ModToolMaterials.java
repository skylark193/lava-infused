package com.skylark193.lavainfused.registry;

import net.minecraft.world.item.ToolMaterial;

/**
 * Tool materials for Lava-Infused tools. Each tier mirrors its vanilla counterpart's mining rules,
 * attack damage bonus and repair tag, but with 1.5x durability, 1.25x mining speed and gold-level
 * enchantability.
 */
public final class ModToolMaterials {
    private static final float DURABILITY_MULTIPLIER = 1.5F;
    private static final float SPEED_MULTIPLIER = 1.25F;
    private static final int ENCHANTMENT_VALUE = 22;

    public static final ToolMaterial STONE = derivedFrom(ToolMaterial.STONE);
    public static final ToolMaterial IRON = derivedFrom(ToolMaterial.IRON);
    public static final ToolMaterial GOLD = derivedFrom(ToolMaterial.GOLD);
    public static final ToolMaterial DIAMOND = derivedFrom(ToolMaterial.DIAMOND);

    private ModToolMaterials() {
    }

    private static ToolMaterial derivedFrom(ToolMaterial base) {
        return new ToolMaterial(
                base.incorrectBlocksForDrops(),
                Math.round(base.durability() * DURABILITY_MULTIPLIER),
                base.speed() * SPEED_MULTIPLIER,
                base.attackDamageBonus(),
                ENCHANTMENT_VALUE,
                base.repairItems());
    }
}

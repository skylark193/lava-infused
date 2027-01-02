package com.skylark193.lavainfused.dust;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Item automatically created at runtime for raw-ore materials that do not already have a dust item
 * from another mod. The display name is derived from the material name and cached once.
 */
public class AutoDustItem extends Item {
    private final String material;
    private final int tintColor;
    private final Component displayName;

    public AutoDustItem(String material, int tintColor, Item.Properties properties) {
        super(properties);
        this.material = material;
        this.tintColor = tintColor & 0xFFFFFF;
        this.displayName = Component.translatable("item.lavainfused.dust_format", prettifyMaterial(material));
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return this.displayName;
    }

    public String material() {
        return this.material;
    }

    /** RGB tint colour (0xRRGGBB) used by the generated client item definition. */
    public int tintColor() {
        return this.tintColor;
    }

    public static String prettifyMaterial(String material) {
        String[] parts = material.split("[_.\\-]+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.isEmpty() ? material : builder.toString();
    }
}

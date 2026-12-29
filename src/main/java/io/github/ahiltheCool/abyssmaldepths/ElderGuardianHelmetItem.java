
package io.github.ahiltheCool.abyssmaldepths;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ElderGuardianHelmetItem extends Item {

    public ElderGuardianHelmetItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(
            ItemStack stack,
            ServerLevel level,
            Entity entity,
            @Nullable EquipmentSlot slot) {

        super.inventoryTick(stack, level, entity, slot);

        if (entity instanceof Player player
                && slot == EquipmentSlot.HEAD
                && player.getItemBySlot(EquipmentSlot.HEAD) == stack) {

            player.setAirSupply(player.getMaxAirSupply());
        }
    }
}

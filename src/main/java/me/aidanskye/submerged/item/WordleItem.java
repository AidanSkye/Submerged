package me.aidanskye.submerged.item;

import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class WordleItem extends Item {
    public WordleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (world.isClient) return TypedActionResult.success(user.getStackInHand(hand));

        SubmergedPlayerWordleComponent.KEY.get(user).openScreen();

        return TypedActionResult.success(user.getStackInHand(hand));
    }
}

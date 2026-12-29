package com.electrifiedded.antlers.item;

import com.electrifiedded.antlers.AntlersMod;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** JerkeyItem: 7 food, 1.6 saturation, meat; "For Later". The original hands back a pufferfish after eating - kept. */
public class ItemJerky extends ItemFood {
    public ItemJerky() {
        super(7, 1.6f, true);
        setRegistryName(AntlersMod.MODID, "jerkey");
        setTranslationKey(AntlersMod.MODID + ".jerkey");
        setCreativeTab(CreativeTabs.FOOD);
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World w, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add("For Later");
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World w, EntityLivingBase e) {
        ItemStack ret = new ItemStack(Items.FISH, 1, 3);
        ItemStack left = super.onItemUseFinish(stack, w, e);
        if (left.isEmpty()) return ret;
        if (e instanceof EntityPlayer && !((EntityPlayer) e).capabilities.isCreativeMode && !((EntityPlayer) e).inventory.addItemStackToInventory(ret))
            ((EntityPlayer) e).dropItem(ret, false);
        return left;
    }
}

package com.electrifiedded.antlers.item;

import com.electrifiedded.antlers.AntlersMod;
import com.electrifiedded.antlers.entity.EntityTomahawk;
import com.google.common.collect.Multimap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.Collections;

/**
 * TomahawkitemItem: a throwing axe. Hold use and let go to throw one (any draw time); stacks of 16, mines at speed 3,
 * +2 attack damage / -2.4 speed in hand, 5 tick cooldown after a throw. Carrying one unlocks its recipe.
 */
public class ItemTomahawk extends Item {
    static final ResourceLocation RECIPE = new ResourceLocation(AntlersMod.MODID, "tomahawk_recipe");

    public ItemTomahawk() {
        setRegistryName(AntlersMod.MODID, "tomahawkitem");
        setTranslationKey(AntlersMod.MODID + ".tomahawkitem");
        setMaxStackSize(16);
        setCreativeTab(CreativeTabs.COMBAT);
        setFull3D();
    }

    @Override public EnumAction getItemUseAction(ItemStack s) { return EnumAction.BOW; }
    @Override public int getMaxItemUseDuration(ItemStack s) { return 72000; }
    @Override public float getDestroySpeed(ItemStack s, IBlockState b) { return 3f; }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        Multimap<String, AttributeModifier> m = super.getItemAttributeModifiers(slot);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Item modifier", 2.0, 0));
            m.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Item modifier", -2.4, 0));
        }
        return m;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand hand) {
        p.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(hand));
    }

    @Override
    public void onUpdate(ItemStack s, World w, Entity e, int slot, boolean selected) {
        if (!w.isRemote && e instanceof EntityPlayerMP && e.ticksExisted % 20 == 0) {
            EntityPlayerMP p = (EntityPlayerMP) e;
            IRecipe r = CraftingManager.getRecipe(RECIPE);
            if (r != null && !p.getRecipeBook().isUnlocked(r)) p.unlockRecipes(Collections.singletonList(r));
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World w, EntityLivingBase e, int timeLeft) {
        if (w.isRemote || !(e instanceof EntityPlayerMP)) return;
        EntityPlayerMP p = (EntityPlayerMP) e;
        boolean creative = p.capabilities.isCreativeMode;
        ItemStack ammo = stack.getItem() == this ? stack : ItemStack.EMPTY;
        if (ammo.isEmpty())
            for (ItemStack t : p.inventory.mainInventory) if (t.getItem() == this) { ammo = t; break; }
        if (!creative && ammo.isEmpty()) return;
        EntityTomahawk t = EntityTomahawk.throwFrom(w, p, 1.5f, 5.0, 0);
        if (creative) t.pickupStatus = EntityArrow.PickupStatus.CREATIVE_ONLY;
        else ammo.shrink(1);
        // TomahawkitemRangedItemUsedProcedure
        if (!creative && p.getHeldItemMainhand().getItem() == this) p.getCooldownTracker().setCooldown(this, 5);
    }
}

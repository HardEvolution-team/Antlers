package com.electrifiedded.antlers.entity;

import com.electrifiedded.antlers.AntlersContent;
import com.electrifiedded.archaiclib.modern.tags.ModernBlockTags;
import com.electrifiedded.archaiclib.modern.world.ModernWorld;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/**
 * TomahawkEntity: thrown axe (arrow physics, base damage 5, silent, never sticks: it is gone the tick it lands).
 * TomahawkProjectileHitsBlockProcedure: a log next to the hit block is chopped off (drops, strip sound);
 * otherwise the axe drops back as an item 80% of the time.
 */
public class EntityTomahawk extends EntityArrow {
    public EntityTomahawk(World w) { super(w); }

    public EntityTomahawk(World w, EntityLivingBase shooter) { super(w, shooter); }

    /** TomahawkEntity.shoot(world, entity, random, power, damage, knockback) */
    public static EntityTomahawk throwFrom(World w, EntityLivingBase e, float power, double damage, int knockback) {
        EntityTomahawk t = new EntityTomahawk(w, e);
        t.shoot(e, e.rotationPitch, e.rotationYaw, 0f, power * 2f, 0f);
        t.setSilent(true);
        t.setIsCritical(false);
        t.setDamage(damage);
        t.setKnockbackStrength(knockback);
        w.spawnEntity(t);
        ModernWorld.sound(w, e.posX, e.posY, e.posZ, "antlers:tomahawk_throw", SoundCategory.PLAYERS, 1f,
                1f / (w.rand.nextFloat() * 0.5f + 1f) + power / 2f);
        return t;
    }

    @Override
    protected ItemStack getArrowStack() { return new ItemStack(AntlersContent.TOMAHAWK); }

    @Override
    protected void arrowHit(EntityLivingBase living) {
        super.arrowHit(living);
        living.setArrowCountInEntity(Math.max(0, living.getArrowCountInEntity() - 1));
    }

    @Override
    protected void onHit(RayTraceResult hit) {
        super.onHit(hit);
        if (!world.isRemote && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.getBlockPos() != null) hitBlock(hit.getBlockPos());
    }

    private void hitBlock(BlockPos b) {
        int[][] around = {{b.getX(), b.getY(), MathHelper.floor(posZ + 1)}, {b.getX(), b.getY(), MathHelper.floor(posZ - 1)},
                {MathHelper.floor(posX + 1), b.getY(), b.getZ()}, {MathHelper.floor(posX - 1), b.getY(), b.getZ()},
                {b.getX(), MathHelper.floor(posY - 1), b.getZ()}, {b.getX(), MathHelper.floor(posY + 1), b.getZ()}};
        for (int[] a : around) {
            BlockPos p = new BlockPos(a[0], a[1], a[2]);
            if (ModernBlockTags.is(world.getBlockState(p), "minecraft:logs")) {
                world.getBlockState(p).getBlock().dropBlockAsItem(world, b, world.getBlockState(p), 0);
                world.destroyBlock(p, false);
                // item.axe.strip does not exist in 1.12
                ModernWorld.sound(world, b.getX(), b.getY(), b.getZ(), "minecraft:block.wood.break", SoundCategory.BLOCKS, 0.5f, 1f);
                return;
            }
        }
        if (rand.nextFloat() < 0.8f) {
            EntityItem it = new EntityItem(world, b.getX(), b.getY(), b.getZ(), new ItemStack(AntlersContent.TOMAHAWK));
            it.setPickupDelay(10);
            world.spawnEntity(it);
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (inGround) setDead();
    }
}

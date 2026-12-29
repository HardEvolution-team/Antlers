package com.electrifiedded.antlers.entity;

import com.electrifiedded.antlers.AntlersContent;
import com.electrifiedded.archaiclib.modern.entity.EntityGeoMob;
import com.electrifiedded.archaiclib.modern.entity.ModernMobs;
import com.electrifiedded.archaiclib.modern.util.ServerWork;
import com.electrifiedded.archaiclib.modern.world.ModernWorld;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Function;

/**
 * Shared part of WendigoEntity / WendigoFluteEntity / WendigomadEntity: stats, immunities, equipment, the kill
 * reaction (WendigoThisEntityKillsAnotherOneProcedure) and the day/night swaps between the variants.
 */
public abstract class EntityWendigoBase extends EntityGeoMob {
    public static final String ANIM = "animation.forest_whistler.";

    protected EntityWendigoBase(World w) {
        super(w);
        setSize(0.6f, 1.5f);
        experienceValue = 30;
        enablePersistence();
        setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.WOODEN_AXE));
        setItemStackToSlot(EntityEquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        immuneTo("fall", "cactus", "falling_anvil", "wither");
    }

    /** lib 2.17.64: climbing walls/ladders/vines, fast swimming, ledge mantle, unstuck (the old one walked into every tree) */
    protected final com.electrifiedded.archaiclib.modern.entity.HunterMobility hm = new com.electrifiedded.archaiclib.modern.entity.HunterMobility(this).swim(1.1);

    @Override
    protected net.minecraft.pathfinding.PathNavigate createNavigator(World w) { return new com.electrifiedded.archaiclib.modern.entity.HunterNavigate(this, w); }

    @Override
    public boolean isOnLadder() { return hm == null ? super.isOnLadder() : hm.onLadder(super.isOnLadder()); }

    @Override protected String defaultTexture() { return "defaultforestwhistler"; }

    protected double speed() { return 0.2; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(speed());
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(300);
        getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(0);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(10);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(60);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
    }

    /** MeleeAttackGoal(1.2, true) with getAttackReachSqr 9 */
    protected EntityAIAttackMelee melee() {
        return new EntityAIAttackMelee(this, 1.2, true) {
            @Override protected double getAttackReachSqr(EntityLivingBase t) { return 9.0; }
        };
    }

    public boolean isDay() { return ModernWorld.isDay(world); }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (src.getImmediateSource() instanceof EntityArrow || src.getImmediateSource() instanceof net.minecraft.entity.projectile.EntityWitherSkull) return false;
        return super.attackEntityFrom(src, amount);
    }

    @Override protected SoundEvent getHurtSound(DamageSource src) { return SoundEvents.ENTITY_GENERIC_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_GENERIC_DEATH; }
    @Override protected boolean canDespawn() { return false; }

    @Override
    public void onUpdate() {
        if (!world.isRemote && hm != null && !isPotionActive(MobEffects.SLOWNESS)) hm.tick();
        super.onUpdate();
        if (!world.isRemote && !isDead) serverTick();
    }

    protected abstract void serverTick();

    /** any player in MCreator's box of {@code size} around this mob */
    protected boolean playerNear(double size) { return ModernWorld.any(world, EntityPlayer.class, posX, posY, posZ, size); }

    protected EntityPlayer nearestPlayer(double size) { return ModernWorld.nearest(world, EntityPlayer.class, posX, posY, posZ, size); }

    /** setDead + spawn the other variant in place */
    protected void becomes(Function<World, ? extends EntityLiving> factory) { ModernMobs.replace(this, factory); }

    @Override
    public void onKillEntity(EntityLivingBase victim) {
        super.onKillEntity(victim);
        if (!world.isRemote) killed(victim);
    }

    /** WendigoThisEntityKillsAnotherOneProcedure */
    protected void killed(EntityLivingBase victim) {
        double x = posX, y = posY, z = posZ;
        if (this instanceof EntityWendigo || this instanceof EntityWendigoMad) {
            Block corpse = victim instanceof EntitySheep ? AntlersContent.SHEEP_CORPSE : victim instanceof EntityPig ? AntlersContent.BLOODY_PIG
                    : victim instanceof EntityCow ? AntlersContent.BLOODY_COW : null; // no foxes in 1.12
            if (corpse != null) {
                EnumFacing f = rand.nextDouble() < 0.2 ? EnumFacing.NORTH : rand.nextDouble() < 0.3 ? EnumFacing.SOUTH
                        : rand.nextDouble() < 0.4 ? EnumFacing.WEST : rand.nextDouble() < 0.5 ? EnumFacing.EAST : null;
                if (f != null) world.setBlockState(new BlockPos(victim), corpse.getDefaultState().withProperty(BlockHorizontal.FACING, f), 3);
            }
        }
        // freezes over the kill and screams
        addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 80, 100, false, false));
        double vx = victim.posX, vz = victim.posZ, vPitch = victim.rotationPitch;
        ServerWork.later(2, () -> {
            if (isDead) return;
            if (this instanceof EntityWendigo) playAnimation(ANIM + "scream");
            ModernWorld.sound(world, x, y, z, "antlers:wendigo_calls_out", SoundCategory.HOSTILE, 5f, 1f);
            // lookAt(EYES, (x, victim.xRot + 1, z)) - the original aims at the kill spot's column
            ModernMobs.lookAt(this, vx, vPitch + 1, vz);
            ServerWork.later(78, () -> {
                removePotionEffect(MobEffects.SLOWNESS);
                getEntityData().setBoolean("seeu", false);
            });
        });
    }

    /** helper for subclasses' NBT-less flags kept in persistent data like the original */
    protected boolean flag(String k) { return getEntityData().getBoolean(k); }

    protected void flag(String k, boolean v) { getEntityData().setBoolean(k, v); }

    static boolean isPlayer(Entity e) { return e instanceof EntityPlayer; }
}

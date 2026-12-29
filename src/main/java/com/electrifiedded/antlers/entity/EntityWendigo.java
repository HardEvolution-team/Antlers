package com.electrifiedded.antlers.entity;

import com.electrifiedded.archaiclib.modern.entity.ModernGoals;
import com.electrifiedded.archaiclib.modern.tags.ModernBlockTags;
import com.electrifiedded.archaiclib.modern.util.ServerWork;
import com.electrifiedded.archaiclib.modern.world.ModernWorld;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * WendigoEntity, the hostile night form. Hunts players at night (animals by day, but by day it turns into
 * {@link EntityWendigoMad} at once), sprints at far players with Speed III, howls across the forest, bangs on
 * wooden walls when a player hides behind planks, and may give up a hunt when nobody is around.
 * The first look at a player (AntlersEvents.setTarget) freezes it pointing at him with "I see you".
 */
public class EntityWendigo extends EntityWendigoBase {
    public EntityWendigo(World w) { super(w); }

    @Override
    protected void initEntityAI() {
        targetTasks.addTask(1, ModernGoals.when(new EntityAINearestAttackableTarget<>(this, EntityAnimal.class, false, false), this::isDay));
        tasks.addTask(2, new EntityAIRestrictSun(this));
        // the hunt outranks wandering (the original's wander at 3 kept interrupting melee at 8)
        tasks.addTask(3, ModernGoals.when(melee(), () -> !isDay()));
        tasks.addTask(7, new EntityAIWander(this, 1.0));
        tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 70f));
        tasks.addTask(6, ModernGoals.when(new EntityAIAvoidEntity<>(this, EntityPlayer.class, 10f, 2.5, 4.0), this::isDay));
        targetTasks.addTask(7, ModernGoals.when(new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, false, false), () -> !isDay()));
        targetTasks.addTask(9, new EntityAIHurtByTarget(this, true));
        tasks.addTask(10, new EntityAILookIdle(this));
    }

    @Override
    protected void serverTick() {
        boolean night = !isDay();
        // WendigoOnEntityTickUpdateProcedure
        if (night && rand.nextDouble() < 0.04 && playerNear(700)) {
            EntityPlayer p = nearestPlayer(600);
            if (p != null) setAttackTarget(p);
            setSprinting(true);
            if (playerNear(300)) addPotionEffect(new PotionEffect(MobEffects.SPEED, 60, 2, false, false));
        }
        // gives up the hunt: nobody within 30 blocks after it went for someone
        if (night && rand.nextDouble() < 0.7 * 0.7 * 0.2 * 0.2 * 0.2 && flag("attack") && playerNear(700) && !playerNear(60)) {
            setDead();
            return;
        }
        // the howl (playsound ... @p ~ ~ ~ 100)
        if (night && rand.nextDouble() < 0.2 * 0.2 * 0.2 * 0.2 * 0.7 * 0.7 && playerNear(710))
            ModernWorld.sound(world, posX, posY, posZ, "antlers:wendigo_calls_out", SoundCategory.HOSTILE, 100f, 1f);
        // bangs on wooden walls near it while hunting
        if (flag("attack") && rand.nextDouble() < 0.2 * 0.2 * 0.6 && planksAround()) {
            ModernWorld.sound(world, posX, posY, posZ, "minecraft:entity.zombie.attack_door_wood", SoundCategory.AMBIENT, 10f, 0.3f + rand.nextFloat() * 0.7f);
            double x = posX, y = posY, z = posZ;
            ServerWork.later(1, () -> {
                if (isDead) return;
                playAnimation(ANIM + "attack");
                if (rand.nextDouble() < 0.3)
                    ServerWork.later(12, () -> ModernWorld.sound(world, x, y, z, "antlers:wendigo_calls_out", SoundCategory.HOSTILE, 5f, 1f));
            });
        }
        if (isDay()) becomes(EntityWendigoMad::new);
    }

    /** planks in the 6x6x6 box from -3 to +2 around it */
    private boolean planksAround() {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -3; dx < 3; dx++) for (int dy = -3; dy < 3; dy++) for (int dz = -3; dz < 3; dz++) {
            p.setPos(posX + dx, posY + dy, posZ + dz);
            if (ModernBlockTags.is(world.getBlockState(p), "minecraft:planks")) return true;
        }
        return false;
    }
}

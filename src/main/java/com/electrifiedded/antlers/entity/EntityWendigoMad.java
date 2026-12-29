package com.electrifiedded.antlers.entity;

import com.electrifiedded.archaiclib.modern.entity.ModernGoals;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * WendigomadEntity, the day form: very fast, runs from players, kills animals. When night falls it vanishes
 * (70%) or turns back into the hunting {@link EntityWendigo}.
 */
public class EntityWendigoMad extends EntityWendigoBase {
    public EntityWendigoMad(World w) { super(w); }

    @Override protected double speed() { return 0.6; }

    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityAIRestrictSun(this));
        tasks.addTask(2, new EntityAIWatchClosest(this, EntityPlayer.class, 70f));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget<>(this, EntityAnimal.class, false, false));
        tasks.addTask(5, ModernGoals.when(new EntityAIAvoidEntity<>(this, EntityPlayer.class, 10f, 2.5, 4.0), this::isDay));
        tasks.addTask(6, melee());
        targetTasks.addTask(7, new EntityAIHurtByTarget(this, true));
        tasks.addTask(8, new EntityAILookIdle(this));
    }

    @Override
    protected void serverTick() {
        // WendigomadOnEntityTickUpdateProcedure
        if (isDay()) return;
        if (rand.nextDouble() < 0.7) setDead();
        else becomes(EntityWendigo::new);
    }
}

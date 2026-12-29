package com.electrifiedded.antlers.entity;

import com.electrifiedded.antlers.AntlersEvents;
import com.electrifiedded.archaiclib.modern.entity.ModernGoals;
import com.electrifiedded.archaiclib.modern.entity.ModernPlayers;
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
import net.minecraft.world.World;

/**
 * WendigoFluteEntity, the "forest whistler": at night it stands still and plays its flute when a player comes
 * within 25 blocks. Now and then, once the Wendigo is allowed (day 2, or gamerule wendigoSpawns), it drops the flute
 * and turns into the Wendigo; before that it simply disappears. The original never spawns it on its own (no egg,
 * no spawn rule) - here it can be summoned and has a spawn egg.
 */
public class EntityWendigoFlute extends EntityWendigoBase {
    public EntityWendigoFlute(World w) { super(w); }

    @Override protected String defaultTexture() { return "defaultforestwhistlerwithflute"; }

    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityAIRestrictSun(this));
        tasks.addTask(7, new EntityAIWander(this, 1.0));
        tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 70f));
        targetTasks.addTask(4, new EntityAINearestAttackableTarget<>(this, EntityAnimal.class, false, false));
        tasks.addTask(6, ModernGoals.when(new EntityAIAvoidEntity<>(this, EntityPlayer.class, 10f, 2.5, 4.0), this::isDay));
        tasks.addTask(2, ModernGoals.when(melee(), () -> !isDay()));
        targetTasks.addTask(8, new EntityAIHurtByTarget(this, true));
        tasks.addTask(9, new EntityAILookIdle(this));
    }

    @Override
    protected void serverTick() {
        // WendigoFluteOnEntityTickUpdateProcedure
        if (isDay()) return;
        if (playerNear(300)) {
            EntityPlayer p = nearestPlayer(290);
            if (p != null) setAttackTarget(p);
        }
        if (playerNear(50)) {
            addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 99999, 255, false, false));
            if (!flag("playingflute")) {
                ModernWorld.sound(world, posX, posY, posZ, "antlers:flute", SoundCategory.HOSTILE, 1f, 1f);
                flag("playingflute", true);
                playAnimation(ANIM + "flute");
                ServerWork.later(7000, () -> flag("playingflute", false));
            }
        }
        if (rand.nextDouble() < 0.2 * 0.2 * 0.2 * 0.2) {
            if (AntlersEvents.wendigoAllowed(world)) {
                if (rand.nextDouble() < 0.2 && playerNear(50)) {
                    for (EntityPlayer pl : world.playerEntities) ModernPlayers.stopSound(pl, null, "antlers:flute");
                    flag("playingflute", false);
                    becomes(EntityWendigoMad::new);
                }
            } else {
                setDead();
            }
        }
    }
}

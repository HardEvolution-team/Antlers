package com.electrifiedded.antlers;

import com.electrifiedded.antlers.entity.EntityWendigo;
import com.electrifiedded.antlers.entity.EntityWendigoBase;
import com.electrifiedded.antlers.entity.EntityWendigoMad;
import com.electrifiedded.archaiclib.modern.data.ModernVars;
import com.electrifiedded.archaiclib.modern.entity.ModernPlayers;
import com.electrifiedded.archaiclib.modern.tags.ModernBlockTags;
import com.electrifiedded.archaiclib.modern.util.ServerWork;
import com.electrifiedded.archaiclib.modern.world.ModernWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * The global procedures: DayCounter + Gamerule (map variables), Attacked (scarred), Setstarget ("I see you"),
 * Togetjerkey (advancement) and the Wendigo spawn rule.
 */
public class AntlersEvents {
    static final String VARS = "antlers_mapvars";
    static final ResourceLocation JERKY_ADV = new ResourceLocation(AntlersMod.MODID, "jerkeyadvance");

    /** MapVariables.wendigospawn: the flute Wendigo may turn hostile */
    public static boolean wendigoAllowed(World w) {
        return ModernVars.get(w, VARS).getBool("wendigospawn") || AntlersMod.WENDIGO_SPAWNS.get(w);
    }

    /**
     * DayCounterProcedure: counts ticks, a day every 24000. The flute Wendigo is let loose on day 2.
     * The original ran this in every dimension's tick (three times as fast with the Nether and End loaded); here the
     * overworld clock counts.
     */
    @SubscribeEvent
    public void worldTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote || e.world.provider.getDimension() != 0) return;
        ModernVars v = ModernVars.get(e.world, VARS);
        if (v.add("day_number", 1) >= 24000) {
            v.setDouble("day_number", 0);
            double days = v.add("days", 1);
            if (days >= 2 && !v.getBool("wendigospawn")) v.setBool("wendigospawn", true);
        }
        if (AntlersMod.WENDIGO_SPAWNS.get(e.world) && !v.getBool("wendigospawn")) v.setBool("wendigospawn", true);
    }

    @SubscribeEvent
    public void attacked(LivingAttackEvent e) {
        EntityLivingBase victim = e.getEntityLiving();
        if (victim.world.isRemote) return;
        Entity src = e.getSource().getTrueSource();
        // AttackedProcedure: the Wendigo's slashes scar (blood over the screen) for 3 s
        if (src instanceof EntityWendigo) {
            victim.addPotionEffect(new PotionEffect(AntlersContent.SCARRED, 60, 1, false, false));
            ModernWorld.sound(victim.world, victim.posX, victim.posY, victim.posZ, "antlers:slash_wendigo", SoundCategory.NEUTRAL, 1f, 1f);
        }
        // TogetjerkeyProcedure: hitting a zombie teaches you jerky
        if (victim instanceof EntityZombie && src instanceof EntityPlayerMP) ModernPlayers.grantAdvancement(src, JERKY_ADV);
    }

    /** SetstargetProcedure: the first time the Wendigo picks a player it freezes, points at him and says "I see you" */
    @SubscribeEvent
    public void setTarget(LivingSetAttackTargetEvent e) {
        if (!(e.getEntityLiving() instanceof EntityWendigo) || e.getEntityLiving().world.isRemote) return;
        EntityWendigo w = (EntityWendigo) e.getEntityLiving();
        EntityLivingBase t = e.getTarget();
        if (!(t instanceof EntityPlayer) || !ModernPlayers.isSurvivalLike(t) || w.getEntityData().getBoolean("seeu")) return;
        if (!ModernWorld.any(w.world, EntityPlayer.class, w.posX, w.posY, w.posZ, 25)) return;
        w.setSprinting(true);
        w.getEntityData().setBoolean("seeu", true);
        w.getEntityData().setBoolean("attack", true);
        w.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 250, 100, false, false));
        ModernWorld.sound(w.world, w.posX, w.posY, w.posZ, "antlers:i_see_you", SoundCategory.MASTER, 40f, 1f);
        ModernWorld.sound(w.world, w.posX, w.posY, w.posZ, "antlers:heartbeat", SoundCategory.PLAYERS, 3f, 1f);
        ServerWork.later(2, () -> { if (!w.isDead) w.playAnimation(EntityWendigoBase.ANIM + "point"); });
        if (!t.isEntityAlive()) w.getEntityData().setBoolean("seeu", false);
    }

}

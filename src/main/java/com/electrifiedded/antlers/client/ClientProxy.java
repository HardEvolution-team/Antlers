package com.electrifiedded.antlers.client;

import com.electrifiedded.antlers.AntlersContent;
import com.electrifiedded.antlers.AntlersMod;
import com.electrifiedded.antlers.CommonProxy;
import com.electrifiedded.antlers.entity.EntityTomahawk;
import com.electrifiedded.antlers.entity.EntityWendigo;
import com.electrifiedded.antlers.entity.EntityWendigoBase;
import com.electrifiedded.antlers.entity.EntityWendigoFlute;
import com.electrifiedded.antlers.entity.EntityWendigoMad;
import com.electrifiedded.archaiclib.modern.client.ModernOverlays;
import com.electrifiedded.archaiclib.modern.client.ModernParticles;
import com.electrifiedded.archaiclib.modern.geo.GeoAnimator;
import com.electrifiedded.archaiclib.modern.geo.GeoAnimator.Request;
import com.electrifiedded.archaiclib.modern.geo.client.RenderGeoEntity;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientProxy extends CommonProxy {
    static final String NS = AntlersMod.MODID;
    static final ResourceLocation GEO = new ResourceLocation(NS, "geo/forestwhistler.geo.json"),
            ANIM = new ResourceLocation(NS, "animations/forestwhistler.animation.json"),
            GEO_FLUTE = new ResourceLocation(NS, "geo/wendigo_flute.geo.json"),
            ANIM_FLUTE = new ResourceLocation(NS, "animations/wendigo_flute.animation.json"),
            GLOW = new ResourceLocation(NS, "textures/entities/textureglow.png");

    /** FliesParticle: quadSize 0.1*2.7, 14 ticks, frame age/4 %4 */
    public static final ModernParticles.Type FLIES = ModernParticles.type(NS, "flies", "flies_1", "flies_2", "flies_3", "flies_4")
            .size(0.27f).lifetime(14).frameTicks(4);

    static boolean moving(EntityLivingBase e) { return e.limbSwingAmount > 0.15f || e.limbSwingAmount < -0.15f; }

    static ResourceLocation texture(EntityWendigoBase e) {
        String t = e.getTexture();
        return new ResourceLocation(NS, "textures/entities/" + (t.isEmpty() ? "defaultforestwhistler" : t) + ".png");
    }

    /** "attacking" controller: the attack clip once per arm swing */
    static <T extends EntityWendigoBase> Request attack(T e, GeoAnimator.Controller c) {
        String a = EntityWendigoBase.ANIM + "attack";
        if (e.isSwingInProgress && (c.currentName() == null || c.finished())) { c.forceReset(); return Request.once(a); }
        return a.equals(c.currentName()) && !c.finished() ? Request.once(a) : null;
    }

    /** movement: rage = the flute/mad forms chasing; sprint, walk, idle */
    static <T extends EntityWendigoBase> GeoAnimator<T> animator(String chase) {
        String A = EntityWendigoBase.ANIM;
        return new GeoAnimator<T>()
                .controller("movement", 5, (e, c) -> {
                    if (e.isPlayingOneShot()) return null;
                    boolean mv = moving(e);
                    boolean aggressive = e.isAggressive();
                    if (mv && e.isSprinting()) return Request.loop(A + "sprint");
                    if (mv && chase != null && aggressive) return Request.loop(A + chase);
                    if (mv) return Request.loop(A + "walk");
                    return Request.loop(A + "idle");
                })
                .controller("attacking", 5, ClientProxy::attack)
                .controller("procedure", 5, (e, c) -> e.oneShot(c));
    }

    @Override
    public void preInit() {
        GeoAnimator<EntityWendigo> wendigo = animator(null);
        GeoAnimator<EntityWendigoMad> mad = animator("sprint");
        GeoAnimator<EntityWendigoFlute> flute = animator("rage");
        RenderingRegistry.registerEntityRenderingHandler(EntityWendigo.class, rm ->
                new RenderGeoEntity<>(rm, GEO, ANIM, wendigo, ClientProxy::texture, 0.5f).translucent().glow(GLOW));
        RenderingRegistry.registerEntityRenderingHandler(EntityWendigoMad.class, rm ->
                new RenderGeoEntity<>(rm, GEO, ANIM, mad, ClientProxy::texture, 0.5f).translucent().glow(GLOW));
        RenderingRegistry.registerEntityRenderingHandler(EntityWendigoFlute.class, rm ->
                new RenderGeoEntity<>(rm, GEO_FLUTE, ANIM_FLUTE, flute, ClientProxy::texture, 0.5f).translucent().glow(GLOW));
        RenderingRegistry.registerEntityRenderingHandler(EntityTomahawk.class, RenderTomahawk::new);
        // BloodySlashOverlay: blood over the screen while Scarred
        ModernOverlays.fullscreen(new ResourceLocation(NS, "textures/screens/blood.png"), p -> p.isPotionActive(AntlersContent.SCARRED));
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void models(ModelRegistryEvent e) {
        for (Block b : AntlersContent.blocks()) item(Item.getItemFromBlock(b));
        item(AntlersContent.JERKY);
        item(AntlersContent.TOMAHAWK);
    }

    private static void item(Item i) { ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory")); }
}

package com.electrifiedded.antlers.client;

import com.electrifiedded.antlers.entity.EntityTomahawk;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

/** TomahawkRenderer: yaw-90 around Y, 90+pitch around Z, model at 1/16. */
public class RenderTomahawk extends Render<EntityTomahawk> {
    static final ResourceLocation TEX = new ResourceLocation("antlers", "textures/entities/tomahawk.png");
    private final ModelTomahawk model = new ModelTomahawk();

    public RenderTomahawk(RenderManager rm) { super(rm); }

    @Override
    public void doRender(EntityTomahawk e, double x, double y, double z, float yaw, float pt) {
        bindEntityTexture(e);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(e.prevRotationYaw + (e.rotationYaw - e.prevRotationYaw) * pt - 90f, 0, 1, 0);
        GlStateManager.rotate(90f + e.prevRotationPitch + (e.rotationPitch - e.prevRotationPitch) * pt, 0, 0, 1);
        model.render(e, 0, 0, 0, 0, 0, 0.0625f);
        GlStateManager.popMatrix();
        super.doRender(e, x, y, z, yaw, pt);
    }

    @Override protected ResourceLocation getEntityTexture(EntityTomahawk e) { return TEX; }
}

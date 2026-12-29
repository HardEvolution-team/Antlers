package com.electrifiedded.antlers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Modeltomahawk (Blockbench, 32x32): one "full" part offset (0, 17.1316, 0.7368). */
public class ModelTomahawk extends ModelBase {
    private final ModelRenderer full;

    public ModelTomahawk() {
        textureWidth = 32; textureHeight = 32;
        full = new ModelRenderer(this);
        full.setRotationPoint(0f, 17.1316f, 0.7368f);
        float[][] b = {
                {12, 2, 4.8684f, -5.7368f, 2, 2}, {11, 9, 2.8684f, -3.7368f, 2, 2}, {16, 2, 3.8684f, -4.7368f, 1, 1},
                {16, 0, 4.8684f, -3.7368f, 1, 1}, {15, 9, 2.8684f, -1.7368f, 1, 1}, {14, 13, 1.8684f, -2.7368f, 1, 1},
                {6, 11, 0.8684f, -1.7368f, 2, 2}, {8, 0, -1.1316f, 0.2632f, 2, 2}, {12, 0, 0.8684f, 0.2632f, 1, 1},
                {0, 7, -0.1316f, -0.7368f, 1, 1}, {5, 4, -4.1316f, 2.2632f, 4, 3}, {0, 0, -5.1316f, -0.7368f, 4, 3},
                {0, 9, -7.1316f, 2.2632f, 3, 2}, {10, 13, -6.1316f, 0.2632f, 1, 2}, {5, 0, -7.1316f, 1.2632f, 1, 1},
                {15, 15, -4.1316f, -1.7368f, 2, 1}, {4, 15, -3.1316f, -2.7368f, 2, 1}, {0, 14, -2.1316f, 5.2632f, 3, 1},
                {13, 6, -0.1316f, 3.2632f, 1, 2}};
        for (float[] c : b) full.setTextureOffset((int) c[0], (int) c[1]).addBox(-0.5f, c[2], c[3], 1, (int) c[4], (int) c[5]);
    }

    @Override
    public void render(Entity e, float a, float b, float c, float d, float f, float scale) { full.render(scale); }
}

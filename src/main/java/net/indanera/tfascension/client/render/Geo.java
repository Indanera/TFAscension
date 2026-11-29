package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

record Geo(SubmitNodeCollector collector, RenderType type) {
    void submit(PoseStack pose, SubmitNodeCollector.CustomGeometryRenderer renderer) {
        collector.submitCustomGeometry(pose, type, renderer);
    }
}

package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

final class RecordedGeometry implements MultiBufferSource {
    private final Map<RenderType, Recorder> buffers = new LinkedHashMap<>();

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return buffers.computeIfAbsent(type, t -> new Recorder());
    }

    void submit(SubmitNodeCollector collector) {
        PoseStack identity = new PoseStack();
        buffers.forEach((type, recorder) -> {
            if (recorder.count > 0) {
                collector.submitCustomGeometry(identity, type, (pose, vc) -> recorder.replay(vc));
            }
        });
        buffers.clear();
    }

    private static final class Recorder implements VertexConsumer {
        private static final int STRIDE = 12;
        private float[] data = new float[STRIDE * 64];
        private int count;

        private int at(int field) {
            return (count - 1) * STRIDE + field;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if ((count + 1) * STRIDE > data.length) {
                data = java.util.Arrays.copyOf(data, data.length * 2);
            }
            count++;
            int base = (count - 1) * STRIDE;
            data[base] = x;
            data[base + 1] = y;
            data[base + 2] = z;
            data[base + 3] = Float.intBitsToFloat(0xFFFFFFFF);
            data[base + 4] = 0;
            data[base + 5] = 0;
            data[base + 6] = Float.intBitsToFloat(OverlayTexture.NO_OVERLAY);
            data[base + 7] = Float.intBitsToFloat(0xF000F0);
            data[base + 8] = 0;
            data[base + 9] = 1;
            data[base + 10] = 0;
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return setColor((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | (b & 255));
        }

        @Override
        public VertexConsumer setColor(int color) {
            data[at(3)] = Float.intBitsToFloat(color);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            data[at(4)] = u;
            data[at(5)] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            data[at(6)] = Float.intBitsToFloat(u & 0xFFFF | v << 16);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            data[at(7)] = Float.intBitsToFloat(u & 0xFFFF | v << 16);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            data[at(8)] = x;
            data[at(9)] = y;
            data[at(10)] = z;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }

        void replay(VertexConsumer out) {
            for (int i = 0; i < count; i++) {
                int b = i * STRIDE;
                int overlay = Float.floatToRawIntBits(data[b + 6]);
                int light = Float.floatToRawIntBits(data[b + 7]);
                out.addVertex(data[b], data[b + 1], data[b + 2])
                        .setColor(Float.floatToRawIntBits(data[b + 3]))
                        .setUv(data[b + 4], data[b + 5])
                        .setUv1(overlay & 0xFFFF, overlay >>> 16)
                        .setUv2(light & 0xFFFF, light >>> 16)
                        .setNormal(data[b + 8], data[b + 9], data[b + 10]);
            }
        }
    }
}

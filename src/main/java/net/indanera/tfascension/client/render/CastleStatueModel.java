package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.StatueRune;
import net.indanera.tfascension.block.StatueType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class CastleStatueModel implements BakedModel {
    private static final ResourceLocation PARTICLE = TFAscension.id("block/castle_statue_stone");
    private static final Vector3f LIGHT_0 = new Vector3f(0.2f, 1.0f, -0.7f).normalize();
    private static final Vector3f LIGHT_1 = new Vector3f(-0.2f, 1.0f, 0.7f).normalize();

    private final List<BakedQuad> quads;
    private final TextureAtlasSprite particle;

    private CastleStatueModel(List<BakedQuad> quads, TextureAtlasSprite particle) {
        this.quads = quads;
        this.particle = particle;
    }

    public static void register(ModelLoadingPlugin.Context plugin) {
        Map<ModelResourceLocation, BlockState> states = new HashMap<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof CastleStatueBlock) {
                for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                    states.put(BlockModelShaper.stateToModelLocation(state), state);
                }
            }
        }
        Map<StatueType, Map<Direction, BakedModel>> baked = new EnumMap<>(StatueType.class);
        plugin.modifyModelAfterBake().register((model, context) -> {
            BlockState state = context.topLevelId() == null ? null : states.get(context.topLevelId());
            if (state == null) {
                return model;
            }
            Function<ResourceLocation, TextureAtlasSprite> sprites =
                    id -> context.textureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS, id));
            StatueType type = ((CastleStatueBlock) state.getBlock()).statueType();
            return baked.computeIfAbsent(type, t -> new EnumMap<>(Direction.class))
                    .computeIfAbsent(state.getValue(CastleStatueBlock.FACING), facing -> bake(type, facing, sprites));
        });
    }

    private static CastleStatueModel bake(StatueType type, Direction facing, Function<ResourceLocation, TextureAtlasSprite> sprites) {
        Collector collector = new Collector(sprites);
        PoseStack pose = new PoseStack();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        CastleStatueRenderer.renderStatue(type, StatueRune.NONE, 0f, pose, collector, 0, OverlayTexture.NO_OVERLAY);
        collector.flush();
        return new CastleStatueModel(List.copyOf(collector.quads), sprites.apply(PARTICLE));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return side == null ? quads : List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particle;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    private static final class Collector implements MultiBufferSource, VertexConsumer {
        final List<BakedQuad> quads = new ArrayList<>();
        private final Function<ResourceLocation, TextureAtlasSprite> sprites;
        private final Map<ResourceLocation, TextureAtlasSprite> spriteCache = new HashMap<>();
        private final int[] vertices = new int[32];
        private int vertex;
        @Nullable private TextureAtlasSprite sprite;

        private final float[][] pos = new float[4][3];
        private final float[][] uv = new float[4][2];
        private int r, g, b;
        private final Vector3f normal = new Vector3f();
        private int count;

        Collector(Function<ResourceLocation, TextureAtlasSprite> sprites) {
            this.sprites = sprites;
        }

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            flush();
            ResourceLocation id = CastleStatueRenderer.atlasSprite(renderType);
            sprite = id == null ? null : spriteCache.computeIfAbsent(id, sprites);
            return this;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (count == 4) {
                flush();
            }
            pos[count][0] = x;
            pos[count][1] = y;
            pos[count][2] = z;
            count++;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            r = red;
            g = green;
            b = blue;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            uv[count - 1][0] = u;
            uv[count - 1][1] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            normal.set(x, y, z);
            return this;
        }

        void flush() {
            if (count == 4 && sprite != null) {
                emit();
            }
            count = 0;
        }

        private void emit() {
            if (normal.lengthSquared() < 1.0E-6f) {
                normal.set(0, 1, 0);
            }
            normal.normalize();
            float diffuse = Math.min(1f, (Math.max(0f, LIGHT_0.dot(normal)) + Math.max(0f, LIGHT_1.dot(normal))) * 0.6f + 0.4f);
            int cr = Mth.clamp(Math.round(r * diffuse), 0, 255);
            int cg = Mth.clamp(Math.round(g * diffuse), 0, 255);
            int cb = Mth.clamp(Math.round(b * diffuse), 0, 255);
            Direction direction = Direction.getNearest(normal.x, normal.y, normal.z);

            float u0 = uv[0][0], v0 = uv[0][1];
            float uSpan = uv[2][0] - u0, vSpan = uv[2][1] - v0;
            float[] uCuts = cuts(u0, uv[2][0]);
            float[] vCuts = cuts(v0, uv[2][1]);
            for (int i = 0; i + 1 < uCuts.length; i++) {
                float ua = uCuts[i], ub = uCuts[i + 1];
                float uBase = (float) Math.floor(Math.min(ua, ub) + 1.0E-4f);
                for (int j = 0; j + 1 < vCuts.length; j++) {
                    float va = vCuts[j], vb = vCuts[j + 1];
                    float vBase = (float) Math.floor(Math.min(va, vb) + 1.0E-4f);
                    float sa = fraction(ua, u0, uSpan), sb = fraction(ub, u0, uSpan);
                    float ta = fraction(va, v0, vSpan), tb = fraction(vb, v0, vSpan);
                    vertex = 0;
                    vertex(sa, ta, ua - uBase, va - vBase, cr, cg, cb);
                    vertex(sa, tb, ua - uBase, vb - vBase, cr, cg, cb);
                    vertex(sb, tb, ub - uBase, vb - vBase, cr, cg, cb);
                    vertex(sb, ta, ub - uBase, va - vBase, cr, cg, cb);
                    quads.add(new BakedQuad(vertices.clone(), -1, direction, sprite, false));
                }
            }
        }

        private void vertex(float s, float t, float u, float v, int cr, int cg, int cb) {
            float x = pos[0][0] + (pos[3][0] - pos[0][0]) * s + (pos[1][0] - pos[0][0]) * t;
            float y = pos[0][1] + (pos[3][1] - pos[0][1]) * s + (pos[1][1] - pos[0][1]) * t;
            float z = pos[0][2] + (pos[3][2] - pos[0][2]) * s + (pos[1][2] - pos[0][2]) * t;
            int i = vertex++ * 8;
            vertices[i] = Float.floatToRawIntBits(x);
            vertices[i + 1] = Float.floatToRawIntBits(y);
            vertices[i + 2] = Float.floatToRawIntBits(z);
            vertices[i + 3] = 0xFF000000 | cb << 16 | cg << 8 | cr;
            vertices[i + 4] = Float.floatToRawIntBits(sprite.getU(Mth.clamp(u, 0f, 1f)));
            vertices[i + 5] = Float.floatToRawIntBits(sprite.getV(Mth.clamp(v, 0f, 1f)));
            vertices[i + 6] = 0;
            vertices[i + 7] = packNormal(normal.x) | packNormal(normal.y) << 8 | packNormal(normal.z) << 16;
        }

        private static int packNormal(float value) {
            return (int) (Mth.clamp(value, -1f, 1f) * 127f) & 0xFF;
        }

        private static float fraction(float value, float start, float span) {
            return Math.abs(span) < 1.0E-6f ? 0f : (value - start) / span;
        }

        private static float[] cuts(float from, float to) {
            float lo = Math.min(from, to), hi = Math.max(from, to);
            List<Float> list = new ArrayList<>();
            list.add(from);
            int first = (int) Math.floor(lo) + 1;
            int last = (int) Math.ceil(hi) - 1;
            if (from <= to) {
                for (int k = first; k <= last; k++) {
                    if (k - lo > 1.0E-4f && hi - k > 1.0E-4f) list.add((float) k);
                }
            } else {
                for (int k = last; k >= first; k--) {
                    if (k - lo > 1.0E-4f && hi - k > 1.0E-4f) list.add((float) k);
                }
            }
            list.add(to);
            float[] out = new float[list.size()];
            for (int i = 0; i < out.length; i++) {
                out[i] = list.get(i);
            }
            return out;
        }
    }
}

package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.EnumSet;
import net.indanera.tfascension.entity.SporebackHedgehog;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public final class SporebackHedgehogModel extends EntityModel<SporebackHedgehog> {
    private final ModelPart root, body, head, snout, earL, earR, tail;
    private final ModelPart quillCoat, quillBrow, quillCrest1, quillCrest2, quillRear, quillFlankL, quillFlankR;
    private final ModelPart morels, morelCenter, morelLeft, morelRight;
    private final ModelPart legFL, legFR, legBL, legBR;

    public SporebackHedgehogModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        snout = head.getChild("Snout");
        earL = head.getChild("EarL");
        earR = head.getChild("EarR");
        tail = body.getChild("Tail");
        quillCoat = body.getChild("QuillCoat");
        quillBrow = quillCoat.getChild("QuillBrow");
        quillCrest1 = quillCoat.getChild("QuillCrest1");
        quillCrest2 = quillCoat.getChild("QuillCrest2");
        quillRear = quillCoat.getChild("QuillRear");
        quillFlankL = quillCoat.getChild("QuillFlankL");
        quillFlankR = quillCoat.getChild("QuillFlankR");
        morels = quillCoat.getChild("Morels");
        morelCenter = morels.getChild("MorelCenter");
        morelLeft = morels.getChild("MorelLeft");
        morelRight = morels.getChild("MorelRight");
        legFL = body.getChild("LegFL");
        legFR = body.getChild("LegFR");
        legBL = body.getChild("LegBL");
        legBR = body.getChild("LegBR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var body = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5f, -3.5f, -4.0f, 7, 5, 8),
                PartPose.offset(0.0f, 21.0f, 0.5f));

        var head = body.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-2.5f, -2.2f, -3.2f, 5, 4, 4),
                PartPose.offset(0.0f, -0.7f, -3.6f));

        head.addOrReplaceChild("Snout", CubeListBuilder.create()
                .texOffs(50, 0).addBox(-1.5f, -1.0f, -2.2f, 3, 2, 3, new CubeDeformation(-0.06f))
                .texOffs(50, 6).addBox(-0.5f, -0.7f, -2.85f, 1, 1, 1, new CubeDeformation(0.05f)),
                PartPose.offset(0.0f, 0.55f, -2.8f));

        head.addOrReplaceChild("EarL", CubeListBuilder.create()
                .texOffs(56, 6).addBox(0.0f, -1.0f, -0.5f, 2, 2, 1, new CubeDeformation(-0.05f)),
                PartPose.offsetAndRotation(2.1f, -1.8f, -0.9f, 0.12f, -0.22f, 0.24f));
        head.addOrReplaceChild("EarR", CubeListBuilder.create()
                .texOffs(56, 6).mirror().addBox(-2.0f, -1.0f, -0.5f, 2, 2, 1, new CubeDeformation(-0.05f)),
                PartPose.offsetAndRotation(-2.1f, -1.8f, -0.9f, 0.12f, 0.22f, -0.24f));

        body.addOrReplaceChild("Tail", CubeListBuilder.create()
                .texOffs(32, 9).addBox(-1.0f, -0.5f, 0.0f, 2, 2, 2, new CubeDeformation(-0.08f)),
                PartPose.offsetAndRotation(0.0f, 0.1f, 3.8f, -0.25f, 0.0f, 0.0f));

        var quillCoat = body.addOrReplaceChild("QuillCoat", CubeListBuilder.create()
                .texOffs(0, 14).addBox(-4.5f, -3.0f, -4.0f, 9, 6, 9)
                .texOffs(36, 14).addBox(-3.5f, -4.2f, -3.0f, 7, 2, 7, new CubeDeformation(0.06f)),
                PartPose.offset(0.0f, -2.0f, 0.4f));

        var singleQuad = EnumSet.of(Direction.NORTH);
        quillCoat.addOrReplaceChild("QuillBrow", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4.0f, -2.6f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(0.0f, -2.9f, -3.7f, -0.58f, 0.0f, 0.0f));
        quillCoat.addOrReplaceChild("QuillCrest1", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-4.0f, -2.6f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(0.0f, -3.9f, -1.5f, -0.68f, 0.0f, 0.0f));
        quillCoat.addOrReplaceChild("QuillCrest2", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-4.0f, -2.6f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(0.0f, -4.0f, 1.4f, -0.78f, 0.0f, 0.0f));
        quillCoat.addOrReplaceChild("QuillRear", CubeListBuilder.create()
                .texOffs(18, 30).addBox(-4.0f, -2.6f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(0.0f, -2.3f, 4.7f, -1.10f, 0.0f, 0.0f));
        quillCoat.addOrReplaceChild("QuillFlankL", CubeListBuilder.create()
                .texOffs(18, 34).addBox(-4.0f, -2.5f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(4.35f, -1.6f, 0.5f, -0.58f, Mth.HALF_PI, 0.0f));
        quillCoat.addOrReplaceChild("QuillFlankR", CubeListBuilder.create()
                .texOffs(18, 34).mirror().addBox(-4.0f, -2.5f, 0.0f, 8, 3, 0, singleQuad),
                PartPose.offsetAndRotation(-4.35f, -1.6f, 0.5f, -0.58f, -Mth.HALF_PI, 0.0f));

        var morels = quillCoat.addOrReplaceChild("Morels", CubeListBuilder.create(), PartPose.ZERO);
        morels.addOrReplaceChild("MorelCenter", CubeListBuilder.create()
                .texOffs(46, 26).addBox(-0.5f, -1.6f, -0.5f, 1, 2, 1)
                .texOffs(42, 30).addBox(-1.5f, -3.7f, -1.5f, 3, 3, 3, new CubeDeformation(-0.18f))
                .texOffs(54, 30).addBox(-1.0f, -4.8f, -1.0f, 2, 2, 2, new CubeDeformation(-0.20f)),
                PartPose.offsetAndRotation(-0.3f, -3.85f, 0.3f, -0.06f, 0.0f, -0.08f));
        morels.addOrReplaceChild("MorelLeft", CubeListBuilder.create()
                .texOffs(46, 26).addBox(-0.5f, -1.4f, -0.5f, 1, 2, 1)
                .texOffs(42, 37).addBox(-1.0f, -2.9f, -1.0f, 2, 2, 2, new CubeDeformation(-0.10f)),
                PartPose.offsetAndRotation(2.0f, -3.3f, -0.8f, 0.14f, 0.0f, 0.34f));
        morels.addOrReplaceChild("MorelRight", CubeListBuilder.create()
                .texOffs(46, 26).addBox(-0.5f, -1.3f, -0.5f, 1, 2, 1)
                .texOffs(42, 37).addBox(-1.0f, -2.7f, -1.0f, 2, 2, 2, new CubeDeformation(-0.14f)),
                PartPose.offsetAndRotation(-1.9f, -3.2f, 1.8f, -0.20f, 0.0f, -0.32f));

        body.addOrReplaceChild("LegFL", CubeListBuilder.create()
                .texOffs(42, 9).addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2),
                PartPose.offset(-2.35f, 1.0f, -2.5f));
        body.addOrReplaceChild("LegFR", CubeListBuilder.create()
                .texOffs(42, 9).mirror().addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2),
                PartPose.offset(2.35f, 1.0f, -2.5f));
        body.addOrReplaceChild("LegBL", CubeListBuilder.create()
                .texOffs(42, 9).addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2),
                PartPose.offset(-2.35f, 1.0f, 2.1f));
        body.addOrReplaceChild("LegBR", CubeListBuilder.create()
                .texOffs(42, 9).mirror().addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2),
                PartPose.offset(2.35f, 1.0f, 2.1f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SporebackHedgehog e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float curl = e.curlProgress(partial);
        float open = 1.0f - curl;
        float sniff = e.sniffProgress(partial) * open;
        float idSeed = e.getId() * 1.61f;

        float gait = Mth.cos(swing * 1.45f) * 0.95f * amount * open;
        float scuttleBob = Math.abs(Mth.sin(swing * 1.45f)) * 0.42f * amount * open;
        float waddle = Mth.sin(swing * 1.45f) * 0.08f * amount * open;
        float breath = Mth.sin(age * 0.13f + idSeed) * 0.08f * open;

        body.y = Mth.lerp(curl, 21.0f + breath - scuttleBob, 22.0f);
        body.xRot = Mth.lerp(curl, sniff * 0.16f, 0.08f);
        body.zRot = waddle;

        head.z = Mth.lerp(curl, -3.6f - sniff * 0.25f, -0.3f);
        head.y = Mth.lerp(curl, -0.7f + sniff * 0.75f, 0.35f);
        head.xRot = Mth.lerp(curl, pitch * Mth.DEG_TO_RAD * 0.65f + sniff * 0.34f, 0.85f);
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.8f * open + Mth.sin(age * 0.75f + idSeed) * 0.10f * sniff;
        float headScale = Mth.lerp(curl, 1.0f, 0.62f);
        head.xScale = head.yScale = head.zScale = headScale;

        float noseTwitch = (Mth.sin(age * 0.85f + idSeed) * 0.16f * sniff)
                + (Math.max(0f, Mth.sin(age * 0.18f + idSeed) - 0.88f) * 0.9f * Mth.sin(age * 1.4f) * open);
        snout.xRot = noseTwitch;
        snout.yRot = Mth.sin(age * 1.15f + idSeed) * 0.10f * sniff;

        float earTwitch = Mth.sin(age * 0.22f + idSeed * 2.0f) * 0.06f * open + sniff * 0.16f;
        earL.zRot = 0.24f + earTwitch;
        earR.zRot = -0.24f - earTwitch;
        earL.xRot = 0.12f + sniff * 0.20f;
        earR.xRot = 0.12f + sniff * 0.20f;

        tail.xRot = Mth.lerp(curl, -0.25f + Mth.sin(swing * 2.9f) * 0.18f * amount, -1.25f);
        tail.yRot = Mth.sin(age * 0.18f + idSeed) * 0.12f * open;
        tail.z = Mth.lerp(curl, 3.8f, 2.0f);

        quillCoat.y = Mth.lerp(curl, -2.0f, -1.45f);
        quillCoat.z = Mth.lerp(curl, 0.4f, -0.25f);
        quillCoat.xScale = Mth.lerp(curl, 1.0f, 1.08f);
        quillCoat.yScale = Mth.lerp(curl, 1.0f, 1.14f);
        quillCoat.zScale = Mth.lerp(curl, 1.0f, 1.02f);

        float bristle = curl * Mth.sin(age * 1.25f + idSeed) * 0.035f;
        quillBrow.xRot = Mth.lerp(curl, -0.58f, 0.55f) + bristle;
        quillBrow.z = Mth.lerp(curl, -3.7f, -4.05f);
        quillCrest1.xRot = Mth.lerp(curl, -0.68f, 0.12f) - bristle;
        quillCrest2.xRot = Mth.lerp(curl, -0.78f, -0.30f) + bristle;
        quillRear.xRot = Mth.lerp(curl, -1.10f, -1.35f) - bristle;
        quillFlankL.xRot = Mth.lerp(curl, -0.58f, -0.92f) + bristle;
        quillFlankR.xRot = Mth.lerp(curl, -0.58f, -0.92f) - bristle;

        morels.visible = e.hasMorels() && !e.isBaby();
        if (morels.visible) {
            morels.y = Mth.lerp(curl, 0.0f, 0.65f);
            float mScale = Mth.lerp(curl, 1.0f, 0.86f);
            morels.xScale = morels.yScale = morels.zScale = mScale;
            float sway = Mth.sin(age * 0.11f + idSeed) * 0.05f + Mth.sin(swing * 1.45f) * 0.08f * amount * open;
            morelCenter.zRot = -0.08f + sway;
            morelLeft.zRot = 0.34f + sway * 1.2f;
            morelRight.zRot = -0.32f - sway * 1.1f;
        }

        float legScale = Mth.lerp(curl, 1.0f, 0.40f);
        float legY = Mth.lerp(curl, 1.0f, -0.25f);
        for (ModelPart leg : new ModelPart[]{legFL, legFR, legBL, legBR}) {
            leg.y = legY;
            leg.xScale = leg.yScale = leg.zScale = legScale;
        }
        legFL.xRot = Mth.lerp(curl, gait, 0.9f);
        legBR.xRot = Mth.lerp(curl, gait, -0.9f);
        legFR.xRot = Mth.lerp(curl, -gait, 0.9f);
        legBL.xRot = Mth.lerp(curl, -gait, -0.9f);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        if (this.young) {
            pose.pushPose();
            pose.scale(0.55f, 0.55f, 0.55f);
            pose.translate(0.0, 1.23, 0.0);
            root.render(pose, buffer, light, overlay, color);
            pose.popPose();
        } else {
            root.render(pose, buffer, light, overlay, color);
        }
    }
}

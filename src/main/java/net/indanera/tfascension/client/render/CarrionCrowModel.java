package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.CarrionCrow;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;

public final class CarrionCrowModel extends EntityModel<CarrionCrow> {
    private final ModelPart root, body, head, jaw, trinket;
    private final ModelPart wingL, wingTipL, wingR, wingTipR;
    private final ModelPart tail, tailL, tailR, legL, legR;

    public CarrionCrowModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        head = body.getChild("Head");
        jaw = head.getChild("Jaw");
        trinket = head.getChild("Trinket");
        wingL = body.getChild("WingL");
        wingTipL = wingL.getChild("WingTipL");
        wingR = body.getChild("WingR");
        wingTipR = wingR.getChild("WingTipR");
        tail = body.getChild("Tail");
        tailL = tail.getChild("TailL");
        tailR = tail.getChild("TailR");
        legL = body.getChild("LegL");
        legR = body.getChild("LegR");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var body = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5f, -3.5f, -3.5f, 5, 4, 7)
                .texOffs(24, 0).addBox(-2.0f, -2.65f, -4.4f, 4, 3, 2, new CubeDeformation(-0.05f))
                .texOffs(36, 0).addBox(-2.0f, -3.0f, 3.0f, 4, 3, 2)
                .texOffs(24, 6).addBox(-3.0f, -4.0f, -3.5f, 6, 2, 3, new CubeDeformation(0.1f)),
                PartPose.offset(0, 19.5f, 0));

        var head = body.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 12).addBox(-2.0f, -3.5f, -2.5f, 4, 4, 4)
                .texOffs(16, 12).addBox(-1.5f, -4.3f, -1.65f, 3, 1, 3)
                .texOffs(28, 12).addBox(-1.0f, -2.2f, -4.5f, 2, 1, 2)
                .texOffs(36, 12).addBox(-0.5f, -1.9f, -6.0f, 1, 2, 2),
                PartPose.offset(0, -3.2f, -3.2f));

        head.addOrReplaceChild("Jaw", CubeListBuilder.create()
                .texOffs(42, 12).addBox(-0.5f, 0.0f, -2.0f, 1, 1, 2, new CubeDeformation(-0.04f)),
                PartPose.offset(0, -1.2f, -2.3f));

        head.addOrReplaceChild("Trinket", CubeListBuilder.create()
                .texOffs(48, 12).addBox(-1.0f, 0.0f, -0.5f, 2, 2, 1),
                PartPose.offset(0, -1.0f, -5.0f));

        var wingL = body.addOrReplaceChild("WingL", CubeListBuilder.create()
                .texOffs(0, 22).addBox(0.0f, 0.0f, -1.0f, 1, 4, 6)
                .texOffs(14, 22).addBox(0.15f, 2.2f, -0.15f, 1, 2, 5),
                PartPose.offset(2.4f, -3.4f, -2.2f));
        wingL.addOrReplaceChild("WingTipL", CubeListBuilder.create()
                .texOffs(26, 22).addBox(0.0f, 0.0f, 0.0f, 1, 3, 4, new CubeDeformation(-0.04f))
                .texOffs(38, 22).addBox(0.0f, 0.5f, 3.2f, 1, 2, 2, new CubeDeformation(-0.08f)),
                PartPose.offset(0.0f, 0.3f, 4.2f));

        var wingR = body.addOrReplaceChild("WingR", CubeListBuilder.create()
                .texOffs(0, 22).mirror().addBox(-1.0f, 0.0f, -1.0f, 1, 4, 6)
                .texOffs(14, 22).mirror().addBox(-1.15f, 2.2f, -0.15f, 1, 2, 5),
                PartPose.offset(-2.4f, -3.4f, -2.2f));
        wingR.addOrReplaceChild("WingTipR", CubeListBuilder.create()
                .texOffs(26, 22).mirror().addBox(-1.0f, 0.0f, 0.0f, 1, 3, 4, new CubeDeformation(-0.04f))
                .texOffs(38, 22).mirror().addBox(-1.0f, 0.5f, 3.2f, 1, 2, 2, new CubeDeformation(-0.08f)),
                PartPose.offset(0.0f, 0.3f, 4.2f));

        var tail = body.addOrReplaceChild("Tail", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-1.5f, 0.0f, 0.0f, 3, 1, 6),
                PartPose.offsetAndRotation(0, -2.6f, 4.2f, -0.32f, 0, 0));
        tail.addOrReplaceChild("TailL", CubeListBuilder.create()
                .texOffs(18, 34).addBox(-0.5f, 0.15f, 0.2f, 2, 1, 5),
                PartPose.offsetAndRotation(0.8f, 0.0f, 0.2f, 0.0f, 0.20f, 0.0f));
        tail.addOrReplaceChild("TailR", CubeListBuilder.create()
                .texOffs(18, 34).mirror().addBox(-1.5f, 0.15f, 0.2f, 2, 1, 5),
                PartPose.offsetAndRotation(-0.8f, 0.0f, 0.2f, 0.0f, -0.20f, 0.0f));

        body.addOrReplaceChild("LegL", CubeListBuilder.create()
                .texOffs(0, 44).addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2)
                .texOffs(8, 44).addBox(-0.5f, 1.35f, -0.5f, 1, 3, 1)
                .texOffs(12, 44).addBox(-1.0f, 3.5f, -2.0f, 2, 1, 3),
                PartPose.offset(1.2f, 0.0f, 0.4f));
        body.addOrReplaceChild("LegR", CubeListBuilder.create()
                .texOffs(0, 44).mirror().addBox(-1.0f, 0.0f, -1.0f, 2, 2, 2)
                .texOffs(8, 44).mirror().addBox(-0.5f, 1.35f, -0.5f, 1, 3, 1)
                .texOffs(12, 44).mirror().addBox(-1.0f, 3.5f, -2.0f, 2, 1, 3),
                PartPose.offset(-1.2f, 0.0f, 0.4f));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CarrionCrow e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float fly = e.wingSpread(partial);
        float ground = 1.0f - fly;
        float glide = e.glideFactor(partial);
        float flapPhase = e.flapPhase(partial);
        float caw = e.cawProgress(partial);
        float idSeed = e.getId() * 1.73f;

        float flapAmp = fly * (1.0f - glide * 0.85f);
        float beatWave = Mth.sin(flapPhase) + 0.24f * Mth.sin(2.0f * flapPhase);
        float flap = beatWave * 0.66f * flapAmp;
        float tipFlex = Mth.sin(flapPhase - 0.85f) * 0.52f * flapAmp;

        float strideSin = Mth.sin(swing * 1.55f);
        float hopLift = Math.abs(strideSin) * 1.15f * amount * ground;
        float walkBob = Mth.cos(swing * 3.1f) * 0.14f * amount * ground;
        float walkWaddle = strideSin * 0.12f * amount * ground;
        float breath = Mth.sin(age * 0.15f + idSeed) * 0.08f * ground;

        float peckGate = Math.max(0f, Mth.sin(age * 0.075f + idSeed * 2.1f) - 0.82f) / 0.18f;
        float peck = peckGate * Math.abs(Mth.sin(age * 0.75f + idSeed)) * ground * (1.0f - Mth.clamp(amount * 2.5f, 0f, 1f));

        float ruffleGate = Math.max(0f, Mth.sin(age * 0.06f + idSeed * 3.7f) - 0.89f) / 0.11f;
        float ruffle = ruffleGate * Mth.sin(age * 0.95f) * ground;

        float flightLift = Mth.sin(flapPhase - 1.15f) * 0.85f * flapAmp + Mth.sin(age * 0.18f + idSeed) * 0.35f * fly * glide;

        body.y = 19.5f - fly * 1.6f + breath - hopLift + flightLift;
        body.xRot = Mth.lerp(fly, -0.22f + peck * 0.56f + walkBob - caw * 0.14f,
                0.18f + e.flightPitch(partial) + Mth.sin(flapPhase) * 0.08f * flapAmp);
        body.zRot = Mth.lerp(fly, walkWaddle, e.flightRoll(partial));

        float rawTilt = Mth.sin(age * 0.09f + idSeed * 2.9f) + 0.45f * Mth.sin(age * 0.21f + idSeed);
        float snappyTilt = Mth.clamp(rawTilt * 1.65f, -1.0f, 1.0f) * 0.26f * ground;
        float headStrutBob = Mth.sin(swing * 3.1f - 0.6f) * 0.22f * amount * ground;

        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD * 0.72f - body.xRot * 0.68f
                + peck * 0.52f + headStrutBob - caw * 0.34f;
        head.zRot = Mth.lerp(fly, snappyTilt, -e.flightRoll(partial) * 0.45f + Mth.sin(flapPhase) * 0.04f * flapAmp);

        float idleChatter = Math.max(0f, Mth.sin(age * 0.19f + idSeed) - 0.93f) * 2.4f * ground;
        jaw.xRot = Mth.clamp(caw * 0.58f + peck * 0.22f + idleChatter + 0.07f * fly, 0f, 0.65f);

        trinket.visible = e.hasTrinket() && !e.isBaby();
        if (trinket.visible) {
            trinket.xRot = -(body.xRot + head.xRot) * 0.55f + 0.14f + Mth.sin(age * 0.22f + idSeed) * 0.12f;
            trinket.zRot = -(body.zRot + head.zRot) * 0.65f + Mth.sin(age * 0.16f) * 0.09f;
        }

        float groundBalance = (Math.abs(strideSin) * 0.16f * amount + Math.abs(ruffle) * 0.22f) * ground;
        float glideDihedral = 0.16f * glide * fly;

        wingL.xRot = Mth.lerp(fly, -0.06f + peck * 0.12f, 1.46f);
        wingR.xRot = Mth.lerp(fly, -0.06f + peck * 0.12f, 1.46f);
        wingL.yRot = Mth.lerp(fly, -0.05f + ruffle * 0.12f, -0.18f - glide * 0.08f);
        wingR.yRot = Mth.lerp(fly, 0.05f - ruffle * 0.12f, 0.18f + glide * 0.08f);
        wingL.zRot = Mth.lerp(fly, -0.04f - groundBalance, 1.52f - glideDihedral) + flap;
        wingR.zRot = Mth.lerp(fly, 0.04f + groundBalance, -1.52f + glideDihedral) - flap;

        wingTipL.xRot = Mth.lerp(fly, -0.06f, 0.0f);
        wingTipR.xRot = Mth.lerp(fly, -0.06f, 0.0f);
        wingTipL.zRot = Mth.lerp(fly, 0.05f, 0.0f);
        wingTipR.zRot = Mth.lerp(fly, -0.05f, 0.0f);
        wingTipL.yRot = Mth.lerp(fly, -0.18f, -0.08f) - tipFlex;
        wingTipR.yRot = Mth.lerp(fly, 0.18f, 0.08f) + tipFlex;

        tail.xRot = Mth.lerp(fly, -0.30f + peck * 0.36f - caw * 0.28f - walkBob * 0.6f,
                -0.06f - e.flightPitch(partial) * 0.4f + Mth.sin(flapPhase - 0.5f) * 0.09f * flapAmp);
        tail.zRot = -e.flightRoll(partial) * 0.35f * fly;
        float fan = Mth.lerp(fly, 0.14f + caw * 0.12f, 0.36f + glide * 0.10f);
        tailL.yRot = fan;
        tailR.yRot = -fan;

        float stride = Mth.cos(swing * 1.55f) * 0.92f * amount * ground;
        legL.xRot = Mth.lerp(fly, stride - body.xRot, 1.38f + Mth.sin(flapPhase) * 0.06f * flapAmp);
        legR.xRot = Mth.lerp(fly, -stride - body.xRot, 1.38f + Mth.sin(flapPhase) * 0.06f * flapAmp);
        legL.zRot = legR.zRot = -walkWaddle;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        if (young) {
            pose.pushPose();
            pose.scale(0.62f, 0.62f, 0.62f);
            pose.translate(0, 0.92, 0);
            root.render(pose, buffer, light, overlay, color);
            pose.popPose();
        } else {
            root.render(pose, buffer, light, overlay, color);
        }
    }
}

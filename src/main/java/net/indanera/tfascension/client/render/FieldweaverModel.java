package net.indanera.tfascension.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.indanera.tfascension.entity.Fieldweaver;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public final class FieldweaverModel extends EntityModel<Fieldweaver> {
    private final ModelPart root, body, stole, backDrape, skirt1, skirt2, skirt3;
    private final ModelPart pauldronR, pauldronL, head, armR, forearmR, staff, armL, forearmL, focusOrb;
    private final ModelPart spindleR, spindleL, halo, shieldBarrier;

    public FieldweaverModel() {
        root = createLayer().bakeRoot();
        body = root.getChild("Body");
        stole = body.getChild("Stole");
        backDrape = body.getChild("BackDrape");
        skirt1 = body.getChild("Skirt1");
        skirt2 = skirt1.getChild("Skirt2");
        skirt3 = skirt2.getChild("Skirt3");
        pauldronR = body.getChild("PauldronR");
        pauldronL = body.getChild("PauldronL");
        head = body.getChild("Head");
        armR = body.getChild("ArmR");
        forearmR = armR.getChild("ForearmR");
        staff = forearmR.getChild("Staff");
        armL = body.getChild("ArmL");
        forearmL = armL.getChild("ForearmL");
        focusOrb = forearmL.getChild("FocusOrb");
        spindleR = body.getChild("SpindleR");
        spindleL = body.getChild("SpindleL");
        halo = body.getChild("Halo");
        shieldBarrier = root.getChild("ShieldBarrier");
    }

    private static LayerDefinition createLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();

        var bodyDef = root.addOrReplaceChild("Body", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-4f, -10f, -2.5f, 8, 10, 5),
                PartPose.offsetAndRotation(0f, 8f, 0f, 0.05f, 0f, 0f));

        bodyDef.addOrReplaceChild("Stole", CubeListBuilder.create()
                .texOffs(26, 16).addBox(-2f, 0f, -0.5f, 4, 10, 1, new CubeDeformation(0.06f)),
                PartPose.offset(0f, -9.5f, -2.6f));

        bodyDef.addOrReplaceChild("Mantle", CubeListBuilder.create()
                .texOffs(72, 7).addBox(-5f, -1.5f, -3.5f, 10, 3, 7)
                .texOffs(30, 44).addBox(-4.6f, -5.2f, 2.2f, 2, 4, 1)
                .texOffs(30, 44).addBox(-1f, -6.0f, 2.5f, 2, 4, 1)
                .texOffs(30, 44).addBox(2.6f, -5.2f, 2.2f, 2, 4, 1),
                PartPose.offset(0f, -9.8f, 0f));

        bodyDef.addOrReplaceChild("PauldronR", CubeListBuilder.create()
                .texOffs(106, 7).addBox(-4f, -2f, -3f, 4, 4, 6),
                PartPose.offsetAndRotation(-4.5f, -9.5f, 0f, 0f, 0f, 0.22f));
        bodyDef.addOrReplaceChild("PauldronL", CubeListBuilder.create()
                .texOffs(106, 7).mirror().addBox(0f, -2f, -3f, 4, 4, 6),
                PartPose.offsetAndRotation(4.5f, -9.5f, 0f, 0f, 0f, -0.22f));

        var skirt1Def = bodyDef.addOrReplaceChild("Skirt1", CubeListBuilder.create()
                .texOffs(0, 31).addBox(-4.5f, 0f, -3f, 9, 6, 6), PartPose.offset(0f, 0f, 0f));
        var skirt2Def = skirt1Def.addOrReplaceChild("Skirt2", CubeListBuilder.create()
                .texOffs(30, 31).addBox(-5f, 0f, -3.5f, 10, 5, 7), PartPose.offset(0f, 6f, 0f));
        skirt2Def.addOrReplaceChild("Skirt3", CubeListBuilder.create()
                .texOffs(64, 31).addBox(-5.5f, 0f, -4f, 11, 4, 8), PartPose.offset(0f, 5f, 0f));
        bodyDef.addOrReplaceChild("BackDrape", CubeListBuilder.create()
                .texOffs(102, 31).addBox(-4f, 0f, 0f, 8, 12, 1, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(0f, -9f, 3.0f, 0.16f, 0f, 0f));

        var headDef = bodyDef.addOrReplaceChild("Head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4f, -8f, -4f, 8, 8, 8, new CubeDeformation(-0.05f)),
                PartPose.offset(0f, -10.5f, -0.4f));
        headDef.addOrReplaceChild("Hood", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-5f, -9f, -4.5f, 10, 9, 10, new CubeDeformation(0.1f))
                .texOffs(72, 0).addBox(-4.8f, -13.2f, -3.2f, 2, 5, 2)
                .texOffs(72, 0).mirror().addBox(2.8f, -13.2f, -3.2f, 2, 5, 2)
                .texOffs(80, 0).addBox(-1f, -11.5f, -4.8f, 2, 3, 1),
                PartPose.ZERO);

        bodyDef.addOrReplaceChild("SpindleR", spindle(), PartPose.offsetAndRotation(-7.8f, -11.5f, 4.5f, 0.35f, 0f, -0.35f));
        bodyDef.addOrReplaceChild("SpindleL", spindle(), PartPose.offsetAndRotation(7.8f, -11.5f, 4.5f, 0.35f, 0f, 0.35f));

        var armRDef = bodyDef.addOrReplaceChild("ArmR", CubeListBuilder.create()
                .texOffs(36, 19).addBox(-3f, 0f, -2f, 4, 6, 4),
                PartPose.offsetAndRotation(-5f, -9f, 0f, -0.25f, 0f, 0.1f));
        var forearmRDef = armRDef.addOrReplaceChild("ForearmR", CubeListBuilder.create()
                .texOffs(52, 19).addBox(-1.5f, 0f, -1.5f, 3, 6, 3)
                .texOffs(64, 19).addBox(-2f, 4.2f, -2f, 4, 2, 4, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(-1f, 5.5f, 0f, -0.6f, 0f, 0f));
        forearmRDef.addOrReplaceChild("Staff", staff(), PartPose.offsetAndRotation(0f, 5.2f, -1.2f, 1.05f, 0f, 0f));

        var armLDef = bodyDef.addOrReplaceChild("ArmL", CubeListBuilder.create()
                .texOffs(36, 19).mirror().addBox(-1f, 0f, -2f, 4, 6, 4),
                PartPose.offsetAndRotation(5f, -9f, 0f, -0.15f, 0f, -0.1f));
        var forearmLDef = armLDef.addOrReplaceChild("ForearmL", CubeListBuilder.create()
                .texOffs(52, 19).mirror().addBox(-1.5f, 0f, -1.5f, 3, 6, 3)
                .texOffs(64, 19).mirror().addBox(-2f, 4.2f, -2f, 4, 2, 4, new CubeDeformation(0.05f)),
                PartPose.offsetAndRotation(1f, 5.5f, 0f, -0.55f, 0f, 0f));
        forearmLDef.addOrReplaceChild("FocusOrb", CubeListBuilder.create()
                .texOffs(20, 44).addBox(-1f, -1f, -1f, 2, 2, 2),
                PartPose.offset(0f, 7.6f, -1.5f));

        bodyDef.addOrReplaceChild("Halo", backHalo(), PartPose.offset(0f, -12.5f, 5.2f));

        var shieldDef = root.addOrReplaceChild("ShieldBarrier", shieldCorners(), PartPose.offset(0f, 5.5f, 0f));
        addShieldPlates(shieldDef);

        return LayerDefinition.create(mesh, 128, 64);
    }

    private static void addShieldPlates(PartDefinition shieldDef) {
        float r = 9.8f;
        CubeListBuilder plate = CubeListBuilder.create().texOffs(0, 44).addBox(-2.5f, -4.5f, -0.5f, 5, 9, 1);
        shieldDef.addOrReplaceChild("PlateN", plate, PartPose.offset(0f, 0f, -r));
        shieldDef.addOrReplaceChild("PlateS", plate, PartPose.offsetAndRotation(0f, 0f, r, 0f, Mth.PI, 0f));
        shieldDef.addOrReplaceChild("PlateW", plate, PartPose.offsetAndRotation(-r, 0f, 0f, 0f, Mth.HALF_PI, 0f));
        shieldDef.addOrReplaceChild("PlateE", plate, PartPose.offsetAndRotation(r, 0f, 0f, 0f, -Mth.HALF_PI, 0f));
    }

    private static CubeListBuilder shieldCorners() {
        CubeListBuilder b = CubeListBuilder.create();
        float d = 7.0f;
        b.texOffs(14, 44).addBox(d, -1.5f, d, 1, 3, 1);
        b.texOffs(14, 44).addBox(-d - 1f, -1.5f, d, 1, 3, 1);
        b.texOffs(14, 44).addBox(d, -1.5f, -d - 1f, 1, 3, 1);
        b.texOffs(14, 44).addBox(-d - 1f, -1.5f, -d - 1f, 1, 3, 1);
        return b;
    }

    private static CubeListBuilder spindle() {
        return CubeListBuilder.create()
                .texOffs(104, 19).addBox(-0.5f, -3.5f, -0.5f, 1, 7, 1)
                .texOffs(108, 19).addBox(-1f, -2.8f, -1f, 2, 1, 2)
                .texOffs(108, 19).addBox(-1f, 1.8f, -1f, 2, 1, 2)
                .texOffs(116, 19).addBox(-1f, -1.5f, -1f, 2, 3, 2, new CubeDeformation(0.15f));
    }

    private static CubeListBuilder staff() {
        return CubeListBuilder.create()
                .texOffs(120, 31).addBox(-0.5f, -16f, -0.5f, 1, 26, 1)
                .texOffs(80, 19).addBox(-2.5f, -16.5f, -0.5f, 5, 1, 1, new CubeDeformation(0.05f))
                .texOffs(80, 19).addBox(-2.5f, -21.5f, -0.5f, 5, 1, 1, new CubeDeformation(0.05f))
                .texOffs(92, 19).addBox(-3f, -21f, -0.5f, 1, 5, 1)
                .texOffs(92, 19).addBox(2f, -21f, -0.5f, 1, 5, 1)
                .texOffs(96, 19).addBox(-1f, -20f, -1f, 2, 3, 2);
    }

    private static CubeListBuilder backHalo() {
        CubeListBuilder ring = CubeListBuilder.create();
        int count = 6;
        float r = 7.4f;
        for (int i = 0; i < count; i++) {
            float a = i * Mth.TWO_PI / count;
            float x = Mth.cos(a) * r;
            float y = Mth.sin(a) * r;
            ring.texOffs(14, 44).addBox(x - 0.5f, y - 1.5f, -0.5f, 1, 3, 1);
        }
        return ring;
    }

    @Override
    public void setupAnim(Fieldweaver e, float swing, float amount, float age, float yaw, float pitch) {
        float partial = age - e.tickCount;
        float cast = AnimUtil.castCurve(e.castProgress(partial));
        float reweave = e.reweaveProgress(partial);
        float barrage = e.barrageProgress(partial);
        float pulse = e.pulseProgress(partial);
        boolean shielded = e.hasRunicWard();
        float bob = Mth.sin(age * 0.11f) * 1.35f;
        float weave = Mth.sin(age * 0.35f);

        body.y = 7.8f + bob - cast * 1.2f - reweave * 1.8f;
        body.xRot = 0.05f + 0.14f * amount - 0.1f * cast - 0.14f * reweave;
        body.yRot = 0f;
        body.zRot = Mth.sin(age * 0.06f) * 0.04f;

        head.yRot = Mth.clamp(yaw, -50f, 50f) * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD - 0.12f * cast - 0.24f * reweave;

        shieldBarrier.visible = shielded || reweave > 0f || pulse > 0f;
        float shieldScale = 1.0f;
        float shieldY = 5.5f + bob * 0.65f;
        if (reweave > 0f) {
            float prog = 1f - reweave;
            shieldScale = Mth.lerp(prog, 1.7f, 1.0f);
            shieldY = Mth.lerp(prog, 13.0f, 5.5f);
        } else if (pulse > 0f) {
            shieldScale = 1.0f + pulse * 1.15f;
        } else if (cast > 0f) {
            shieldScale = 1.0f + cast * 0.14f;
        }
        shieldBarrier.y = shieldY;
        shieldBarrier.yRot = age * (reweave > 0f ? 0.35f : 0.12f) + cast * 1.4f;
        shieldBarrier.xRot = Mth.sin(age * 0.08f) * 0.10f + pulse * 0.25f;
        shieldBarrier.zRot = Mth.cos(age * 0.07f) * 0.08f;
        shieldBarrier.xScale = shieldBarrier.yScale = shieldBarrier.zScale = shieldScale;

        halo.visible = true;
        halo.zRot = -age * (shielded ? 0.14f : 0.07f) - cast * 2.0f - barrage * 2.8f;
        float haloScale = (shielded ? 1.12f : 0.88f) + cast * 0.22f + barrage * 0.25f;
        halo.xScale = halo.yScale = halo.zScale = haloScale;

        float spinSpeed = 0.16f + cast * 0.45f + barrage * 0.55f + reweave * 0.65f;
        spindleR.y = -11.5f + Mth.sin(age * 0.18f) * 1.1f - cast * 1.8f;
        spindleL.y = -11.5f + Mth.cos(age * 0.18f) * 1.1f - cast * 1.8f;
        spindleR.yRot = age * spinSpeed;
        spindleL.yRot = -age * spinSpeed;
        spindleR.zRot = -0.35f - cast * 0.35f;
        spindleL.zRot = 0.35f + cast * 0.35f;

        float stride = Mth.cos(swing * 0.6662f) * amount;
        armR.xRot = -0.25f - 1.35f * cast - stride * 0.22f;
        armR.yRot = -0.15f * cast;
        armR.zRot = 0.12f + 0.22f * cast;
        forearmR.xRot = -0.58f - 0.35f * cast;
        staff.xRot = Mth.lerp(cast, 1.05f, 1.48f);

        armL.xRot = Mth.lerp(cast, -0.18f + weave * 0.12f, -1.15f) + stride * 0.22f;
        armL.yRot = Mth.lerp(cast, 0.25f, 0.18f * Mth.cos(age * 0.35f));
        armL.zRot = Mth.lerp(cast, -0.12f, -0.38f);
        forearmL.xRot = Mth.lerp(cast, -0.55f, -0.82f);

        focusOrb.visible = cast > 0.05f || barrage > 0f || reweave > 0f || shielded;
        focusOrb.yRot = age * 0.35f;
        focusOrb.xRot = age * 0.25f;
        float orbScale = (cast > 0.05f || barrage > 0f) ? 1.35f : 0.78f;
        focusOrb.xScale = focusOrb.yScale = focusOrb.zScale = orbScale;

        if (barrage > 0f) {
            float alt = Mth.sin(age * 0.95f);
            body.yRot = alt * 0.18f;
            armR.xRot = -1.25f - alt * 0.42f;
            armR.zRot = 0.28f;
            forearmR.xRot = -0.45f + alt * 0.25f;
            staff.xRot = 1.45f;
            armL.xRot = -1.25f + alt * 0.42f;
            armL.zRot = -0.28f;
            forearmL.xRot = -0.45f - alt * 0.25f;
        }

        if (reweave > 0f) {
            armR.xRot = -2.15f + Mth.sin(age * 0.45f) * 0.12f;
            armR.zRot = 0.48f;
            forearmR.xRot = -0.35f;
            armL.xRot = -2.15f - Mth.sin(age * 0.45f) * 0.12f;
            armL.zRot = -0.48f;
            forearmL.xRot = -0.35f;
            staff.xRot = 0.55f;
        }

        if (pulse > 0f) {
            body.xRot = 0.20f * pulse;
            armR.xRot = -0.95f;
            armR.yRot = -0.38f * pulse;
            armR.zRot = 0.78f + 0.45f * pulse;
            forearmR.xRot = -0.25f;
            armL.xRot = -0.95f;
            armL.yRot = 0.38f * pulse;
            armL.zRot = -0.78f - 0.45f * pulse;
            forearmL.xRot = -0.25f;
            staff.xRot = 0.45f;
        }

        float flare = cast * 0.18f + barrage * 0.22f + reweave * 0.25f + pulse * 0.3f;
        pauldronR.zRot = 0.22f + flare;
        pauldronL.zRot = -0.22f - flare;

        stole.xRot = -0.06f + Mth.sin(age * 0.12f) * 0.04f - cast * 0.08f;
        backDrape.xRot = 0.16f + amount * 0.38f + flare * 0.4f + Mth.sin(age * 0.14f) * 0.07f;
        skirt1.xRot = 0.14f * amount + 0.12f * cast + Mth.sin(age * 0.11f) * 0.035f;
        skirt2.xRot = 0.10f * amount + Mth.sin((age - 4.5f) * 0.11f) * 0.055f;
        skirt3.xRot = 0.14f * amount + Mth.sin((age - 9f) * 0.11f) * 0.075f;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        root.render(pose, buffer, light, overlay, color);
    }
}

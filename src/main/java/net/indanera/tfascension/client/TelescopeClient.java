package net.indanera.tfascension.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import javax.annotation.Nullable;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Vector3f;

@EventBusSubscriber(modid = TFAscension.MOD_ID, value = Dist.CLIENT)
public final class TelescopeClient {
    public static final ResourceLocation SCOPE_OVERLAY =
            TFAscension.id("textures/misc/brass_telescope_scope.png");
    public static final ResourceLocation HUD_LAYER_ID =
            TFAscension.id("brass_telescope_overlay");

    private static final float[] MOUNTED_ZOOMS = {4f, 8f, 12f, 18f, 25f};
    private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    private static int mountedZoomIdx = 2;

    @Nullable
    private static BlockPos mountedPos;
    @Nullable
    private static CameraType savedCameraType;
    private static int mountedGraceTicks;

    private static float zoomFactor = 1.0f;
    private static float prevZoomFactor = 1.0f;
    private static float fogClear = 0.0f;
    private static float prevFogClear = 0.0f;
    private static float mountedScopeScale = 0.5f;

    @Nullable
    private static Component sightedLabel;
    private static int sightedDistance = -1;
    private static boolean sightedIsEntity;

    private TelescopeClient() {}

    public static boolean isMounted() {
        return mountedPos != null;
    }

    public static float currentMagnification() {
        return MOUNTED_ZOOMS[Mth.clamp(mountedZoomIdx, 0, MOUNTED_ZOOMS.length - 1)];
    }

    public static double turnSensitivityScale() {
        if (!isMounted()) {
            return 1.0;
        }
        return Mth.clamp(zoomFactor, 0.035, 0.35);
    }

    public static void toggleMounted(BlockPos pos, Direction facing) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (mountedPos != null && mountedPos.equals(pos)) {
            exitMounted(true);
            return;
        }
        if (mountedPos != null) {
            exitMounted(false);
        }
        mountedPos = pos.immutable();
        savedCameraType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mountedGraceTicks = 6;
        mountedScopeScale = 0.5f;

        float targetYaw = facing.toYRot();
        float targetPitch = -14.0f;
        mc.player.setYRot(targetYaw);
        mc.player.yRotO = targetYaw;
        mc.player.setXRot(targetPitch);
        mc.player.xRotO = targetPitch;

        mc.player.playSound(SoundEvents.SPYGLASS_USE, 1.0f, 0.88f);
    }

    public static void exitMounted(boolean playSound) {
        if (mountedPos == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        mountedPos = null;
        mountedScopeScale = 0.5f;
        if (savedCameraType != null) {
            mc.options.setCameraType(savedCameraType);
            savedCameraType = null;
        }
        if (playSound && mc.player != null) {
            mc.player.playSound(SoundEvents.SPYGLASS_STOP_USING, 1.0f, 0.88f);
        }
    }

    @Nullable
    public static Vec3 mountedCameraPosition(Vector3f lookVec) {
        Minecraft mc = Minecraft.getInstance();
        if (mountedPos == null || mc.level == null || mc.player == null) {
            return null;
        }
        Vec3 hub = new Vec3(mountedPos.getX() + 0.5, mountedPos.getY() + 0.86, mountedPos.getZ() + 0.5);
        Vec3 dir = new Vec3(lookVec.x(), lookVec.y(), lookVec.z());
        Vec3 desired = hub.add(dir.scale(0.36));
        BlockHitResult clip = mc.level.clip(new ClipContext(
                hub, desired, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (clip.getType() == HitResult.Type.BLOCK && !clip.getBlockPos().equals(mountedPos)) {
            return clip.getLocation().subtract(dir.scale(0.08));
        }
        return desired;
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        prevZoomFactor = zoomFactor;
        prevFogClear = fogClear;

        if (mountedPos != null) {
            if (mountedGraceTicks > 0) {
                mountedGraceTicks--;
            }
            if (shouldExitMounted(mc)) {
                exitMounted(mc.player != null && mc.level != null);
            }
        }

        boolean viewing = isMounted();
        float targetZoom = viewing ? (1.0f / currentMagnification()) : 1.0f;
        zoomFactor += (targetZoom - zoomFactor) * 0.42f;
        if (!viewing && Math.abs(1.0f - zoomFactor) < 0.002f) {
            zoomFactor = 1.0f;
        }

        float targetFog = viewing ? 1.0f : 0.0f;
        fogClear += (targetFog - fogClear) * 0.18f;
        if (!viewing && fogClear < 0.002f) {
            fogClear = 0.0f;
        }

        if (viewing && mc.level != null && mc.player != null && !mc.isPaused()) {
            updateRangefinder(mc);
        } else {
            sightedLabel = null;
            sightedDistance = -1;
            sightedIsEntity = false;
        }
    }

    private static boolean shouldExitMounted(Minecraft mc) {
        if (mc.level == null || mc.player == null || !mc.player.isAlive()) {
            return true;
        }
        if (mc.screen != null) {
            return true;
        }
        if (!mc.options.getCameraType().isFirstPerson()) {
            return true;
        }
        if (!mc.level.getBlockState(mountedPos).is(ModBlocks.TELESCOPE.get())) {
            return true;
        }
        if (mc.player.hurtTime > 0) {
            return true;
        }
        if (mc.player.distanceToSqr(Vec3.atCenterOf(mountedPos)) > 3.6 * 3.6) {
            return true;
        }
        if (mountedGraceTicks <= 0) {
            if (mc.options.keyShift.isDown()
                    || mc.options.keyUp.isDown()
                    || mc.options.keyDown.isDown()
                    || mc.options.keyLeft.isDown()
                    || mc.options.keyRight.isDown()
                    || mc.options.keyJump.isDown()) {
                return true;
            }
        }
        return false;
    }

    private static void updateRangefinder(Minecraft mc) {
        var camera = mc.gameRenderer.getMainCamera();
        Vec3 origin = camera.getPosition();
        Vector3f lv = camera.getLookVector();
        Vec3 dir = new Vec3(lv.x(), lv.y(), lv.z()).normalize();
        double maxBlockRange = 192.0;
        double maxEntityRange = 140.0;

        Vec3 blockEnd = origin.add(dir.scale(maxBlockRange));
        BlockHitResult blockHit = mc.level.clip(new ClipContext(
                origin, blockEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
        double terrainDist = blockHit.getType() == HitResult.Type.BLOCK
                ? origin.distanceTo(blockHit.getLocation())
                : maxBlockRange;

        double entityLimit = Math.min(maxEntityRange, terrainDist + 1.5);
        Vec3 entityEnd = origin.add(dir.scale(entityLimit));
        AABB searchBox = new AABB(origin, entityEnd).inflate(2.0);
        List<Entity> candidates = mc.level.getEntities(mc.player, searchBox,
                e -> e instanceof LivingEntity le && le.isAlive() && !le.isInvisibleTo(mc.player));

        LivingEntity bestEntity = null;
        double bestDist = entityLimit;
        for (Entity e : candidates) {
            double dist = origin.distanceTo(e.getBoundingBox().getCenter());
            if (dist >= bestDist || dist < 1.5) {
                continue;
            }
            double pad = Mth.clamp(dist * 0.012, 0.2, 1.15);
            AABB bb = e.getBoundingBox().inflate(pad);
            var hit = bb.clip(origin, entityEnd);
            if (hit.isPresent()) {
                double hitDist = origin.distanceTo(hit.get());
                if (hitDist < bestDist) {
                    bestDist = hitDist;
                    bestEntity = (LivingEntity) e;
                }
            }
        }

        if (bestEntity != null) {
            sightedLabel = bestEntity.getDisplayName();
            sightedDistance = Mth.floor(bestDist + 0.5);
            sightedIsEntity = true;
        } else if (blockHit.getType() == HitResult.Type.BLOCK) {
            sightedLabel = null;
            sightedDistance = Mth.floor(terrainDist + 0.5);
            sightedIsEntity = false;
        } else {
            sightedLabel = null;
            sightedDistance = -1;
            sightedIsEntity = false;
        }
    }

    @SubscribeEvent
    static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!isMounted() || mc.screen != null) {
            return;
        }
        double delta = event.getScrollDeltaY();
        if (delta == 0) {
            return;
        }
        int step = delta > 0 ? 1 : -1;
        int next = Mth.clamp(mountedZoomIdx + step, 0, MOUNTED_ZOOMS.length - 1);
        if (next != mountedZoomIdx) {
            mountedZoomIdx = next;
            float pitch = 0.85f + 0.11f * mountedZoomIdx;
            if (mc.player != null) {
                mc.player.playSound(SoundEvents.SPYGLASS_USE, 0.55f, pitch);
            }
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (!isMounted()) {
            return;
        }
        if (event.isUseItem() && mountedGraceTicks <= 0) {
            exitMounted(true);
        }
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onFovModifier(ComputeFovModifierEvent event) {
        if (isMounted() || zoomFactor < 0.995f) {
            event.setNewFovModifier(1.0f);
        }
    }

    @SubscribeEvent
    static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) {
            return;
        }
        float z = Mth.lerp((float) event.getPartialTick(), prevZoomFactor, zoomFactor);
        if (z < 0.999f) {
            event.setFOV(Math.max(1.8, event.getFOV() * z));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        float k = Mth.lerp((float) event.getPartialTick(), prevFogClear, fogClear);
        if (k <= 0.001f) {
            return;
        }
        float smooth = k * k * (3.0f - 2.0f * k);
        event.setFarPlaneDistance(event.getFarPlaneDistance() * Mth.lerp(smooth, 1.0f, 2.0f));
        event.setNearPlaneDistance(event.getNearPlaneDistance() * Mth.lerp(smooth, 1.0f, 1.35f));
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void onRenderHand(RenderHandEvent event) {
        if (isMounted()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
        if (isMounted() && event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            event.setCanceled(true);
        }
    }

    public static void renderHudLayer(GuiGraphics gui, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson() || !isMounted()) {
            mountedScopeScale = 0.5f;
            return;
        }

        int w = gui.guiWidth();
        int h = gui.guiHeight();
        mountedScopeScale = Mth.lerp(0.5f * deltaTracker.getRealtimeDeltaTicks(), mountedScopeScale, 1.125f);
        renderMountedScopeOverlay(gui, w, h, mountedScopeScale);

        float minDim = Math.min(w, h);
        int size = Mth.floor(minDim * mountedScopeScale);
        int centerX = w / 2;
        int centerY = h / 2;
        int bezelRadius = Mth.floor(size * (100.0f / 256.0f));
        Font font = mc.font;

        float yaw = Mth.wrapDegrees(mc.player.getYRot());
        int deg = (Math.round(yaw) % 360 + 360) % 360;
        String cardinal = CARDINALS[((int) Math.floor((deg + 22.5) / 45.0)) & 7];
        int pitchDeg = -Math.round(mc.player.getXRot());
        String pitchSign = pitchDeg > 0 ? "+" : "";
        String headingText = cardinal + "  " + deg + "\u00B0  \u2022  " + pitchSign + pitchDeg + "\u00B0";
        gui.drawString(font, headingText, 12, 12, 0xFFEAD086, true);

        int bottomTextY = Math.min(h - 34, centerY + bezelRadius - 22);
        if (sightedIsEntity && sightedLabel != null && sightedDistance >= 0) {
            Component text = Component.empty()
                    .append(sightedLabel)
                    .append("  \u2022  " + sightedDistance + "m");
            gui.drawCenteredString(font, text, centerX, bottomTextY, 0xFF9EEAF8);
        } else if (sightedDistance >= 0) {
            gui.drawCenteredString(font, sightedDistance + "m", centerX, bottomTextY, 0xFFD4BE82);
        } else {
            gui.drawCenteredString(font, "\u221E  \u2726", centerX, bottomTextY, 0xFFAEC8F0);
        }

        int mag = Math.round(currentMagnification());
        gui.drawString(font, mag + "\u00D7", 12, h - 28, 0xFFF2D27A, true);
        gui.drawString(font, Component.translatable("hud.tfascension.telescope.scroll"), 12, h - 16, 0xFFA89460, true);

        Component exitHint = Component.translatable("hud.tfascension.telescope.exit");
        int hintW = font.width(exitHint);
        gui.drawString(font, exitHint, w - hintW - 12, h - 16, 0xFFA89460, true);
    }

    private static void renderMountedScopeOverlay(GuiGraphics gui, int w, int h, float scale) {
        float minDim = Math.min(w, h);
        float mult = Math.min((float) w / minDim, (float) h / minDim) * scale;
        int iw = Mth.floor(minDim * mult);
        int ih = Mth.floor(minDim * mult);
        int x0 = (w - iw) / 2;
        int y0 = (h - ih) / 2;
        int x1 = x0 + iw;
        int y1 = y0 + ih;

        RenderSystem.enableBlend();
        gui.blit(SCOPE_OVERLAY, x0, y0, -90, 0.0f, 0.0f, iw, ih, iw, ih);
        RenderSystem.disableBlend();

        gui.fill(RenderType.guiOverlay(), 0, y1, w, h, -90, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), 0, 0, w, y0, -90, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), 0, y0, x0, y1, -90, 0xFF000000);
        gui.fill(RenderType.guiOverlay(), x1, y0, w, y1, -90, 0xFF000000);
    }
}

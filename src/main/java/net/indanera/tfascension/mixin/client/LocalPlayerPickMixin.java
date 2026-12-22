package net.indanera.tfascension.mixin.client;

import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.RegentThroneBlock;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
abstract class LocalPlayerPickMixin {
    @Inject(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;",
            at = @At("RETURN"), cancellable = true)
    private static void tfascension$pickOversizedBlocks(Entity entity, double blockRange, double entityRange, float partialTick,
                                                 CallbackInfoReturnable<HitResult> cir) {
        Level level = entity.level();
        Vec3 eye = entity.getEyePosition(partialTick);
        Vec3 end = eye.add(entity.getViewVector(partialTick).scale(blockRange));
        HitResult vanilla = cir.getReturnValue();
        double best = vanilla.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : vanilla.getLocation().distanceToSqr(eye);
        BlockHitResult found = null;

        double reach = blockRange + 2;
        int minCx = SectionPos.blockToSectionCoord(Mth.floor(eye.x - reach));
        int maxCx = SectionPos.blockToSectionCoord(Mth.floor(eye.x + reach));
        int minCz = SectionPos.blockToSectionCoord(Mth.floor(eye.z - reach));
        int maxCz = SectionPos.blockToSectionCoord(Mth.floor(eye.z + reach));
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                if (!(level.getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockState state = be.getBlockState();
                    var b = state.getBlock();
                    if (!(b instanceof GreatBellBlock || b instanceof RegentThroneBlock || b instanceof CastleStatueBlock)) {
                        continue;
                    }
                    BlockPos pos = be.getBlockPos();
                    if (pos.distToCenterSqr(eye) > (reach + 4) * (reach + 4)) {
                        continue;
                    }
                    BlockHitResult hit = state.getShape(level, pos, CollisionContext.of(entity)).clip(eye, end, pos);
                    if (hit == null) {
                        continue;
                    }
                    double dist = hit.getLocation().distanceToSqr(eye);
                    if (dist < best) {
                        best = dist;
                        found = hit;
                    }
                }
            }
        }
        if (found != null) {
            BlockPos pos = found.getBlockPos();
            Vec3 loc = found.getLocation();
            Vec3 clamped = new Vec3(Mth.clamp(loc.x, pos.getX(), pos.getX() + 1.0),
                    Mth.clamp(loc.y, pos.getY(), pos.getY() + 1.0),
                    Mth.clamp(loc.z, pos.getZ(), pos.getZ() + 1.0));
            cir.setReturnValue(new BlockHitResult(clamped, found.getDirection(), pos, false));
        }
    }
}

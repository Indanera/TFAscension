package net.indanera.tfascension.mixin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.RegentThroneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockCollisions.class)
abstract class BlockCollisionsMixin<T> {
    @Shadow @Final private AABB box;
    @Shadow @Final private CollisionContext context;
    @Shadow @Final private CollisionGetter collisionGetter;
    @Shadow @Final private VoxelShape entityShape;
    @Shadow @Final private boolean onlySuffocatingBlocks;
    @Shadow @Final private BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider;
    @Unique private Iterator<BlockPos> tfascension$oversized;

    @Inject(method = "computeNext", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/BlockCollisions;endOfData()Ljava/lang/Object;"), cancellable = true)
    private void tfascension$includeOversizedBlocks(CallbackInfoReturnable<T> cir) {
        if (onlySuffocatingBlocks) {
            return;
        }
        if (tfascension$oversized == null) {
            tfascension$oversized = tfascension$findOversizedBlocks().iterator();
        }
        while (tfascension$oversized.hasNext()) {
            BlockPos pos = tfascension$oversized.next();
            VoxelShape shape = collisionGetter.getBlockState(pos).getCollisionShape(collisionGetter, pos, context)
                    .move(pos.getX(), pos.getY(), pos.getZ());
            if (Shapes.joinIsNotEmpty(shape, entityShape, BooleanOp.AND)) {
                cir.setReturnValue(resultProvider.apply(pos.mutable(), shape));
                return;
            }
        }
    }

    @Unique
    private List<BlockPos> tfascension$findOversizedBlocks() {
        List<BlockPos> candidates = new ArrayList<>();
        for (int x = SectionPos.blockToSectionCoord(Mth.floor(box.minX - 2)); x <= SectionPos.blockToSectionCoord(Mth.floor(box.maxX + 2)); x++) {
            for (int z = SectionPos.blockToSectionCoord(Mth.floor(box.minZ - 2)); z <= SectionPos.blockToSectionCoord(Mth.floor(box.maxZ + 2)); z++) {
                if (collisionGetter.getChunkForCollisions(x, z) instanceof LevelChunk chunk) {
                    chunk.getBlockEntities().forEach((pos, blockEntity) -> {
                        if (pos.getY() + 5.05 < box.minY || pos.getY() > box.maxY || blockEntity.isRemoved()) {
                            return;
                        }
                        var state = blockEntity.getBlockState();
                        if ((state.getBlock() instanceof GreatBellBlock || state.getBlock() instanceof RegentThroneBlock)
                                && (!state.hasLargeCollisionShape() || tfascension$outsideVanillaSearch(pos))) {
                            candidates.add(pos);
                        }
                    });
                }
            }
        }
        return candidates;
    }

    @Unique
    private boolean tfascension$outsideVanillaSearch(BlockPos pos) {
        return tfascension$axisDistance(pos.getX(), box.minX, box.maxX)
                + tfascension$axisDistance(pos.getY(), box.minY, box.maxY)
                + tfascension$axisDistance(pos.getZ(), box.minZ, box.maxZ) > 1;
    }

    @Unique
    private static int tfascension$axisDistance(int coordinate, double min, double max) {
        return Math.max(0, Math.max(Mth.floor(min - 1.0E-7) - coordinate, coordinate - Mth.floor(max + 1.0E-7)));
    }
}

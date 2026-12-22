package net.indanera.tfascension.mixin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiFunction;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.GreatBellBlock;
import net.indanera.tfascension.block.OversizedBlocks;
import net.indanera.tfascension.block.RegentThroneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockCollisions;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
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
    @Shadow @Final private boolean onlySuffocatingBlocks;
    @Shadow @Final private BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider;
    @Unique private Iterator<BlockPos> tfascension$oversized;
    @Unique private VoxelShape tfascension$boxShape;

    @Inject(method = "computeNext", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/BlockCollisions;endOfData()Ljava/lang/Object;"), cancellable = true)
    private void tfascension$includeOversizedBlocks(CallbackInfoReturnable<T> cir) {
        if (onlySuffocatingBlocks) {
            return;
        }
        if (tfascension$oversized == null) {
            tfascension$oversized = tfascension$findOversizedBlocks().iterator();
        }
        if (tfascension$boxShape == null && tfascension$oversized.hasNext()) {
            tfascension$boxShape = Shapes.create(box);
        }
        while (tfascension$oversized.hasNext()) {
            BlockPos pos = tfascension$oversized.next();
            VoxelShape shape = collisionGetter.getBlockState(pos).getCollisionShape(collisionGetter, pos, context)
                    .move(pos.getX(), pos.getY(), pos.getZ());
            if (Shapes.joinIsNotEmpty(shape, tfascension$boxShape, BooleanOp.AND)) {
                cir.setReturnValue(resultProvider.apply(pos.mutable(), shape));
                return;
            }
        }
    }

    @Unique
    private List<BlockPos> tfascension$findOversizedBlocks() {
        if (!(collisionGetter instanceof Level level)) {
            return List.of();
        }
        List<BlockPos> near = OversizedBlocks.near(level, box);
        if (near.isEmpty()) {
            return near;
        }
        List<BlockPos> candidates = new ArrayList<>(near.size());
        for (BlockPos pos : near) {
            var state = level.getBlockState(pos);
            var b = state.getBlock();
            if ((b instanceof GreatBellBlock || b instanceof RegentThroneBlock || b instanceof CastleStatueBlock)
                    && (!state.hasLargeCollisionShape() || tfascension$outsideVanillaSearch(pos))) {
                candidates.add(pos);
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

package net.indanera.tfascension.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(StructurePiece.class)
public interface StructurePieceInvoker {
    @Invoker("getWorldPos")
    BlockPos.MutableBlockPos tfascension$worldPos(int x, int y, int z);

    @Invoker("placeBlock")
    void tfascension$placeBlock(WorldGenLevel level, BlockState state, int x, int y, int z, BoundingBox box);

    @Invoker("generateBox")
    void tfascension$generateBox(WorldGenLevel level, BoundingBox box, int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                                 BlockState boundary, BlockState inside, boolean existingOnly);
}

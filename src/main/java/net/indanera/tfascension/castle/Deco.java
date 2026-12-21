package net.indanera.tfascension.castle;

import net.indanera.tfascension.mixin.StructurePieceInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import twilightforest.block.BanisterBlock;

final class Deco {
    final StructurePieceInvoker inv;
    final WorldGenLevel level;
    final BoundingBox box;
    private final Mirror mirror;
    private final Rotation rotation;

    Deco(StructurePiece piece, WorldGenLevel level, BoundingBox chunkBox) {
        this.inv = (StructurePieceInvoker) piece;
        this.level = level;
        this.box = chunkBox;
        Mirror foundMirror = Mirror.NONE;
        Rotation foundRotation = Rotation.NONE;
        Direction worldNorth = CastlePlacer.localToWorld(inv, Direction.NORTH);
        Direction worldEast = CastlePlacer.localToWorld(inv, Direction.EAST);
        search:
        for (Mirror m : new Mirror[]{Mirror.NONE, Mirror.LEFT_RIGHT}) {
            for (Rotation r : Rotation.values()) {
                if (r.rotate(m.mirror(Direction.NORTH)) == worldNorth && r.rotate(m.mirror(Direction.EAST)) == worldEast) {
                    foundMirror = m;
                    foundRotation = r;
                    break search;
                }
            }
        }
        this.mirror = foundMirror;
        this.rotation = foundRotation;
    }

    BlockPos pos(int x, int y, int z) {
        return inv.tfascension$worldPos(x, y, z).immutable();
    }

    boolean inside(int x, int y, int z) {
        return box.isInside(pos(x, y, z));
    }

    BlockState get(int x, int y, int z) {
        return level.getBlockState(pos(x, y, z));
    }

    boolean isAir(int x, int y, int z) {
        return get(x, y, z).isAir();
    }

    boolean floorAndAir(int x, int floorY, int z) {
        BlockPos f = pos(x, floorY, z);
        BlockState fs = level.getBlockState(f);
        return !(fs.getBlock() instanceof StairBlock) && fs.isFaceSturdy(level, f, Direction.UP)
                && level.getBlockState(f.above()).isAir();
    }

    Direction dir(Direction local) {
        return local.getAxis().isVertical() ? local : CastlePlacer.localToWorld(inv, local);
    }

    BlockState orient(BlockState local) {
        return local.mirror(mirror).rotate(rotation);
    }

    boolean set(int x, int y, int z, BlockState local) {
        BlockPos p = pos(x, y, z);
        if (!box.isInside(p)) {
            return false;
        }
        BlockState state = orient(local);
        level.setBlock(p, state, Block.UPDATE_CLIENTS);
        if (needsShapeUpdate(state)) {
            level.getChunk(p).markPosForPostprocessing(p);
        }
        return true;
    }

    boolean setWorld(int x, int y, int z, BlockState world) {
        BlockPos p = pos(x, y, z);
        if (!box.isInside(p)) {
            return false;
        }
        level.setBlock(p, world, Block.UPDATE_CLIENTS);
        if (needsShapeUpdate(world)) {
            level.getChunk(p).markPosForPostprocessing(p);
        }
        return true;
    }

    boolean setIfAir(int x, int y, int z, BlockState local) {
        BlockPos p = pos(x, y, z);
        return box.isInside(p) && level.getBlockState(p).isAir() && set(x, y, z, local);
    }

    void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState local) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
                    set(x, y, z, local);
    }

    void fillIfAir(int x0, int y0, int z0, int x1, int y1, int z1, BlockState local) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++)
                    setIfAir(x, y, z, local);
    }

    boolean allAir(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++)
            for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++)
                for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                    BlockPos p = pos(x, y, z);
                    if (box.isInside(p) && !level.getBlockState(p).isAir()) {
                        return false;
                    }
                }
        return true;
    }

    boolean nearDoor(int x0, int y0, int z0, int x1, int y1, int z1, int r) {
        for (int x = Math.min(x0, x1) - r; x <= Math.max(x0, x1) + r; x++)
            for (int y = Math.min(y0, y1) - 1; y <= Math.max(y0, y1) + 1; y++)
                for (int z = Math.min(z0, z1) - r; z <= Math.max(z0, z1) + r; z++)
                    if (CastlePlacer.isDoorOrField(get(x, y, z))) {
                        return true;
                    }
        return false;
    }

    private static boolean needsShapeUpdate(BlockState state) {
        Block b = state.getBlock();
        return b instanceof StairBlock || b instanceof FenceBlock || b instanceof WallBlock || b instanceof IronBarsBlock
                || b instanceof CrossCollisionBlock || b instanceof BanisterBlock;
    }
}

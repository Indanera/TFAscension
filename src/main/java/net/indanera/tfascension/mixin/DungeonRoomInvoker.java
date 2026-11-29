package net.indanera.tfascension.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonRoom31Component;

@Mixin(FinalCastleDungeonRoom31Component.class)
public interface DungeonRoomInvoker {
    @Invoker("addDungeonExit")
    boolean tfascension$addDungeonExit(StructurePieceAccessor list, RandomSource random, Rotation rotation);
}

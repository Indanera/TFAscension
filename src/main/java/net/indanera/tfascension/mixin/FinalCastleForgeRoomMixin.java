package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastlePlacer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonForgeRoomComponent;

@Mixin(FinalCastleDungeonForgeRoomComponent.class)
public abstract class FinalCastleForgeRoomMixin {
    @Redirect(method = "postProcess", at = @At(value = "INVOKE", target =
            "Ltwilightforest/world/components/structures/finalcastle/FinalCastleDungeonForgeRoomComponent;generateAirBox(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;IIIIII)V"))
    private void tfascension$noRawCavern(FinalCastleDungeonForgeRoomComponent self, WorldGenLevel level, BoundingBox box,
                                         int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
    }

    @Redirect(method = "postProcess", at = @At(value = "INVOKE", target =
            "Ltwilightforest/world/components/structures/finalcastle/FinalCastleDungeonForgeRoomComponent;placeSignAtCurrentPosition(Lnet/minecraft/world/level/WorldGenLevel;IIILjava/lang/String;Ljava/lang/String;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;)V"))
    private void tfascension$noPlaceholderSign(FinalCastleDungeonForgeRoomComponent self, WorldGenLevel level, int x, int y, int z,
                                               String line1, String line2, BoundingBox box) {
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void tfascension$forge(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                   BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        CastlePlacer.forgeRoom((StructurePiece) (Object) this, level, chunkBox, random);
    }
}

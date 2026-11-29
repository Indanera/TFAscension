package net.indanera.tfascension.mixin;

import net.indanera.tfascension.castle.CastlePlacer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import twilightforest.world.components.structures.finalcastle.FinalCastleRoof13ConicalComponent;

@Mixin(FinalCastleRoof13ConicalComponent.class)
public abstract class FinalCastleRoof13ConicalMixin {
    @Inject(method = "postProcess", at = @At("TAIL"))
    private void tfascension$furnishConicalAttic(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
                                                 BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pos, CallbackInfo ci) {
        CastlePlacer.conicalAttic((FinalCastleRoof13ConicalComponent) (Object) this, level, chunkBox, random);
    }
}

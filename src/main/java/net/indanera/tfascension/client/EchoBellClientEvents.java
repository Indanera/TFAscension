package net.indanera.tfascension.client;

import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

@EventBusSubscriber(modid = TFAscension.MOD_ID, value = Dist.CLIENT)
public final class EchoBellClientEvents {
    @SubscribeEvent
    static void loadChunk(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide() && event.getChunk() instanceof LevelChunk chunk) {
            chunk.findBlocks(state -> state.is(ModBlocks.ECHO_BELL.get()),
                    (pos, state) -> chunk.getBlockEntity(pos.immutable(), LevelChunk.EntityCreationType.IMMEDIATE));
        }
    }

    private EchoBellClientEvents() {}
}

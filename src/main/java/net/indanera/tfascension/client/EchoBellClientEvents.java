package net.indanera.tfascension.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.world.level.chunk.LevelChunk;

public final class EchoBellClientEvents {
    static void register() {
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
            chunk.findBlocks(state -> state.is(ModBlocks.ECHO_BELL),
                    (pos, state) -> chunk.getBlockEntity(pos.immutable(), LevelChunk.EntityCreationType.IMMEDIATE));
        });
    }

    private EchoBellClientEvents() {}
}

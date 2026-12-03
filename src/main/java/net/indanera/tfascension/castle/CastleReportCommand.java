package net.indanera.tfascension.castle;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.loader.api.FabricLoader;
import net.indanera.tfascension.TFAscension;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonForgeRoomComponent;

public final class CastleReportCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            return;
        }
        dispatcher.register(Commands.literal("tfascension").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("castle_report")
                        .executes(c -> report(c.getSource(), 12))
                        .then(Commands.argument("chunks", IntegerArgumentType.integer(1, 32))
                                .executes(c -> report(c.getSource(), IntegerArgumentType.getInteger(c, "chunks"))))));
    }

    private static int report(CommandSourceStack source, int radius) {
        ServerLevel level = source.getLevel();
        BlockPos at = BlockPos.containing(source.getPosition());
        Map<String, Integer> counts = new TreeMap<>();
        Map<String, BlockPos> first = new TreeMap<>();
        ChunkPos centre = ChunkPos.containing(at);
        for (int cx = centre.x() - radius; cx <= centre.x() + radius; cx++) {
            for (int cz = centre.z() - radius; cz <= centre.z() + radius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    counts.merge("(unloaded chunks)", 1, Integer::sum);
                    continue;
                }
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir() || !section.maybeHas(s -> ns(s).equals(TFAscension.MOD_ID))) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
                    for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                            for (int x = 0; x < 16; x++) {
                                BlockState s = section.getBlockState(x, y, z);
                                if (ns(s).equals(TFAscension.MOD_ID)) {
                                    String key = "block " + BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
                                    counts.merge(key, 1, Integer::sum);
                                    first.putIfAbsent(key, new BlockPos(chunk.getPos().getMinBlockX() + x, baseY + y, chunk.getPos().getMinBlockZ() + z));
                                }
                            }
                        }
                    }
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null
                            && c.getLootTable().identifier().getNamespace().equals(TFAscension.MOD_ID)) {
                        String key = "loot " + c.getLootTable().identifier().getPath();
                        counts.merge(key, 1, Integer::sum);
                        first.putIfAbsent(key, be.getBlockPos());
                    }
                }
            }
        }
        int span = radius * 16 + 16;
        for (Entity e : level.getEntities((Entity) null, new AABB(at).inflate(span, 400, span),
                e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(TFAscension.MOD_ID))) {
            String key = "entity " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            counts.merge(key, 1, Integer::sum);
            first.putIfAbsent(key, e.blockPosition());
        }
        StringBuilder sb = new StringBuilder("Ascension castle report:");
        var castle = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValue(Identifier.fromNamespaceAndPath("twilightforest", "final_castle"));
        var start = castle == null ? null : level.structureManager().getStructureWithPieceAt(at, castle);
        if (start == null || !start.isValid()) {
            start = castle == null ? null : level.structureManager().getStructureAt(at, castle);
        }
        if (start != null && start.isValid()) {
            sb.append("\n  castle bbox ").append(start.getBoundingBox()).append(", world y ").append(level.getMinY()).append("..").append(level.getMaxY());
            start.getPieces().stream().filter(p -> p instanceof FinalCastleDungeonForgeRoomComponent)
                    .forEach(p -> sb.append("\n  forge room piece ").append(p.getBoundingBox()));
        }
        counts.forEach((k, v) -> sb.append("\n  ").append(k).append(" x").append(v).append(first.containsKey(k) ? " @ " + first.get(k).toShortString() : ""));
        TFAscension.LOGGER.info(sb.toString());
        source.sendSuccess(() -> Component.literal(sb.toString()), false);
        return counts.size();
    }

    private static String ns(BlockState state) {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
    }

    private CastleReportCommand() {}
}

package net.indanera.tfascension.castle;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.indanera.tfascension.TFAscension;
import net.indanera.tfascension.block.CastleStatueBlock;
import net.indanera.tfascension.block.CastleTapestryBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlock;
import net.indanera.tfascension.block.CastleWeaponRackBlockEntity;
import net.indanera.tfascension.block.GloamSconceBlock;
import net.indanera.tfascension.registry.ModBlocks;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import twilightforest.init.TFBlocks;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonForgeRoomComponent;
import twilightforest.world.components.structures.finalcastle.FinalCastleDungeonRoom31Component;

public final class CastleReportCommand {
    public static void register(RegisterCommandsEvent event) {
        if (FMLEnvironment.isProduction()) {
            return;
        }
        event.getDispatcher().register(Commands.literal("tfascension").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("castle_report")
                        .executes(c -> report(c.getSource(), 12))
                        .then(Commands.argument("chunks", IntegerArgumentType.integer(1, 32))
                                .executes(c -> report(c.getSource(), IntegerArgumentType.getInteger(c, "chunks")))))
                .then(Commands.literal("audit_castle")
                        .executes(c -> audit(c.getSource(), 10))
                        .then(Commands.argument("chunks", IntegerArgumentType.integer(1, 24))
                                .executes(c -> audit(c.getSource(), IntegerArgumentType.getInteger(c, "chunks"))))));
    }

    public static String runAuditSummary(ServerLevel level, BlockPos at, int radius) {
        int totalSconces = 0, floatingSconces = 0;
        int totalTapestries = 0, floatingTapestries = 0;
        int wallStatues = 0, floatingWallStatues = 0;
        int floorStatues = 0, backwardFloorStatues = 0;
        int totalRacks = 0, floatingRacks = 0, racksWithWeapons = 0;
        int blockedDoors = 0, propsTouchingFields = 0;
        int deadrockCorridorTiles = 0, litDeadrockCorridorTiles = 0;
        BlockPos firstFloatingSconce = null, firstFloatingTapestry = null, firstFloatingWallStatue = null;
        BlockPos firstFloatingRack = null, firstBlockedDoor = null, firstFieldTouch = null, firstBackwardStatue = null;

        List<BoundingBox> dungeonBoxes = new ArrayList<>();
        var castleStruct = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValue(Identifier.fromNamespaceAndPath("twilightforest", "final_castle"));
        if (castleStruct != null) {
            var start = level.structureManager().getStructureWithPieceAt(at, castleStruct);
            if (!start.isValid()) {
                start = level.structureManager().getStructureAt(at, castleStruct);
            }
            if (!start.isValid()) {
                ChunkPos c0 = ChunkPos.containing(at);
                search:
                for (int cx = c0.x() - radius; cx <= c0.x() + radius; cx++) {
                    for (int cz = c0.z() - radius; cz <= c0.z() + radius; cz++) {
                        LevelChunk ch = level.getChunkSource().getChunkNow(cx, cz);
                        if (ch == null) continue;
                        for (long ref : ch.getReferencesForStructure(castleStruct)) {
                            ChunkPos sp = ChunkPos.unpack(ref);
                            var candidate = level.getChunk(sp.x(), sp.z()).getStartForStructure(castleStruct);
                            if (candidate != null && candidate.isValid()) {
                                start = candidate;
                                break search;
                            }
                        }
                    }
                }
            }
            if (start.isValid()) {
                for (var piece : start.getPieces()) {
                    if (piece instanceof FinalCastleDungeonRoom31Component) {
                        dungeonBoxes.add(piece.getBoundingBox());
                    }
                }
            }
        }

        ChunkPos centre = ChunkPos.containing(at);
        for (int cx = centre.x() - radius; cx <= centre.x() + radius; cx++) {
            for (int cz = centre.z() - radius; cz <= centre.z() + radius; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                int minX = chunk.getPos().getMinBlockX();
                int minZ = chunk.getPos().getMinBlockZ();
                LevelChunkSection[] sections = chunk.getSections();
                for (int i = 0; i < sections.length; i++) {
                    LevelChunkSection section = sections[i];
                    if (section.hasOnlyAir()) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(i) << 4;
                    for (int y = 0; y < 16; y++) {
                        int wy = baseY + y;
                        for (int z = 0; z < 16; z++) {
                            int wz = minZ + z;
                            for (int x = 0; x < 16; x++) {
                                BlockState s = section.getBlockState(x, y, z);
                                if (s.isAir()) {
                                    continue;
                                }
                                Block b = s.getBlock();
                                BlockPos pos = new BlockPos(minX + x, wy, wz);

                                if (b instanceof GloamSconceBlock) {
                                    totalSconces++;
                                    Direction facing = s.getValue(GloamSconceBlock.FACING);
                                    BlockPos back = pos.relative(facing.getOpposite());
                                    if (!level.getBlockState(back).isFaceSturdy(level, back, facing)) {
                                        floatingSconces++;
                                        if (firstFloatingSconce == null) firstFloatingSconce = pos;
                                    }
                                } else if (b instanceof CastleTapestryBlock) {
                                    totalTapestries++;
                                    Direction facing = s.getValue(CastleTapestryBlock.FACING);
                                    BlockPos back = pos.relative(facing.getOpposite());
                                    if (!level.getBlockState(back).isFaceSturdy(level, back, facing)) {
                                        floatingTapestries++;
                                        if (firstFloatingTapestry == null) firstFloatingTapestry = pos;
                                    }
                                } else if (b instanceof CastleStatueBlock statue) {
                                    Direction facing = s.getValue(CastleStatueBlock.FACING);
                                    if (statue.statueType().wallMounted) {
                                        wallStatues++;
                                        BlockPos back = pos.relative(facing.getOpposite());
                                        if (!level.getBlockState(back).isFaceSturdy(level, back, facing)) {
                                            floatingWallStatues++;
                                            if (firstFloatingWallStatue == null) firstFloatingWallStatue = pos;
                                        }
                                    } else {
                                        floorStatues++;
                                        if (!level.getBlockState(pos.relative(facing)).isAir()) {
                                            backwardFloorStatues++;
                                            if (firstBackwardStatue == null) firstBackwardStatue = pos;
                                        }
                                    }
                                } else if (b instanceof CastleWeaponRackBlock) {
                                    totalRacks++;
                                    Direction facing = s.getValue(CastleWeaponRackBlock.FACING);
                                    BlockPos back = pos.relative(facing.getOpposite());
                                    if (!level.getBlockState(back).isFaceSturdy(level, back, facing)) {
                                        floatingRacks++;
                                        if (firstFloatingRack == null) firstFloatingRack = pos;
                                    }
                                    if (level.getBlockEntity(pos) instanceof CastleWeaponRackBlockEntity be
                                            && (!be.getItem(0).isEmpty() || !be.getItem(1).isEmpty())) {
                                        racksWithWeapons++;
                                    }
                                } else if (CastlePlacer.isDoorOrField(s)) {
                                    boolean isDoor = CastlePlacer.isCastleDoor(s);
                                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                                        BlockState adj = level.getBlockState(pos.relative(dir));
                                        if (ns(adj).equals(TFAscension.MOD_ID)
                                                && !CastlePlacer.isDoorOrField(adj)
                                                && !adj.is(ModBlocks.TREASURY_SEAL.get())
                                                && !adj.is(ModBlocks.DAWN_LAMP.get())
                                                && !adj.is(ModBlocks.GLOAM_BRICKS.get())
                                                && !adj.is(ModBlocks.CHISELED_GLOAM_BRICKS.get())) {
                                            if (isDoor) {
                                                blockedDoors++;
                                                if (firstBlockedDoor == null) firstBlockedDoor = pos.relative(dir);
                                            } else {
                                                propsTouchingFields++;
                                                if (firstFieldTouch == null) firstFieldTouch = pos.relative(dir);
                                            }
                                            break;
                                        }
                                    }
                                } else if ((s.is(TFBlocks.DEADROCK.get()) || s.is(TFBlocks.CRACKED_DEADROCK.get())
                                        || s.is(TFBlocks.WEATHERED_DEADROCK.get()))
                                        && level.getBlockState(pos.above()).isAir()
                                        && level.getBlockState(pos.above(2)).isAir()) {
                                    boolean hasCeiling = false;
                                    for (int dy = 3; dy <= 9; dy++) {
                                        if (!level.getBlockState(pos.above(dy)).isAir()) {
                                            hasCeiling = true;
                                            break;
                                        }
                                    }
                                    if (hasCeiling) {
                                        boolean inDungeon = dungeonBoxes.isEmpty();
                                        for (BoundingBox db : dungeonBoxes) {
                                            if (db.inflatedBy(1).isInside(pos)) {
                                                inDungeon = true;
                                                break;
                                            }
                                        }
                                        if (inDungeon) {
                                            deadrockCorridorTiles++;
                                            if (level.getBrightness(LightLayer.BLOCK, pos.above()) > 0) {
                                                litDeadrockCorridorTiles++;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        double lightPct = deadrockCorridorTiles == 0 ? 100.0
                : (100.0 * litDeadrockCorridorTiles / deadrockCorridorTiles);
        StringBuilder sb = new StringBuilder("=== Ascension Castle Structural Audit ===");
        sb.append("\n  Sconces: ").append(totalSconces).append(" (floating=").append(floatingSconces).append(fmtPos(firstFloatingSconce)).append(")");
        sb.append("\n  Tapestries: ").append(totalTapestries).append(" (floating=").append(floatingTapestries).append(fmtPos(firstFloatingTapestry)).append(")");
        sb.append("\n  Wall Statues: ").append(wallStatues).append(" (floating=").append(floatingWallStatues).append(fmtPos(firstFloatingWallStatue)).append(")");
        sb.append("\n  Floor Statues: ").append(floorStatues).append(" (backward=").append(backwardFloorStatues).append(fmtPos(firstBackwardStatue)).append(")");
        sb.append("\n  Weapon Racks: ").append(totalRacks).append(" (floating=").append(floatingRacks).append(fmtPos(firstFloatingRack))
                .append(", holdingWeapons=").append(racksWithWeapons).append(")");
        sb.append("\n  Blocked Castle Doors: ").append(blockedDoors).append(fmtPos(firstBlockedDoor));
        sb.append("\n  Props Touching Force Fields: ").append(propsTouchingFields).append(fmtPos(firstFieldTouch));
        sb.append(String.format("\n  Deadrock Corridor Light Coverage: %d/%d (%.1f%%)",
                litDeadrockCorridorTiles, deadrockCorridorTiles, lightPct));
        return sb.toString();
    }

    private static String fmtPos(BlockPos pos) {
        return pos == null ? "" : " first@" + pos.toShortString();
    }

    private static int audit(CommandSourceStack source, int radius) {
        String summary = runAuditSummary(source.getLevel(), BlockPos.containing(source.getPosition()), radius);
        TFAscension.LOGGER.info(summary);
        source.sendSuccess(() -> Component.literal(summary), false);
        return 1;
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

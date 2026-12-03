package net.indanera.tfascension.castle;

import com.mojang.brigadier.CommandDispatcher;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public final class DungeonDumpCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            return;
        }
        dispatcher.register(Commands.literal("tfascension").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("dungeon_dump").executes(c -> dump(c.getSource()))));
    }

    private static int dump(CommandSourceStack source) {
        ServerLevel level = source.getLevel();
        BlockPos at = BlockPos.containing(source.getPosition());
        var castle = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getValue(Identifier.fromNamespaceAndPath("twilightforest", "final_castle"));
        StructureStart start = castle == null ? null : level.structureManager().getStructureAt(at, castle);
        if (start == null || !start.isValid()) {
            source.sendFailure(Component.literal("no final castle at " + at.toShortString()));
            return 0;
        }
        Path out = Path.of("dungeon_dump.txt").toAbsolutePath();
        try (Writer w = Files.newBufferedWriter(out)) {
            BoundingBox dungeon = null;
            int i = 0;
            for (StructurePiece p : start.getPieces()) {
                String name = p.getClass().getSimpleName();
                BoundingBox b = p.getBoundingBox();
                w.write("piece " + i++ + " " + name + " depth=" + p.getGenDepth() + " o=" + p.getOrientation()
                        + " bb=" + b.minX() + "," + b.minY() + "," + b.minZ() + "," + b.maxX() + "," + b.maxY() + "," + b.maxZ() + "\n");
                if (name.contains("Dungeon")) {
                    dungeon = dungeon == null ? new BoundingBox(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ()) : dungeon.encapsulate(b);
                }
            }
            if (dungeon != null) {
                Map<BlockState, Character> palette = new HashMap<>();
                StringBuilder legend = new StringBuilder();
                w.write("region " + dungeon.minX() + "," + dungeon.minY() + "," + dungeon.minZ() + "," + dungeon.maxX() + "," + dungeon.maxY() + "," + dungeon.maxZ() + "\n");
                BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
                for (int y = dungeon.minY(); y <= dungeon.maxY(); y++) {
                    w.write("y " + y + "\n");
                    for (int z = dungeon.minZ(); z <= dungeon.maxZ(); z++) {
                        StringBuilder row = new StringBuilder();
                        for (int x = dungeon.minX(); x <= dungeon.maxX(); x++) {
                            BlockState s = level.getBlockState(m.set(x, y, z));
                            Character c = palette.get(s);
                            if (c == null) {
                                c = s.isAir() ? '.' : (char) ('!' + palette.size() + (palette.size() >= 13 ? 1 : 0));
                                if (!s.isAir() && c == '.') {
                                    c = '~';
                                }
                                palette.put(s, c);
                                legend.append("legend ").append(c).append(' ').append(s).append('\n');
                            }
                            row.append(c);
                        }
                        w.write(row.append('\n').toString());
                    }
                }
                w.write(legend.toString());
            }
        } catch (IOException e) {
            source.sendFailure(Component.literal(e.toString()));
            return 0;
        }
        TFAscension.LOGGER.info("dungeon dump written to {}", out);
        source.sendSuccess(() -> Component.literal("dungeon dump written to " + out), false);
        return 1;
    }

    private DungeonDumpCommand() {}
}

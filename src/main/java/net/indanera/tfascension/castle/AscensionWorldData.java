package net.indanera.tfascension.castle;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.indanera.tfascension.entity.RuneColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class AscensionWorldData extends SavedData {
    public static final int CASTLE_RADIUS = 320;
    private static final String NAME = "tfascension_castles";

    public enum Steward { NAGA, LICH, HYDRA, UR_GHAST, SNOW_QUEEN }

    private final List<Map.Entry<BlockPos, RuneColor>> brokenAnchors = new ArrayList<>();
    private final Map<BlockPos, EnumSet<Steward>> pedestals = new HashMap<>();

    public static AscensionWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(AscensionWorldData::new, AscensionWorldData::load, null), NAME);
    }

    public void anchorBroken(BlockPos pos, RuneColor color) {
        brokenAnchors.add(Map.entry(pos.immutable(), color));
        setDirty();
    }

    public void pedestal(BlockPos pos, Set<Steward> silenced) {
        pedestals.put(pos.immutable(), silenced.isEmpty() ? EnumSet.noneOf(Steward.class) : EnumSet.copyOf(silenced));
        setDirty();
    }

    public EnumSet<RuneColor> livingAnchors(BlockPos throne) {
        EnumSet<RuneColor> alive = EnumSet.of(RuneColor.YELLOW, RuneColor.BLUE, RuneColor.PINK);
        for (var e : brokenAnchors) {
            if (near(e.getKey(), throne)) {
                alive.remove(e.getValue());
            }
        }
        return alive;
    }

    public EnumSet<Steward> silenced(BlockPos throne) {
        EnumSet<Steward> out = EnumSet.noneOf(Steward.class);
        pedestals.forEach((pos, set) -> {
            if (near(pos, throne)) {
                out.addAll(set);
            }
        });
        return out;
    }

    private static boolean near(BlockPos a, BlockPos b) {
        return a.distSqr(b) <= (double) CASTLE_RADIUS * CASTLE_RADIUS;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag anchors = new ListTag();
        for (var e : brokenAnchors) {
            CompoundTag a = new CompoundTag();
            a.putLong("Pos", e.getKey().asLong());
            a.putString("Color", e.getValue().name());
            anchors.add(a);
        }
        tag.put("BrokenAnchors", anchors);
        ListTag peds = new ListTag();
        pedestals.forEach((pos, set) -> {
            CompoundTag p = new CompoundTag();
            p.putLong("Pos", pos.asLong());
            ListTag names = new ListTag();
            set.forEach(s -> names.add(StringTag.valueOf(s.name())));
            p.put("Silenced", names);
            peds.add(p);
        });
        tag.put("Pedestals", peds);
        return tag;
    }

    private static AscensionWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        AscensionWorldData data = new AscensionWorldData();
        for (Tag t : tag.getList("BrokenAnchors", Tag.TAG_COMPOUND)) {
            CompoundTag a = (CompoundTag) t;
            try {
                data.brokenAnchors.add(Map.entry(BlockPos.of(a.getLong("Pos")), RuneColor.valueOf(a.getString("Color"))));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (Tag t : tag.getList("Pedestals", Tag.TAG_COMPOUND)) {
            CompoundTag p = (CompoundTag) t;
            EnumSet<Steward> set = EnumSet.noneOf(Steward.class);
            for (Tag n : p.getList("Silenced", Tag.TAG_STRING)) {
                try {
                    set.add(Steward.valueOf(n.getAsString()));
                } catch (IllegalArgumentException ignored) {
                }
            }
            data.pedestals.put(BlockPos.of(p.getLong("Pos")), set);
        }
        return data;
    }
}

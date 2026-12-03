package net.indanera.tfascension.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public interface AscensionEntityData {
    static CompoundTag get(Entity entity) {
        return ((AscensionEntityData) entity).tfascension$data();
    }

    CompoundTag tfascension$data();
}

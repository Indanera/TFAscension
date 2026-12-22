package net.indanera.tfascension.block;

import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class RegentTrophyBlockEntity extends BlockEntity {
    private int age;
    private int pulseTicks;

    public RegentTrophyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REGENT_TROPHY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RegentTrophyBlockEntity be) {
        be.age++;
        if (be.pulseTicks > 0) {
            be.pulseTicks--;
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == 0) {
            pulseTicks = Math.max(pulseTicks, param);
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public float age(float partialTick) {
        return age + partialTick;
    }

    public float pulse(float partialTick) {
        return pulseTicks <= 0 ? 0f : Math.max(0f, (pulseTicks - partialTick) / 24f);
    }
}

package net.indanera.tfascension.block;

import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class CastleStatueBlockEntity extends BlockEntity {
    public CastleStatueBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASTLE_STATUE, pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CastleStatueBlockEntity be) {
        if ((level.getGameTime() + pos.asLong()) % 40 != 0) {
            return;
        }
        if (!(state.getBlock() instanceof CastleStatueBlock statueBlock)) {
            return;
        }
        StatueType type = statueBlock.statueType();
        boolean inlaid = state.getValue(CastleStatueBlock.RUNE).active();
        int radius = inlaid ? type.inlaidRadius : type.baseRadius;
        AABB area = new AABB(pos).inflate(radius);
        for (Player player : level.getEntitiesOfClass(Player.class, area, p -> !p.isSpectator() && p.isAlive())) {
            player.addEffect(new MobEffectInstance(type.effect, type.durationTicks, type.amplifier, true, false, true));
            if (type == StatueType.BELL_SERAPH) {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, type.durationTicks, 0, true, false, true));
            }
        }
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (level != null) {
            OversizedBlocks.add(level, worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level != null) {
            OversizedBlocks.remove(level, worldPosition);
        }
        super.setRemoved();
    }
}

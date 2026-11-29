package net.indanera.tfascension.block;

import java.util.ArrayDeque;
import java.util.Deque;
import net.indanera.tfascension.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class EchoBellBlockEntity extends BlockEntity {
    private static final int SWING_TICKS = 32;
    private final Deque<Swing> swings = new ArrayDeque<>(3);
    private int ticks;

    public EchoBellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ECHO_BELL.get(), pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EchoBellBlockEntity bell) {
        if (!bell.swings.isEmpty()) {
            bell.ticks++;
            bell.discardFinishedSwings();
        }
    }

    void startSwing(int direction) {
        discardFinishedSwings();
        swings.addLast(new Swing(ticks, direction));
    }

    public float swingAngle(float partialTick) {
        float angle = 0f;
        for (Swing swing : swings) {
            float elapsed = Mth.clamp(ticks - swing.start() + partialTick, 0f, SWING_TICKS);
            double attack = Mth.smoothstep(Math.min(elapsed / 4f, 1f));
            double release = Mth.smoothstep(Math.min((SWING_TICKS - elapsed) / 9f, 1f));
            angle += 20f * swing.direction() * Mth.sin(elapsed * .40f)
                    * attack * release * Math.exp(-elapsed * .08f);
        }
        return angle;
    }

    private void discardFinishedSwings() {
        while (!swings.isEmpty() && ticks - swings.getFirst().start() >= SWING_TICKS) {
            swings.removeFirst();
        }
    }

    private record Swing(int start, int direction) {}
}

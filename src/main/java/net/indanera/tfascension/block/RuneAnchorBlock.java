package net.indanera.tfascension.block;

import net.indanera.tfascension.castle.AscensionWorldData;
import net.indanera.tfascension.entity.RuneColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class RuneAnchorBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 3, 15),
            Block.box(3, 3, 3, 13, 11, 13),
            Block.box(2, 11, 2, 14, 24, 14));
    private final RuneColor color;

    public RuneAnchorBlock(RuneColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    public RuneColor color() {
        return color;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int rgb = color.rgb();
        DustParticleOptions dust = new DustParticleOptions(
                new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), 1.15f);
        double cx = pos.getX() + .5, cy = pos.getY() + 1.25, cz = pos.getZ() + .5;
        double a = random.nextDouble() * Math.PI * 2;
        level.addParticle(dust, cx + Math.cos(a) * .35, cy + random.nextDouble() * .5, cz + Math.sin(a) * .35, 0, .06, 0);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.END_ROD, cx + (random.nextDouble() - .5) * .2, pos.getY() + 1.75,
                    cz + (random.nextDouble() - .5) * .2, 0, .12 + random.nextDouble() * .06, 0);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server) {
            int rgb = color.rgb();
            DustParticleOptions dust = new DustParticleOptions(
                    new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), 1.6f);
            server.sendParticles(dust, pos.getX() + .5, pos.getY() + 1.2, pos.getZ() + .5, 36, .35, .6, .35, .08);
            server.sendParticles(ParticleTypes.END_ROD, pos.getX() + .5, pos.getY() + 1.4, pos.getZ() + .5, 18, .3, .5, .3, .12);
            server.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1.4f, .8f);
            if (!player.isCreative()) {
                AscensionWorldData.get(server).anchorBroken(pos, color);
                player.displayClientMessage(Component.translatable("message.tfascension.anchor_broken." + color.name().toLowerCase()), true);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}

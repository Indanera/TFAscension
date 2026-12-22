package net.indanera.tfascension.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.indanera.tfascension.block.GravestoneBlock;
import net.indanera.tfascension.entity.LostSoul;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public class GraveLanternItem extends Item {
    private static final int SOUL_RANGE = 24, GRAVE_RANGE = 32, GRAVE_HEIGHT = 12, COOLDOWN = 100;
    private static final int REVEAL_TICKS = 20 * 12;
    private static final int MAX_BEACONS = 16;

    private record Beacons(UUID player, List<BlockPos> graves, long until) {}

    private static final Map<ServerLevel, List<Beacons>> BEACONS = new WeakHashMap<>();

    public GraveLanternItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
            List<LostSoul> souls = level.getEntitiesOfClass(LostSoul.class, player.getBoundingBox().inflate(SOUL_RANGE));
            souls.sort(Comparator.comparingDouble(s -> s.distanceToSqr(player)));
            for (LostSoul soul : souls) {
                soul.tryAttach(player);
                soul.addEffect(new MobEffectInstance(MobEffects.GLOWING, REVEAL_TICKS, 0, false, false));
            }
            List<BlockPos> graves = new ArrayList<>();
            BlockPos c = player.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-GRAVE_RANGE, -GRAVE_HEIGHT, -GRAVE_RANGE),
                    c.offset(GRAVE_RANGE, GRAVE_HEIGHT, GRAVE_RANGE))) {
                if (GravestoneBlock.isAwaiting(level.getBlockState(p))) {
                    graves.add(p.immutable());
                }
            }
            graves.sort(Comparator.comparingDouble(p -> p.distSqr(c)));
            List<Beacons> lit = BEACONS.computeIfAbsent(server, l -> new ArrayList<>());
            lit.removeIf(b -> b.player().equals(sp.getUUID()));
            if (!graves.isEmpty()) {
                lit.add(new Beacons(sp.getUUID(), List.copyOf(graves.subList(0, Math.min(MAX_BEACONS, graves.size()))),
                        server.getGameTime() + REVEAL_TICKS));
            }

            int following = LostSoul.countLedBy(player);
            Component message = following == 0 && graves.isEmpty()
                    ? Component.translatable("message.tfascension.lantern_nothing")
                    : Component.translatable("message.tfascension.lantern_raised", following, LostSoul.followLimit(player), graves.size());
            sp.sendOverlayMessage(message);
            level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.2f, .7f);
            level.playSound(null, player.blockPosition(), SoundEvents.LANTERN_PLACE, SoundSource.PLAYERS, .8f, .8f);
            player.getCooldowns().addCooldown(stack, COOLDOWN);
        }
        return InteractionResult.SUCCESS;
    }

    public static void tickBeacons(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 3 != 0) {
            return;
        }
        List<Beacons> lit = BEACONS.get(level);
        if (lit == null || lit.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        lit.removeIf(b -> now > b.until());
        for (Beacons b : lit) {
            if (!(level.getPlayerByUUID(b.player()) instanceof ServerPlayer player)) {
                continue;
            }
            for (BlockPos grave : b.graves()) {
                if (!GravestoneBlock.isAwaiting(level.getBlockState(grave))) {
                    continue;
                }
                double y = grave.getY() + 1.1 + level.getRandom().nextDouble() * 5;
                level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true, false, grave.getX() + .5, y, grave.getZ() + .5,
                        2, .06, .25, .06, .005);
                level.sendParticles(player, ParticleTypes.SOUL, true, false, grave.getX() + .5, grave.getY() + 6.2, grave.getZ() + .5,
                        1, .15, .1, .15, .01);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.tfascension.grave_lantern.desc").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("item.tfascension.grave_lantern.desc2").withStyle(ChatFormatting.GRAY));
    }
}

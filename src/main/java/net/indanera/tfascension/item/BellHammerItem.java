package net.indanera.tfascension.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.Vec3;

public class BellHammerItem extends SwordItem {
    public static final double RADIUS = 3;
    public static final float SPLASH = 4;

    public BellHammerItem(Properties properties) {
        super(Tiers.DIAMOND, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && !(attacker instanceof Player p && p.getAttackStrengthScale(.5f) < .9f)) {
            toll(target, attacker);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    public static int toll(LivingEntity target, LivingEntity attacker) {
        int hit = 0;
        for (LivingEntity e : target.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(RADIUS),
                e -> e != attacker && e != target && e.isAlive() && !e.isAlliedTo(attacker)
                        && !(e instanceof TamableAnimal t && t.isOwnedBy(attacker)))) {
            if (e.hurt(attacker.damageSources().sonicBoom(attacker), SPLASH)) {
                Vec3 push = e.position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(.6);
                e.push(push.x, .2, push.z);
                hit++;
            }
        }
        target.level().playSound(null, target.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, .8f, 1.4f);
        return hit;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tfascension.bell_hammer.desc").withStyle(ChatFormatting.GRAY));
    }
}

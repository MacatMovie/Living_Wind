package com.macatmovie.livingwind.item;

import com.macatmovie.livingwind.balloon.ConfettiBurst;
import com.macatmovie.livingwind.balloon.ConfettiData;
import com.macatmovie.livingwind.balloon.PaperPalette;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import com.macatmovie.livingwind.registry.ModItems;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;


public final class ConfettiItem extends Item {
    public ConfettiItem(Properties properties) { super(properties); }

    public static boolean mixed(ItemStack stack) {
        return ConfettiData.read(stack).length>1;
    }

    public static int color(ItemStack stack) {
        if(mixed(stack))return 0xffffff;
        return !stack.has(DataComponents.DYED_COLOR) ? 0xffffff : BalloonItem.color(stack);
    }
    static int[] palette(ItemStack stack) {
        int[] data = ConfettiData.read(stack);
        if (data.length > 1 && data.length <= PaperPalette.LIMIT && PaperPalette.width(data, 0) == data.length)
            return data;
        return new int[]{color(stack)};
    }

    @Override public Component getName(ItemStack stack) {
        return mixed(stack) ? Component.translatable("item.livingwind.mixed_confetti") : super.getName(stack);
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context,
            net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
        if (mixed(stack)) lines.accept(swatches(palette(stack)));
    }

    static Component swatches(int[] colors) {
        var text = Component.empty();
        for (int rgb : colors) text.append(Component.literal("■").withStyle(s -> s.withColor(rgb & 0xFFFFFF)));
        return text;
    }

    private static void toss(ServerLevel level, Vec3 point, Vec3 direction, ItemStack stack) {
        ConfettiBurst.toss(level, point, direction, palette(stack));
        level.playSound(null, point.x, point.y, point.z, SoundEvents.BOOK_PAGE_TURN,
                SoundSource.PLAYERS, .6F, 1.15F + level.getRandom().nextFloat() * .25F);
    }

    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Vec3 look = player.getLookAngle();
            toss(server, player.getEyePosition().add(look.scale(.45)).add(0, -.16, 0), look, stack);
            stack.consume(1, player);
            player.getCooldowns().addCooldown(stack, 5);
        }
        return InteractionResult.SUCCESS;
    }

    public static void setup() {
            DispenserBlock.registerBehavior(ModItems.CONFETTI.get(), new DefaultDispenseItemBehavior() {
                @Override protected ItemStack execute(BlockSource source, ItemStack stack) {
                    var facing = source.state().getValue(DispenserBlock.FACING);
                    var direction = new Vec3(facing.getStepX(),facing.getStepY(),facing.getStepZ());
                    toss(source.level(), Vec3.atCenterOf(source.pos()).add(direction.scale(.65)), direction, stack);
                    stack.shrink(1);
                    return stack;
                }
            });
    }
}

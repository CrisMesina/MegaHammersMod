package com.dev.megahammers.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

import net.minecraft.world.item.TooltipFlag;


import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Pico que rompe un área de size x size (por depth capas de profundidad)
 * alrededor del bloque picado, según la cara que estés mirando.
 * Agáchate (shift) para picar un solo bloque.
 */

public class HammerItem extends PickaxeItem {
    // Evita recursión: destroyBlock() vuelve a llamar a onBlockStartBreak
    private static final Set<UUID> BREAKING = new HashSet<>();

    private final int size;
    private final int depth;

    public HammerItem(Tier tier, int attackDamage, float attackSpeed, int size, int depth, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
        this.size = size;
        this.depth = depth;
    }


    @Override
    public Component getName(ItemStack stack){
        return new TextComponent("Mega ")
                .withStyle(ChatFormatting.GOLD,ChatFormatting.BOLD)
                .append(new TextComponent("Martillo ")
                        .withStyle(ChatFormatting.RED))
                .append(new TextComponent(size + "x" + size)
                        .withStyle(style -> style.withColor(0x55FFFF).withBold(false)));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag){
        tooltip.add(new TextComponent("Rompe un área de " + size + "x" + size)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(new TextComponent("Agachate para picar un solo bloque")
                .withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));

    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        Level level = player.level;
        if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) return false;
        if (player.isCrouching() || BREAKING.contains(player.getUUID())) return false;

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Direction face = hit.getDirection();

        // Rango centrado: 3 -> -1..1, 5 -> -2..2, 10 -> -4..5
        int lo = -(size - 1) / 2;
        int hi = size / 2;

        BREAKING.add(player.getUUID());
        try {
            outer:
            for (int a = lo; a <= hi; a++) {
                for (int b = lo; b <= hi; b++) {
                    for (int d = 0; d < depth; d++) {
                        BlockPos target = switch (face.getAxis()) {
                            case Y -> pos.offset(a, -face.getStepY() * d, b);
                            case X -> pos.offset(-face.getStepX() * d, a, b);
                            case Z -> pos.offset(a, b, -face.getStepZ() * d);
                        };
                        if (target.equals(pos)) continue; // el bloque original lo rompe el juego

                        // Si el pico se rompió, parar
                        if (player.getMainHandItem() != stack || stack.isEmpty()) break outer;

                        BlockState state = level.getBlockState(target);
                        if (state.isAir()) continue;
                        if (state.getDestroySpeed(level, target) < 0) continue;   // bedrock, etc.
                        if (level.getBlockEntity(target) != null) continue;       // cofres, spawners...
                        if (!stack.isCorrectToolForDrops(state)) continue;        // solo lo que pica un pico

                        serverPlayer.gameMode.destroyBlock(target); // respeta protecciones, drops y durabilidad
                    }
                }
            }
        } finally {
            BREAKING.remove(player.getUUID());
        }
        return false; // deja que el juego rompa el bloque original normalmente
    }

}

package com.example.riptidecooldown;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RiptideCooldown implements ModInitializer {
    public static final int COOLDOWN_TICKS = 30 * 20; // 30 seconds

    private final Set<UUID> spinning = new HashSet<>();

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                boolean now = player.isAutoSpinAttack();
                boolean was = spinning.contains(player.getUUID());

                if (now && !was) {
                    spinning.add(player.getUUID());
                    // Riptide just fired: put the trident on cooldown
                    for (InteractionHand hand : InteractionHand.values()) {
                        ItemStack stack = player.getItemInHand(hand);
                        if (stack.is(Items.TRIDENT)) {
                            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
                            break;
                        }
                    }
                } else if (!now && was) {
                    spinning.remove(player.getUUID());
                }
            }
        });
    }
}

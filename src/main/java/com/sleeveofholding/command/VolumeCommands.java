package com.sleeveofholding.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.volume.StackVolumeOverrides;
import com.sleeveofholding.volume.VolumeManager;
import com.sleeveofholding.volume.VolumeOverrides;
import com.sleeveofholding.volume.VolumeResolution;
import com.sleeveofholding.volume.VolumeUnits;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Administrative commands for inspecting and overriding volumes.
 * 用于查看和覆盖体积的管理指令。
 *
 * <p>Command root is {@code /sleeve}. Both global (item-ID) and single-stack overrides
 * are supported. NBT is intentionally ignored by global overrides.</p>
 * <p>命令根为 {@code /sleeve}。同时支持全局（物品 ID）覆盖与单组覆盖。全局覆盖刻意忽略
 * NBT。</p>
 */
public final class VolumeCommands {
    private static final double MIN_LITERS = 0.001D;
    private static final double MAX_LITERS = 1_000_000.0D;
    private static final int OP_PERMISSION_LEVEL = 2;

    private VolumeCommands() {
    }

    /**
     * Registers the {@code /sleeve volume ...} command tree.
     * 注册 {@code /sleeve volume ...} 命令树。
     */
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("sleeve")
                .then(Commands.literal("status")
                        .executes(VolumeCommands::status))
                .then(Commands.literal("volume")
                        .then(Commands.literal("get")
                                .executes(VolumeCommands::getVolume))
                        .then(Commands.literal("global")
                                .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("liters", DoubleArgumentType.doubleArg(MIN_LITERS, MAX_LITERS))
                                                .executes(VolumeCommands::setGlobalVolume)))
                                .then(Commands.literal("clear")
                                        .executes(VolumeCommands::clearGlobalVolume)))
                        .then(Commands.literal("stack")
                                .requires(source -> source.hasPermission(OP_PERMISSION_LEVEL))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("liters", DoubleArgumentType.doubleArg(MIN_LITERS, MAX_LITERS))
                                                .executes(VolumeCommands::setStackVolume)))
                                .then(Commands.literal("clear")
                                        .executes(VolumeCommands::clearStackVolume))));
        event.getDispatcher().register(root);
    }

    /**
     * {@code /sleeve status}: shows the caller's volume usage and module slot count.
     * 显示调用者的体积占用和模块槽数量。
     */
    private static int status(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_backpack"));
            return 0;
        }
        PlayerBackpack backpack = optional.get();
        String used = VolumeUnits.formatLiters(backpack.getInventory().getUsedVolumeMl());
        String capacity = VolumeUnits.formatLiters(backpack.getInventory().getCapacityMl());
        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.status",
                used, capacity, backpack.getInventory().size(), backpack.getActiveModuleSlots()), false);
        return 1;
    }

    /**
     * {@code /sleeve volume get}: shows the effective volume and its source.
     * 查看手中物品的最终体积及其来源。
     */
    private static int getVolume(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        VolumeResolution resolution = VolumeManager.resolve(held);
        Component sourceName = Component.translatable(resolution.source().translationKey());
        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.volume.get",
                held.getHoverName(), VolumeUnits.formatLiters(resolution.unitVolumeMl()), sourceName), false);
        return 1;
    }

    /**
     * {@code /sleeve volume global set <liters>}: writes an item-ID override to the
     * global config table. All NBT variants of this registered item are affected.
     * 向全局配置覆盖表写入物品 ID 覆盖。该注册物品的所有 NBT 变体都会生效。
     */
    private static int setGlobalVolume(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        Item item = held.getItem();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        if (itemId == null) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        int volumeMl;
        try {
            volumeMl = VolumeUnits.litersToMilliliters(DoubleArgumentType.getDouble(context, "liters"));
        } catch (RuntimeException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }

        if (!VolumeOverrides.setGlobalMl(item, volumeMl)) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.save_failed"));
            return 0;
        }

        String liters = VolumeUnits.formatLiters(volumeMl);
        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.volume.global.set",
                held.getHoverName(), itemId.toString(), liters), true);
        return 1;
    }

    /**
     * {@code /sleeve volume global clear}: removes the item-ID override.
     * 移除物品 ID 全局覆盖。
     */
    private static int clearGlobalVolume(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        Item item = held.getItem();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        if (itemId == null) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        if (VolumeOverrides.getGlobalMl(item).isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.volume.global.none",
                    held.getHoverName(), itemId.toString()));
            return 0;
        }

        if (!VolumeOverrides.removeGlobalMl(item)) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.save_failed"));
            return 0;
        }

        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.volume.global.clear",
                held.getHoverName(), itemId.toString()), true);
        return 1;
    }

    /**
     * {@code /sleeve volume stack set <liters>}: writes an override into the held
     * stack's NBT. Only this stack is affected.
     * 将覆盖值写入手中堆叠的 NBT，只影响这一组物品。
     */
    private static int setStackVolume(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        int volumeMl;
        try {
            volumeMl = VolumeUnits.litersToMilliliters(DoubleArgumentType.getDouble(context, "liters"));
        } catch (RuntimeException exception) {
            source.sendFailure(Component.literal(exception.getMessage()));
            return 0;
        }

        StackVolumeOverrides.setMl(held, volumeMl);
        markInventoryChanged(player);
        String liters = VolumeUnits.formatLiters(volumeMl);
        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.volume.stack.set", liters), true);
        return 1;
    }

    /**
     * {@code /sleeve volume stack clear}: removes the held stack's NBT override.
     * 移除手中堆叠的 NBT 覆盖。
     */
    private static int clearStackVolume(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.no_item"));
            return 0;
        }

        OptionalInt previous = StackVolumeOverrides.getMl(held);
        if (previous.isEmpty()) {
            source.sendFailure(Component.translatable("commands.sleeveofholding.volume.stack.none"));
            return 0;
        }

        StackVolumeOverrides.clear(held);
        markInventoryChanged(player);
        source.sendSuccess(() -> Component.translatable("commands.sleeveofholding.volume.stack.clear"), true);
        return 1;
    }

    /**
     * Marks the player inventory as changed and sends the current menu contents again.
     * 标记玩家背包已变更，并重新发送当前菜单内容。
     */
    private static void markInventoryChanged(ServerPlayer player) {
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }
}

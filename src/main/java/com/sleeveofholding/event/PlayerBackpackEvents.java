package com.sleeveofholding.event;

import com.sleeveofholding.SleeveOfHoldingMod;
import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.capability.PlayerBackpackProvider;
import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.menu.BackpackMenu;
import com.sleeveofholding.menu.ContainerVolumeIntegration;
import com.sleeveofholding.network.BackpackNetwork;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Attaches, copies and synchronizes the player backpack capability.
 * 附加、复制并同步玩家背包能力。
 */
@Mod.EventBusSubscriber(modid = SleeveOfHoldingMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerBackpackEvents {
    private static final ResourceLocation CAPABILITY_ID =
            ResourceLocation.fromNamespaceAndPath(SleeveOfHoldingMod.MODID, "player_backpack");

    private PlayerBackpackEvents() {
    }

    /**
     * Adds a backpack provider to every player entity on both logical sides.
     * 在逻辑客户端和服务端为每个玩家实体附加背包提供者。
     */
    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) {
            return;
        }
        PlayerBackpackProvider provider = new PlayerBackpackProvider();
        event.addCapability(CAPABILITY_ID, provider);
        event.addListener(provider::invalidate);
    }

    /**
     * Copies backpack data on respawn/dimension change unless the player died without
     * the keepInventory game rule.
     * 在重生或切换维度时复制背包数据；如果玩家死亡且未开启 keepInventory，则不复制。
     */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        boolean keepOnDeath = event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
        if (event.isWasDeath() && !keepOnDeath) {
            return;
        }

        event.getOriginal().reviveCaps();
        try {
            Optional<PlayerBackpack> oldData = event.getOriginal().getCapability(SleeveCapabilities.PLAYER_BACKPACK).resolve();
            Optional<PlayerBackpack> newData = event.getEntity().getCapability(SleeveCapabilities.PLAYER_BACKPACK).resolve();
            if (oldData.isPresent() && newData.isPresent()) {
                newData.get().copyFrom(oldData.get());
            }
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    /**
     * Drops custom inventory and module items on death. Runs after other death handlers
     * so a canceled death event does not cause a loss.
     * 死亡时掉落自定义背包和模块。放在其他死亡处理器之后执行，避免死亡的取消事件导致丢失。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }
        if (player.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            return;
        }

        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return;
        }
        PlayerBackpack backpack = optional.get();

        // Drop custom rows and modules first; vanilla handles the hotbar, armor and offhand.
        // 先掉落自定义条目和模块；快捷栏、盔甲和副手由原版处理。
        for (ItemStack stack : backpack.snapshotInventoryStacks()) {
            dropStack(player, stack);
        }
        for (ItemStack module : backpack.snapshotModules()) {
            dropStack(player, module);
        }
        backpack.clear();
    }

    /**
     * Reconciles modules hidden by a smaller config and sends header data.
     * 处理因配置缩小而隐藏的模块，并发送头部数据。
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return;
        }
        PlayerBackpack backpack = optional.get();

        ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
        for (ItemStack hidden : backpack.takeInactiveModules()) {
            insertOrDrop(player, backpack, hidden);
        }
        backpack.refreshCapacity();
        BackpackNetwork.sync(player);
    }

    /**
     * Sends header data after respawn.
     * 重生后发送头部数据。
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
            BackpackNetwork.sync(player);
        }
    }

    /**
     * Replaces the player's main-inventory slots with the volume viewport when any
     * ordinary container opens. In creative mode this keeps the container's player area
     * consistent with the volume inventory; the creative item picker itself stays vanilla.
     * 任何普通容器打开时，把玩家的主背包槽替换为体积视窗。创造模式下容器里的玩家区域也与
     * 体积背包一致；创造模式选物品界面本身保持原版。
     */
    @SubscribeEvent
    public static void onContainerOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.isSpectator()) {
            return;
        }
        AbstractContainerMenu menu = event.getContainer();
        if (menu instanceof BackpackMenu) {
            return;
        }
        ContainerVolumeIntegration.replacePlayerMainSlots(menu, player);
    }

    /**
     * Redirects item pickups into the hotbar and volume backpack. Vanilla is canceled so
     * the hidden 27 main inventory slots can never receive picked items.
     * 把地面拾取重定向到快捷栏和体积背包。取消原版处理，保证隐藏的 27 个主背包槽永远不会
     * 收到拾取物。
     */
    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.isSpectator() || event.isCanceled()) {
            return;
        }
        Optional<PlayerBackpack> optional = SleeveCapabilities.get(player);
        if (optional.isEmpty()) {
            return;
        }
        PlayerBackpack backpack = optional.get();
        ItemEntity itemEntity = event.getItem();
        ItemStack itemStack = itemEntity.getItem();
        if (itemStack.isEmpty()) {
            event.setCanceled(true);
            return;
        }

        // Try the hotbar first, like vanilla pickup order, then the volume main storage.
        // 像原版拾取顺序一样先尝试快捷栏，再进入体积主背包。
        int hotbarInserted = insertIntoHotbar(player.getInventory(), itemStack);
        int remaining = itemStack.getCount() - hotbarInserted;
        int volumeInserted = 0;
        if (remaining > 0) {
            ItemStack toInsert = itemStack.copy();
            toInsert.setCount(remaining);
            volumeInserted = backpack.getInventory().insert(toInsert, false);
        }
        int picked = hotbarInserted + volumeInserted;

        // Always cancel vanilla insertion so the hidden main slots are never used.
        // 始终取消原版插入，避免使用隐藏的主背包槽。
        event.setCanceled(true);
        if (picked <= 0) {
            return;
        }

        ItemStack pickedCopy = itemStack.copy();
        pickedCopy.setCount(picked);
        itemStack.shrink(picked);
        ForgeEventFactory.firePlayerItemPickupEvent(player, itemEntity, pickedCopy.copy());
        player.take(itemEntity, picked);
        if (itemStack.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(itemStack);
        }
        player.awardStat(Stats.ITEM_PICKED_UP.get(pickedCopy.getItem()), picked);
        player.onItemPickup(itemEntity);
        player.getInventory().setChanged();
    }

    /**
     * Inserts into the nine hotbar slots with vanilla-like merging and empty-slot rules.
     * 用类似原版的合并与空槽规则插入九个快捷栏槽位。
     *
     * @return number of items inserted
     *         插入的数量
     */
    private static int insertIntoHotbar(Inventory inventory, ItemStack source) {
        int remaining = source.getCount();
        int initial = remaining;
        if (remaining <= 0) {
            return 0;
        }

        for (int slot = 0; slot < 9 && remaining > 0; slot++) {
            ItemStack existing = inventory.getItem(slot);
            if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, source)) {
                int space = existing.getMaxStackSize() - existing.getCount();
                if (space > 0) {
                    int moved = Math.min(space, remaining);
                    existing.grow(moved);
                    remaining -= moved;
                }
            }
        }

        for (int slot = 0; slot < 9 && remaining > 0; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                int moved = Math.min(source.getMaxStackSize(), remaining);
                inventory.setItem(slot, source.copyWithCount(moved));
                remaining -= moved;
            }
        }
        return initial - remaining;
    }

    /**
     * Drains any items that vanilla or another mod placed into the hidden 27 main slots.
     * Capacity overflow is dropped at the player's feet rather than left hidden.
     * 把原版或其他模组放进隐藏 27 个主槽位的物品转移到体积背包。容量不足的部分掉在玩家脚边，
     * 不会留在看不见的位置。
     */
    private static void drainHiddenMainSlots(ServerPlayer player, PlayerBackpack backpack) {
        Inventory inventory = player.getInventory();
        boolean changed = false;
        for (int slot = 9; slot < 36; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack moved = stack.copy();
            inventory.setItem(slot, ItemStack.EMPTY);
            changed = true;
            int inserted = backpack.getInventory().insert(moved, false);
            int remainder = moved.getCount() - inserted;
            if (remainder > 0) {
                ItemStack leftover = moved.copy();
                leftover.setCount(remainder);
                dropStack(player, leftover);
            }
        }
        if (changed) {
            inventory.setChanged();
        }
    }

    /**
     * Pushes header changes to the owning client a few times per second.
     * 每秒数次把头部变化推送给对应客户端。
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        // In survival and creative alike, move anything vanilla or another mod placed into the
        // hidden main slots into the volume inventory. Spectators have no real inventory.
        // 生存和创造模式都如此：把原版或其他模组放进隐藏主槽的物品转移到体积背包。旁观者没有
        // 可用的主背包。
        if (!player.isSpectator()) {
            SleeveCapabilities.get(player).ifPresent(backpack -> drainHiddenMainSlots(player, backpack));
        }
        if (player.tickCount % 5 == 0) {
            BackpackNetwork.syncIfChanged(player);
        }

    }

    /**
     * Drops the per-player network cache on logout.
     * 登出时清理玩家网络缓存。
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        BackpackNetwork.forget(event.getEntity().getUUID());
    }

    /**
     * Sends header data after changing dimension.
     * 切换维度后发送头部数据。
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ContainerVolumeIntegration.ensureInventoryMenuViewport(player);
            BackpackNetwork.sync(player);
        }
    }

    /**
     * Inserts a stack into the volume inventory and drops any remainder at the player.
     * 把堆叠插入体积背包，放不下的部分掉落在玩家脚边。
     */
    public static void insertOrDrop(Player player, PlayerBackpack backpack, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        int inserted = backpack.getInventory().insert(stack, false);
        int remaining = stack.getCount() - inserted;
        if (remaining > 0) {
            ItemStack remainder = stack.copy();
            remainder.setCount(remaining);
            dropStack(player, remainder);
        }
    }

    /**
     * Spawns an item entity at the player's position.
     * 在玩家位置生成掉落物实体。
     */
    public static void dropStack(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5D, player.getZ(), stack.copy());
        entity.setDefaultPickUpDelay();
        entity.setDeltaMovement(player.getRandom().nextDouble() * 0.2D - 0.1D,
                0.2D,
                player.getRandom().nextDouble() * 0.2D - 0.1D);
        player.level().addFreshEntity(entity);
    }
}

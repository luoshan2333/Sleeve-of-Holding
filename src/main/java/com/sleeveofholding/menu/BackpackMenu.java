package com.sleeveofholding.menu;

import com.mojang.datafixers.util.Pair;
import com.sleeveofholding.capability.PlayerBackpack;
import com.sleeveofholding.capability.SleeveCapabilities;
import com.sleeveofholding.event.PlayerBackpackEvents;
import com.sleeveofholding.registry.ModMenus;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.recipebook.PlaceRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.world.SimpleMenuProvider;

/**
 * The custom player inventory menu. Armor, offhand, 2×2 crafting, hotbar and module slots
 * stay in their familiar roles; the 27 main-inventory slots are a window over the
 * volume-limited player inventory.
 * 自定义玩家背包菜单。盔甲、副手、2×2 合成、快捷栏和模块槽保持熟悉的职责；原来的 27 个
 * 主背包槽位改为体积背包窗口。
 *
 * <p>Layout is the single 199×166 base: a 23px left module panel and a 176×166 main window.
 * The menu is also a {@link RecipeBookMenu} so the screen can host the vanilla recipe book.
 * Recipe placement is routed through {@link #handlePlacement} and sources ingredients from
 * the hotbar and the volume inventory.</p>
 * <p>布局使用 199×166 单底板：左侧 23px 模块区加 176×166 主窗口。菜单同时是
 * {@link RecipeBookMenu}，供界面接入原版配方书。配方自动放置通过 {@link #handlePlacement}
 * 处理，从快捷栏和体积背包取材料。</p>
 */
public class BackpackMenu extends RecipeBookMenu<CraftingContainer> {
    public static final int RESULT_SLOT = 0;
    public static final int CRAFT_START = 1;
    public static final int CRAFT_END = 5;
    public static final int ARMOR_START = 5;
    public static final int ARMOR_END = 9;
    public static final int VOLUME_START = 9;
    public static final int VOLUME_END = 36;
    public static final int HOTBAR_START = 36;
    public static final int HOTBAR_END = 45;
    public static final int OFFHAND_SLOT = 45;
    public static final int MODULE_START = 46;
    public static final int VOLUME_ROWS = VOLUME_END - VOLUME_START;
    public static final int VOLUME_COLUMNS = 9;

    /** Main window X offset caused by the fixed 23px left module panel. */
    /** 固定 23px 左侧模块区导致的主窗口 X 偏移。 */
    public static final int MAIN_X_OFFSET = 23;
    public static final int BASE_WIDTH = 199;
    public static final int HEIGHT = 166;

    private static final int ARMOR_X = 31;
    private static final int OFFHAND_X = 100;
    private static final int CRAFT_X = 121;
    private static final int RESULT_X = 177;
    private static final int VOLUME_X = 31;
    private static final int VOLUME_Y = 84;
    private static final int HOTBAR_X = 31;
    private static final int HOTBAR_Y = 142;
    private static final int MODULE_X = 4;
    private static final int MODULE_Y = 4;
    private static final int MODULE_STEP = 20;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private static final ResourceLocation[] EMPTY_ARMOR_ICONS = {
            new ResourceLocation("item/empty_armor_slot_boots"),
            new ResourceLocation("item/empty_armor_slot_leggings"),
            new ResourceLocation("item/empty_armor_slot_chestplate"),
            new ResourceLocation("item/empty_armor_slot_helmet")
    };

    private static final ResourceLocation EMPTY_SHIELD_ICON = new ResourceLocation("item/empty_armor_slot_shield");

    private final Player player;
    private final PlayerBackpack backpack;
    private final CraftingContainer craftSlots;
    private final ResultContainer resultSlots;
    private final int activeModuleSlots;
    /** Fixed 27-row client display window. Unused on the server. */
    /** 客户端固定 27 行显示窗口；服务端不使用。 */
    private final NonNullList<ItemStack> clientVolumeWindow = NonNullList.withSize(27, ItemStack.EMPTY);
    private final List<VolumeWindowSlot> volumeWindowSlots = new ArrayList<>();
    /** First visible row of the 27-row volume window. Synced to the client via a data slot. */
    /** 27 行体积窗口的首个可见条目，通过数据槽同步到客户端。 */
    private int windowStart;
    /** Set when a recipe placement could not find all required source items. */
    /** 配方放置找不到全部来源物品时置位。 */
    private boolean placementFailed;

    public BackpackMenu(int containerId, Inventory playerInventory, Player player) {
        super(ModMenus.BACKPACK.get(), containerId);
        this.player = player;
        this.backpack = SleeveCapabilities.get(player).orElseThrow(
                () -> new IllegalStateException("Player backpack capability is not attached"));
        this.activeModuleSlots = backpack.getActiveModuleSlots();
        this.craftSlots = new TransientCraftingContainer(this, 2, 2);
        this.resultSlots = new ResultContainer();

        this.addSlot(new ResultSlot(player, this.craftSlots, this.resultSlots, 0, RESULT_X, 28));

        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 2; column++) {
                this.addSlot(new Slot(this.craftSlots, column + row * 2,
                        CRAFT_X + column * 18, 18 + row * 18));
            }
        }

        for (int index = 0; index < 4; index++) {
            final EquipmentSlot equipmentSlot = ARMOR_SLOTS[index];
            this.addSlot(new Slot(playerInventory, 39 - index, ARMOR_X, 8 + index * 18) {
                @Override
                public void setByPlayer(ItemStack stack) {
                    onEquipItem(player, equipmentSlot, stack, this.getItem());
                    super.setByPlayer(stack);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.canEquip(equipmentSlot, player);
                }

                @Override
                public boolean mayPickup(Player pickingPlayer) {
                    ItemStack current = this.getItem();
                    return !current.isEmpty() && !pickingPlayer.isCreative()
                            && net.minecraft.world.item.enchantment.EnchantmentHelper.hasBindingCurse(current)
                            ? false : super.mayPickup(pickingPlayer);
                }

                @Override
                public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                    return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ARMOR_ICONS[equipmentSlot.getIndex()]);
                }
            });
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                VolumeWindowSlot volumeSlot = new VolumeWindowSlot(player, backpack, this.clientVolumeWindow,
                        row * 9 + column, 0, VOLUME_X + column * 18, VOLUME_Y + row * 18);
                this.volumeWindowSlots.add(volumeSlot);
                this.addSlot(volumeSlot);
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, HOTBAR_X + column * 18, HOTBAR_Y));
        }

        this.addSlot(new Slot(playerInventory, 40, OFFHAND_X, 62) {
            @Override
            public void setByPlayer(ItemStack stack) {
                onEquipItem(player, EquipmentSlot.OFFHAND, stack, this.getItem());
                super.setByPlayer(stack);
            }

            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_SHIELD_ICON);
            }
        });

        for (int module = 0; module < activeModuleSlots; module++) {
            this.addSlot(new ModuleSlot(player, backpack, module, MODULE_X, MODULE_Y + module * MODULE_STEP));
        }

        // Data slot 0 carries the first visible row to the screen for scrollbar rendering.
        // 数据槽 0 把首个可见条目传给界面，供滚动条绘制。
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return windowStart;
            }

            @Override
            public void set(int value) {
                setWindowStartLocal(value);
            }
        });
    }

    /**
     * Opens the custom backpack menu on the server, replacing any current container.
     * 在服务端打开自定义背包菜单，并替换当前容器。
     */
    public static void openFor(ServerPlayer player) {
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) -> new BackpackMenu(containerId, inventory, menuPlayer),
                Component.translatable("container.sleeveofholding.backpack")), buffer -> {
        });
    }

    public PlayerBackpack getBackpack() {
        return backpack;
    }

    public int getActiveModuleSlots() {
        return activeModuleSlots;
    }

    /**
     * Overall width of the screen.
     * 界面总宽度。
     */
    public int getImageWidth() {
        return BASE_WIDTH;
    }

    /**
     * X coordinate of a module slot's item position relative to the screen's top-left corner.
     * 模块槽物品位置相对界面左上角的 X 坐标。
     */
    public static int moduleSlotX(int module) {
        return MODULE_X;
    }

    /**
     * Y coordinate of a module slot's item position relative to the screen's top-left corner.
     * 模块槽物品位置相对界面左上角的 Y 坐标。
     */
    public static int moduleSlotY(int module) {
        return MODULE_Y + module * MODULE_STEP;
    }

    /**
     * First visible volume row. The value is server-authoritative and mirrored through
     * data slot 0 for the scrollbar.
     * 首个可见体积条目。该值以服务端为准，并通过数据槽 0 镜像给滚动条。
     */
    public int getWindowStart() {
        return windowStart;
    }

    /**
     * Applies a scrollbar request on the server, clamped to the current row count.
     * 在服务端应用滚动条请求，并按当前条目数限制范围。
     */
    public void applyWindowStart(int requestedStart) {
        if (player.level().isClientSide) {
            return;
        }
        setWindowStartLocal(Math.max(0, Math.min(requestedStart, getMaxWindowStart())));
    }

    /**
     * Highest valid first-row index for the current inventory content.
     * 当前内容允许的最大首行索引。
     */
    public int getMaxWindowStart() {
        return Math.max(0, backpack.getInventory().size() - VOLUME_ROWS);
    }

    private void setWindowStartLocal(int value) {
        int clamped = Math.max(0, value);
        this.windowStart = clamped;
        for (VolumeWindowSlot slot : this.volumeWindowSlots) {
            slot.setWindowStart(clamped);
        }
    }

    @Override
    public void broadcastChanges() {
        // Rows can disappear while the player is scrolled near the bottom. Re-clamp before
        // vanilla sends slot and data-slot updates. 玩家在底部附近滚动时条目可能消失，先重新
        // 限制范围，再由原版发送槽位和数据槽更新。
        if (!player.level().isClientSide) {
            setWindowStartLocal(Math.min(windowStart, getMaxWindowStart()));
        }
        super.broadcastChanges();
    }

    @Override
    public void slotsChanged(Container container) {
        updateCraftingResult();
    }

    /**
     * Recomputes the 2×2 crafting result. Equivalent to the vanilla
     * {@code CraftingMenu.slotChangedCraftingGrid}, which is package-private to vanilla.
     * 重新计算 2×2 合成结果。逻辑等同于原版包内可见的
     * {@code CraftingMenu.slotChangedCraftingGrid}。
     */
    private void updateCraftingResult() {
        Level level = this.player.level();
        if (level.isClientSide) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) this.player;
        ItemStack result = ItemStack.EMPTY;
        Optional<CraftingRecipe> optional = level.getServer().getRecipeManager()
                .getRecipeFor(RecipeType.CRAFTING, this.craftSlots, level);
        if (optional.isPresent()) {
            CraftingRecipe recipe = optional.get();
            if (this.resultSlots.setRecipeUsed(level, serverPlayer, recipe)) {
                ItemStack assembled = recipe.assemble(this.craftSlots, level.registryAccess());
                if (assembled.isItemEnabled(level.enabledFeatures())) {
                    result = assembled;
                }
            }
        }
        this.resultSlots.setItem(0, result);
        this.setRemoteSlot(0, result);
        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(
                this.containerId, this.incrementStateId(), 0, result));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultSlots.clearContent();
        if (!player.level().isClientSide) {
            this.clearContainer(player, this.craftSlots);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }

    /**
     * Shift-click handling. Volume insertion goes through {@link PlayerBackpack#getInventory()}
     * so capacity limits are enforced. Modules are intentionally not shift-clicked yet to
     * avoid bypassing the removal guard.
     * Shift 点击处理。放入体积背包统一走 {@link PlayerBackpack#getInventory()}，确保容量限制
     * 生效。模块暂不支持 Shift 点击，避免绕过移除保护。
     */
    @Override
    public ItemStack quickMoveStack(Player movingPlayer, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        EquipmentSlot equipmentSlot = Mob.getEquipmentSlotForItem(stack);

        if (index == RESULT_SLOT) {
            if (!insertIntoBackpack(stack)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, original);
        } else if (index >= MODULE_START) {
            return ItemStack.EMPTY;
        } else if (index >= CRAFT_START && index < CRAFT_END) {
            if (!insertIntoBackpack(stack)) {
                return ItemStack.EMPTY;
            }
        } else if (index >= ARMOR_START && index < ARMOR_END) {
            if (!insertIntoBackpack(stack)) {
                return ItemStack.EMPTY;
            }
        } else if (equipmentSlot.getType() == EquipmentSlot.Type.ARMOR
                && !this.slots.get(8 - equipmentSlot.getIndex()).hasItem()) {
            int armorIndex = 8 - equipmentSlot.getIndex();
            if (!this.moveItemStackTo(stack, armorIndex, armorIndex + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (equipmentSlot == EquipmentSlot.OFFHAND && !this.slots.get(OFFHAND_SLOT).hasItem()) {
            if (!this.moveItemStackTo(stack, OFFHAND_SLOT, OFFHAND_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index >= VOLUME_START && index < VOLUME_END) {
            if (!this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index >= HOTBAR_START && index < HOTBAR_END) {
            if (!insertIntoVolume(stack)) {
                return ItemStack.EMPTY;
            }
        } else if (!insertIntoBackpack(stack)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(movingPlayer, stack);
        if (index == RESULT_SLOT) {
            movingPlayer.drop(stack, false);
        }
        return original;
    }

    /**
     * Inserts into the volume inventory first, then into the hotbar with vanilla stacking.
     * 先插入体积背包，再用原版堆叠规则放入快捷栏。
     */
    private boolean insertIntoBackpack(ItemStack stack) {
        int inserted = backpack.getInventory().insert(stack, false);
        if (inserted > 0) {
            stack.shrink(inserted);
        }
        boolean moved = inserted > 0;
        if (!stack.isEmpty()) {
            moved |= this.moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false);
        }
        return moved;
    }

    /**
     * Inserts into the volume inventory only.
     * 只插入体积背包。
     */
    private boolean insertIntoVolume(ItemStack stack) {
        int inserted = backpack.getInventory().insert(stack, false);
        if (inserted <= 0) {
            return false;
        }
        stack.shrink(inserted);
        return true;
    }

    // ------------------------------------------------------------------ recipe book

    @Override
    public void fillCraftSlotsStackedContents(StackedContents contents) {
        this.craftSlots.fillStackedContents(contents);
        if (this.player.level().isClientSide) {
            for (ItemStack stack : this.clientVolumeWindow) {
                contents.accountSimpleStack(stack);
            }
        } else {
            for (ItemStack stack : this.backpack.getInventory().getStacks()) {
                contents.accountSimpleStack(stack);
            }
        }
    }

    @Override
    public void clearCraftingContent() {
        this.resultSlots.clearContent();
        this.craftSlots.clearContent();
    }

    @Override
    public boolean recipeMatches(Recipe<? super CraftingContainer> recipe) {
        return recipe.matches(this.craftSlots, this.player.level());
    }

    @Override
    public int getResultSlotIndex() {
        return RESULT_SLOT;
    }

    @Override
    public int getGridWidth() {
        return 2;
    }

    @Override
    public int getGridHeight() {
        return 2;
    }

    @Override
    public int getSize() {
        return 5;
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }

    @Override
    public boolean shouldMoveToInventory(int index) {
        return index != this.getResultSlotIndex();
    }

    /**
     * Handles a recipe-book placement request on the server. Ingredients are gathered from
     * the hotbar, offhand/armor and the full volume inventory; the result grid is returned to
     * the player's backpack or hotbar before replacement.
     * 在服务端处理配方书自动放置。材料从快捷栏、副手/护甲和完整体积背包中收集；替换前先
     * 把合成格里的物品退回背包或快捷栏。
     */
    @Override
    public void handlePlacement(boolean maxStack, Recipe<?> recipe, ServerPlayer serverPlayer) {
        if (!(recipe instanceof CraftingRecipe)) {
            serverPlayer.connection.send(new ClientboundPlaceGhostRecipePacket(this.containerId, recipe));
            return;
        }

        returnCraftingGridToBackpack();

        StackedContents contents = new StackedContents();
        accountAvailableItems(contents);
        if (!contents.canCraft(recipe, null)) {
            serverPlayer.connection.send(new ClientboundPlaceGhostRecipePacket(this.containerId, recipe));
            return;
        }

        int amount = maxStack ? contents.getBiggestCraftableStack(recipe, null) : 1;
        if (amount <= 0) {
            return;
        }
        IntList ingredientIds = new IntArrayList();
        if (!contents.canCraft(recipe, ingredientIds, amount)) {
            return;
        }
        int stackSize = amount;
        for (int ingredientId : ingredientIds) {
            stackSize = Math.min(stackSize, StackedContents.fromStackingIndex(ingredientId).getMaxStackSize());
        }
        if (!contents.canCraft(recipe, ingredientIds, stackSize)) {
            return;
        }

        this.placementFailed = false;
        new GridPlacer().placeRecipe(getGridWidth(), getGridHeight(), getResultSlotIndex(), recipe,
                ingredientIds.iterator(), stackSize);
        if (this.placementFailed) {
            returnCraftingGridToBackpack();
        }
    }

    /**
     * Accounts every ingredient source visible to recipe placement.
     * 统计配方放置可用的所有材料来源。
     */
    private void accountAvailableItems(StackedContents contents) {
        Inventory inventory = this.player.getInventory();
        for (int index = 0; index < 9; index++) {
            contents.accountSimpleStack(inventory.getItem(index));
        }
        for (int index = 36; index < 41; index++) {
            contents.accountSimpleStack(inventory.getItem(index));
        }
        for (ItemStack stack : this.backpack.getInventory().getStacks()) {
            contents.accountSimpleStack(stack);
        }
    }

    /**
     * Moves all items in the 2×2 grid back to the backpack/hotbar (or drops the remainder).
     * 把 2×2 合成格中的物品退回背包/快捷栏，放不下的掉落在玩家脚边。
     */
    private void returnCraftingGridToBackpack() {
        for (int index = CRAFT_START; index < CRAFT_END; index++) {
            Slot slot = this.slots.get(index);
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty()) {
                ItemStack copy = stack.copy();
                slot.set(ItemStack.EMPTY);
                returnStack(copy);
            }
        }
        this.clearCraftingContent();
    }

    /**
     * Returns one stack to the volume backpack, then the hotbar, then drops the remainder.
     * 把一组物品退回到体积背包、再试快捷栏，剩余掉落。
     */
    private void returnStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        int inserted = this.backpack.getInventory().insert(stack, false);
        stack.shrink(inserted);
        Inventory inventory = this.player.getInventory();
        if (!stack.isEmpty()) {
            for (int index = 0; index < 9 && !stack.isEmpty(); index++) {
                ItemStack existing = inventory.getItem(index);
                if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, stack)) {
                    int space = existing.getMaxStackSize() - existing.getCount();
                    if (space > 0) {
                        int moved = Math.min(space, stack.getCount());
                        existing.grow(moved);
                        stack.shrink(moved);
                    }
                }
            }
        }
        if (!stack.isEmpty()) {
            for (int index = 0; index < 9 && !stack.isEmpty(); index++) {
                if (inventory.getItem(index).isEmpty()) {
                    inventory.setItem(index, stack.copy());
                    stack.setCount(0);
                }
            }
        }
        if (!stack.isEmpty()) {
            PlayerBackpackEvents.dropStack(this.player, stack);
        }
        inventory.setChanged();
    }

    /**
     * Picks one matching item from the hotbar, volume inventory, offhand or armor.
     * 从快捷栏、体积背包、副手或护甲中取出一个匹配物品。
     */
    private ItemStack takeOne(ItemStack template) {
        Inventory inventory = this.player.getInventory();
        for (int index = 0; index < 9; index++) {
            if (matchesIngredient(inventory.getItem(index), template)) {
                return removeOne(inventory, index);
            }
        }
        for (int index = 0; index < this.backpack.getInventory().size(); index++) {
            ItemStack stack = this.backpack.getInventory().getStack(index);
            if (matchesIngredient(stack, template)) {
                return this.backpack.getInventory().extract(index, 1, false);
            }
        }
        if (matchesIngredient(inventory.getItem(40), template)) {
            return removeOne(inventory, 40);
        }
        for (int index = 36; index < 40; index++) {
            if (matchesIngredient(inventory.getItem(index), template)) {
                return removeOne(inventory, index);
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean matchesIngredient(ItemStack stack, ItemStack template) {
        return !stack.isEmpty()
                && ItemStack.isSameItemSameTags(stack, template)
                && !stack.isDamaged()
                && !stack.isEnchanted()
                && !stack.hasCustomHoverName();
    }

    private static ItemStack removeOne(Inventory inventory, int index) {
        ItemStack stack = inventory.getItem(index);
        ItemStack taken = stack.copyWithCount(1);
        inventory.removeItem(index, 1);
        inventory.setChanged();
        return taken;
    }

    /**
     * Moves one matching item into a crafting grid slot.
     * 把一个匹配物品放入合成格槽位。
     */
    private boolean moveOneIntoCraftingSlot(Slot target, ItemStack template) {
        ItemStack taken = takeOne(template);
        if (taken.isEmpty()) {
            return false;
        }
        ItemStack current = target.getItem();
        if (current.isEmpty()) {
            target.set(taken);
            return true;
        }
        if (ItemStack.isSameItemSameTags(current, taken) && current.getCount() < current.getMaxStackSize()) {
            target.set(current.copyWithCount(current.getCount() + 1));
            return true;
        }
        returnStack(taken);
        return false;
    }

    /**
     * Grid position helper that mirrors the vanilla {@link PlaceRecipe} default placement.
     * 网格位置辅助器，复用原版 {@link PlaceRecipe} 的默认摆位逻辑。
     */
    private final class GridPlacer implements PlaceRecipe<Integer> {
        @Override
        public void addItemToSlot(Iterator<Integer> ingredients, int slotIndex, int amount, int gridWidth,
                int maxStackSize) {
            ItemStack template = StackedContents.fromStackingIndex(ingredients.next());
            if (template.isEmpty()) {
                return;
            }
            Slot target = BackpackMenu.this.slots.get(slotIndex);
            for (int count = 0; count < amount; count++) {
                if (!moveOneIntoCraftingSlot(target, template)) {
                    BackpackMenu.this.placementFailed = true;
                    return;
                }
            }
        }
    }

    /**
     * Vanilla armor equip callback, copied because the original helper is package-private.
     * 原版装备回调；原辅助方法为包内可见，因此在这里复制了一份。
     */
    private static void onEquipItem(Player player, EquipmentSlot slot, ItemStack newStack, ItemStack oldStack) {
        Equipable equipable = Equipable.get(newStack);
        if (equipable != null) {
            player.onEquipItem(slot, oldStack, newStack);
        }
    }
}

package com.sleeveofholding.capability;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Capability provider stored on each player entity.
 * 附加在每个玩家实体上的能力提供者。
 */
public final class PlayerBackpackProvider implements ICapabilitySerializable<CompoundTag> {
    private final PlayerBackpack backpack = new PlayerBackpack();
    private final LazyOptional<PlayerBackpack> optional = LazyOptional.of(() -> backpack);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        return capability == SleeveCapabilities.PLAYER_BACKPACK ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return backpack.save();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        backpack.load(nbt);
    }

    /**
     * Invalidates the lazy optional when the player is cloned or removed.
     * 玩家被复制或移除时使懒加载 Optional 失效。
     */
    public void invalidate() {
        optional.invalidate();
    }

    /**
     * Direct access for server-side event code.
     * 供服务端事件代码直接访问。
     */
    public PlayerBackpack backpack() {
        return backpack;
    }
}

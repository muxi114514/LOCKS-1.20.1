package com.max.lock.common.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** A capability that is saved with its owner. Forge only saves providers that implement ICapabilitySerializable. */
public class SerializableCapProvider<C, T extends Tag> implements ICapabilitySerializable<T> {
    private final Capability<C> cap;
    private final LazyOptional<C> instance;
    private final Supplier<T> writer;
    private final Consumer<T> reader;

    public SerializableCapProvider(Capability<C> cap, C instance, Supplier<T> writer, Consumer<T> reader) {
        this.cap = cap;
        this.instance = LazyOptional.of(() -> instance);
        this.writer = writer;
        this.reader = reader;
    }

    @NotNull
    @Override
    public <U> LazyOptional<U> getCapability(@NotNull Capability<U> capability, @Nullable Direction side) {
        return cap.orEmpty(capability, instance);
    }

    @Override
    public T serializeNBT() {
        return writer.get();
    }

    @Override
    public void deserializeNBT(T nbt) {
        reader.accept(nbt);
    }
}

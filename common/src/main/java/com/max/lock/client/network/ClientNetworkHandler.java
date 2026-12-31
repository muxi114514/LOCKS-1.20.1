package com.max.lock.client.network;

import com.max.lock.client.gui.LockPickingScreen;
import com.max.lock.common.capability.ILockableHandler;
import com.max.lock.common.capability.ILockableStorage;
import com.max.lock.common.capability.LockCapabilityAccess;
import com.max.lock.common.capability.LockableHandler;
import com.max.lock.common.menu.LockPickingMenu;
import com.max.lock.common.network.LockNetwork;
import com.max.lock.common.util.Lockable;
import dev.architectury.networking.NetworkManager;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;

/** Receivers for the server -> client packets. Client only. */
public final class ClientNetworkHandler {
    private ClientNetworkHandler() {
    }

    public static void registerReceivers() {
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, LockNetwork.ADD_LOCKABLE, ClientNetworkHandler::handleAddLockable);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, LockNetwork.ADD_LOCKABLE_CHUNK, ClientNetworkHandler::handleAddLockableToChunk);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, LockNetwork.REMOVE_LOCKABLE, ClientNetworkHandler::handleRemoveLockable);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, LockNetwork.UPDATE_LOCKABLE, ClientNetworkHandler::handleUpdateLockable);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, LockNetwork.TRY_PIN_RESULT, ClientNetworkHandler::handleTryPinResult);
    }

    private static void handleAddLockable(FriendlyByteBuf buf, NetworkManager.PacketContext ctx) {
        Lockable lkb = Lockable.fromBuf(buf);
        ctx.queue(() -> {
            ILockableHandler handler = LockCapabilityAccess.getHandler(Minecraft.getInstance().level);
            if (handler != null)
                handler.add(lkb);
        });
    }

    private static void handleAddLockableToChunk(FriendlyByteBuf buf, NetworkManager.PacketContext ctx) {
        Lockable lkb = Lockable.fromBuf(buf);
        int x = buf.readInt();
        int z = buf.readInt();
        ctx.queue(() -> {
            Level world = Minecraft.getInstance().level;
            if (world == null)
                return;
            ILockableHandler handler = LockCapabilityAccess.getHandler(world);
            if (handler == null)
                return;
            ILockableStorage storage = LockCapabilityAccess.getStorage(world.getChunk(x, z));
            if (storage == null)
                return;

            Int2ObjectMap<Lockable> loaded = handler.getLoaded();
            Lockable existing = loaded.get(lkb.id);
            if (existing == null) {
                existing = lkb;
                if (handler instanceof LockableHandler lh) {
                    lkb.addListener(lh);
                }
                loaded.put(lkb.id, lkb);
            }
            storage.add(existing);
        });
    }

    private static void handleRemoveLockable(FriendlyByteBuf buf, NetworkManager.PacketContext ctx) {
        int id = buf.readInt();
        ctx.queue(() -> {
            ILockableHandler handler = LockCapabilityAccess.getHandler(Minecraft.getInstance().level);
            if (handler != null)
                handler.remove(id);
        });
    }

    private static void handleUpdateLockable(FriendlyByteBuf buf, NetworkManager.PacketContext ctx) {
        int id = buf.readInt();
        boolean locked = buf.readBoolean();
        ctx.queue(() -> {
            ILockableHandler handler = LockCapabilityAccess.getHandler(Minecraft.getInstance().level);
            if (handler == null)
                return;
            Lockable lkb = handler.getLoaded().get(id);
            if (lkb != null)
                lkb.lock.setLocked(locked);
        });
    }

    private static void handleTryPinResult(FriendlyByteBuf buf, NetworkManager.PacketContext ctx) {
        boolean correct = buf.readBoolean();
        int resetCount = buf.readVarInt();
        ctx.queue(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null)
                return;
            if (mc.player.containerMenu instanceof LockPickingMenu menu)
                menu.handlePin(correct, resetCount);
            if (mc.screen instanceof LockPickingScreen screen)
                screen.handlePin(correct, resetCount);
        });
    }
}

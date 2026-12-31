package com.max.lock.common.network;

import com.max.lock.common.util.Lockable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;




public class UpdateLockablePacket {
    private UpdateLockablePacket() {
    }

    public static void send(ServerPlayer player, Lockable lkb) {
        FriendlyByteBuf buf = LockNetwork.createBuf();
        buf.writeInt(lkb.id);
        buf.writeBoolean(lkb.lock.isLocked());
        LockNetwork.sendToPlayer(player, LockNetwork.UPDATE_LOCKABLE, buf);
    }
}

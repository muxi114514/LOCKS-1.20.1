package com.max.lock.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;




public class RemoveLockablePacket {
    private RemoveLockablePacket() {
    }

    public static void send(ServerPlayer player, int id) {
        FriendlyByteBuf buf = LockNetwork.createBuf();
        buf.writeInt(id);
        LockNetwork.sendToPlayer(player, LockNetwork.REMOVE_LOCKABLE, buf);
    }
}

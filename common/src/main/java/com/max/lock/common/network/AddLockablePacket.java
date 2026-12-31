package com.max.lock.common.network;

import com.max.lock.common.util.Lockable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;




public class AddLockablePacket {
    private AddLockablePacket() {
    }

    
    public static void send(ServerPlayer player, Lockable lkb) {
        FriendlyByteBuf buf = LockNetwork.createBuf();
        Lockable.toBuf(buf, lkb);
        LockNetwork.sendToPlayer(player, LockNetwork.ADD_LOCKABLE, buf);
    }
}

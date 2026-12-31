package com.max.lock.common.network;

import com.max.lock.common.util.Lockable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;




public class AddLockableToChunkPacket {
    private AddLockableToChunkPacket() {
    }

    
    public static void send(ServerPlayer player, Lockable lkb, int chunkX, int chunkZ) {
        FriendlyByteBuf buf = LockNetwork.createBuf();
        Lockable.toBuf(buf, lkb);
        buf.writeInt(chunkX);
        buf.writeInt(chunkZ);
        LockNetwork.sendToPlayer(player, LockNetwork.ADD_LOCKABLE_CHUNK, buf);
    }
}

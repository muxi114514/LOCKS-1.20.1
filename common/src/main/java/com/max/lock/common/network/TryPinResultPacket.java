package com.max.lock.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;




public class TryPinResultPacket {
    private TryPinResultPacket() {
    }

    public static void send(ServerPlayer player, boolean correct, int resetCount) {
        FriendlyByteBuf buf = LockNetwork.createBuf();
        buf.writeBoolean(correct);
        buf.writeVarInt(resetCount);
        LockNetwork.sendToPlayer(player, LockNetwork.TRY_PIN_RESULT, buf);
    }
}

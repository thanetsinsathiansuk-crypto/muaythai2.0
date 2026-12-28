package com.muayfight;

import com.muayfight.client.FightAnimator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MuayFight.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Attack() {}

    public record Play(int entityId, int anim) {}

    static void register() {
        CHANNEL.registerMessage(0, Attack.class,
                (msg, buf) -> {},
                buf -> new Attack(),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer player = ctx.get().getSender();
                        if (player != null) ServerCombat.request(player);
                    });
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Play.class,
                (msg, buf) -> {
                    buf.writeVarInt(msg.entityId());
                    buf.writeVarInt(msg.anim());
                },
                buf -> new Play(buf.readVarInt(), buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> FightAnimator.play(msg.entityId(), Anim.values()[msg.anim()])));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendAttack() {
        CHANNEL.sendToServer(new Attack());
    }

    public static void sendAnim(ServerPlayer player, Anim anim) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new Play(player.getId(), anim.ordinal()));
    }
}

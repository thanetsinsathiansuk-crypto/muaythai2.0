package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.muayfight.FightItem;
import com.muayfight.MuayFight;
import com.muayfight.Network;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean attackHeld;
    private static final Set<UUID> PUSHED = new HashSet<>();

    private static boolean stunned() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.hasEffect(MuayFight.STUN.get());
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean fighting = event.isAttack() && player.getMainHandItem().getItem() instanceof FightItem;
        if (!fighting && !stunned()) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (fighting && !stunned() && !attackHeld) {
            attackHeld = true;
            Network.sendAttack();
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.START) {
            if (stunned()) {
                KeyMapping.releaseAll();
                if (mc.screen instanceof AbstractContainerScreen<?>) mc.player.closeContainer();
            }
            return;
        }
        if (!mc.options.keyAttack.isDown()) attackHeld = false;
        if (!mc.isPaused()) {
            FightAnimator.tick();
            SonicBoom.tick();
        }
    }

    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (!event.getEntity().hasEffect(MuayFight.STUN.get())) return;
        Input in = event.getInput();
        in.forwardImpulse = 0;
        in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = false;
        in.jumping = false;
        in.shiftKeyDown = false;
    }

    /** ไม่ให้จอซูมตอนเดินช้าลง */
    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        Player p = event.getPlayer();
        if (FightAnimator.isAttacking(p) || p.hasEffect(MuayFight.STUN.get())) event.setNewFovModifier(1.0F);
    }

    /** หมุนตัว / เอนตัว ทั้งโมเดล */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        FightAnimator.Sample s = FightAnimator.sample(player, event.getPartialTick());
        if (s == null) return;
        float[] p = s.pose();
        float w = s.weight();
        float bodyYaw = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        PUSHED.add(player.getUUID());
        pose.mulPose(Axis.YP.rotationDegrees(-bodyYaw - p[Poses.YAW] * w));
        pose.translate(0, 0.75 - p[Poses.DOWN] * w, p[Poses.FWD] * w);
        pose.mulPose(Axis.XP.rotationDegrees(p[Poses.PITCH] * w));
        pose.mulPose(Axis.ZP.rotationDegrees(p[Poses.ROLL] * w));
        pose.translate(0, -0.75, 0);
        pose.mulPose(Axis.YP.rotationDegrees(bodyYaw));
    }

    @SubscribeEvent
    public static void onRenderPost(RenderPlayerEvent.Post event) {
        if (PUSHED.remove(event.getEntity().getUUID())) event.getPoseStack().popPose();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        FightAnimator.clear();
        SonicBoom.clear();
        PUSHED.clear();
    }
}

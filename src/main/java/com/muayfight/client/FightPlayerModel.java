package com.muayfight.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

/** โมเดลผู้เล่นที่ทับท่าทางด้วยคีย์เฟรมของมอด */
public class FightPlayerModel extends PlayerModel<AbstractClientPlayer> {
    public FightPlayerModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // ค่าที่ vanilla ไม่รีเซ็ตเอง
        rightLeg.x = -1.9F;
        leftLeg.x = 1.9F;
        rightLeg.zRot = 0;
        leftLeg.zRot = 0;
        body.zRot = 0;
        super.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        FightAnimator.Sample s = FightAnimator.sample(player, ageInTicks - player.tickCount);
        if (s == null) return;
        float[] p = s.pose();
        float w = s.weight();

        head.yRot += p[Poses.HY] * Mth.DEG_TO_RAD * w;
        mix(body, p, Poses.BX, w);
        mix(rightArm, p, Poses.RAX, w);
        mix(leftArm, p, Poses.LAX, w);
        mix(rightLeg, p, Poses.RLX, w);
        mix(leftLeg, p, Poses.LLX, w);

        // ย้ายจุดหมุนแขนและขาให้ติดกับลำตัวที่บิด/เอียง
        float yaw = body.yRot;
        rightArm.x = -Mth.cos(yaw) * 5;
        rightArm.z = Mth.sin(yaw) * 5;
        leftArm.x = Mth.cos(yaw) * 5;
        leftArm.z = -Mth.sin(yaw) * 5;
        float bendZ = Mth.sin(body.xRot) * 12 * w;
        float bendX = -Mth.sin(body.zRot) * 12;
        rightLeg.z += bendZ;
        leftLeg.z += bendZ;
        rightLeg.x += bendX;
        leftLeg.x += bendX;

        hat.copyFrom(head);
        jacket.copyFrom(body);
        rightSleeve.copyFrom(rightArm);
        leftSleeve.copyFrom(leftArm);
        rightPants.copyFrom(rightLeg);
        leftPants.copyFrom(leftLeg);
    }

    private static void mix(ModelPart part, float[] p, int i, float w) {
        part.xRot = Mth.lerp(w, part.xRot, p[i] * Mth.DEG_TO_RAD);
        part.yRot = Mth.lerp(w, part.yRot, p[i + 1] * Mth.DEG_TO_RAD);
        part.zRot = Mth.lerp(w, part.zRot, p[i + 2] * Mth.DEG_TO_RAD);
    }
}

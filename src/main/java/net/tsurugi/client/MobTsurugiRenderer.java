package net.tsurugi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.tsurugi.TsurugiMod;

/** One renderer for the three humanoid mobs: skin, optional Tsurugi armour layer, size, rifle pose. */
public class MobTsurugiRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;
    private final float size;
    private final boolean rifle;

    /** armour: 0 none, 1 red, 2 yellow. */
    public MobTsurugiRenderer(EntityRendererProvider.Context ctx, String tex, float size, int armour, boolean rifle) {
        super(ctx, new JodanModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE), armour > 0), 0.5F);
        this.texture = ResourceLocation.fromNamespaceAndPath(TsurugiMod.MOD_ID, "textures/entity/"+tex+".png");
        this.size = size;
        this.rifle = rifle;
        if (armour > 0) {
            addLayer(new MobArmorLayer<>(this, ctx.getModelSet(), armour == 2));
            addLayer(new MobBoosterLayer<>(this, ctx.bakeLayer(BoosterLayer.MOB_LAYER), ResourceLocation.fromNamespaceAndPath(TsurugiMod.MOD_ID, "textures/entity/booster"+(armour == 2 ? "_shinkai" : "")+".png")));
        }
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return texture;
    }

    @Override
    protected void scale(T mob, PoseStack ps, float partial) {
        ps.scale(size, size, size);
    }

    @Override
    public void render(T mob, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        model.rightArmPose = rifle && mob.isAggressive() ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.EMPTY;
        super.render(mob, yaw, partial, ps, buffers, light);
    }

    /** Fliers hold their sword up in jodan (high guard) and trail their legs. */
    private static class JodanModel<M extends Mob> extends HumanoidModel<M> {
        private final boolean jodan;

        JodanModel(net.minecraft.client.model.geom.ModelPart root, boolean jodan) {
            super(root);
            this.jodan = jodan;
        }

        @Override
        public void setupAnim(M mob, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch) {
            super.setupAnim(mob, limbSwing, limbSwingAmount, age, yaw, pitch);
            if (!jodan) return;
            rightArm.xRot = -2.2F;
            rightArm.yRot = -0.05F;
            rightArm.zRot = 0.0F;
            leftArm.xRot = -2.1F;
            leftArm.yRot = 0.45F;
            leftArm.zRot = 0.0F;
            rightLeg.xRot = 0.35F;
            rightLeg.yRot = 0.0F;
            leftLeg.xRot = 0.15F;
            leftLeg.yRot = 0.0F;
        }
    }
}

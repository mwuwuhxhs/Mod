package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public final class CosmeticRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            "visualcosmetics", "textures/cosmetics.png");
    private static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("visualcosmetics", "cosmetics"), "main");

    private final CosmeticModel wingsModel;
    private final CosmeticModel capeModel;
    private final CosmeticModel headwearModel;

    public static void register() {
        ModelLayerRegistry.registerModelLayer(MODEL_LAYER, CosmeticRenderLayer::createLayer);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?>) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                        (RenderLayerParent<AvatarRenderState, PlayerModel>) renderer;
                var modelSet = context.getModelSet();
                helper.register(new CosmeticRenderLayer(parent,
                        modelSet.bakeLayer(MODEL_LAYER),
                        modelSet.bakeLayer(MODEL_LAYER),
                        modelSet.bakeLayer(MODEL_LAYER)));
            }
        });
    }

    private CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent,
                                ModelPart wingsRoot, ModelPart capeRoot, ModelPart headwearRoot) {
        super(parent);
        wingsModel = new CosmeticModel(wingsRoot, Part.WINGS);
        capeModel = new CosmeticModel(capeRoot, Part.CAPE);
        headwearModel = new CosmeticModel(headwearRoot, Part.HEADWEAR);
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition wings = root.addOrReplaceChild("wings", CubeListBuilder.create(), PartPose.ZERO);
        wings.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(36, 0).addBox(0, -2, 0, 8, 11, 1),
                PartPose.offset(3, -4, 2));
        wings.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(36, 0).addBox(-8, -2, 0, 8, 11, 1),
                PartPose.offset(-3, -4, 2));

        PartDefinition cape = root.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.ZERO);
        cape.addOrReplaceChild("cloth", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5, -5, 3.2F, 10, 16, 1),
                PartPose.ZERO);

        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        // Wide, shallow brim with a stepped 3D conical crown. All pieces sit in head-local space.
        hat.addOrReplaceChild("brim", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-8, -8.7F, -8, 16, 1, 16),
                PartPose.ZERO);
        hat.addOrReplaceChild("crown_lower", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-5, -10.0F, -5, 10, 2, 10),
                PartPose.ZERO);
        hat.addOrReplaceChild("crown_mid", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-3.5F, -11.5F, -3.5F, 7, 2, 7),
                PartPose.ZERO);
        hat.addOrReplaceChild("crown_top", CubeListBuilder.create()
                .texOffs(48, 0).addBox(-1.5F, -12.7F, -1.5F, 3, 2, 3),
                PartPose.ZERO);

        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);
        crown.addOrReplaceChild("gold_band", CubeListBuilder.create()
                .texOffs(48, 20).addBox(-4.5F, -9, -4.5F, 9, 2, 9),
                PartPose.ZERO);
        crown.addOrReplaceChild("front_jewel_mount", CubeListBuilder.create()
                .texOffs(48, 32).addBox(-1, -11, -4.6F, 2, 2, 1),
                PartPose.ZERO);
        crown.addOrReplaceChild("front_point", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-1, -13, -1, 2, 4, 2),
                PartPose.ZERO);
        crown.addOrReplaceChild("left_point", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-4, -11, -1, 2, 2, 2),
                PartPose.ZERO);
        crown.addOrReplaceChild("right_point", CubeListBuilder.create()
                .texOffs(56, 20).addBox(2, -11, -1, 2, 2, 2),
                PartPose.ZERO);
        crown.addOrReplaceChild("back_point", CubeListBuilder.create()
                .texOffs(56, 20).addBox(-1, -11, 2, 2, 2, 2),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId()
                || state.isInvisible || state.isSpectator) return;

        if (CosmeticSelection.wings != CosmeticSelection.Wings.NONE) {
            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            renderColoredCutoutModel(wingsModel, TEXTURE, poseStack, collector, light, state,
                    CosmeticSelection.wings == CosmeticSelection.Wings.BLACK ? 0xFF17171D : 0xFFF4F7FF, 0);
            poseStack.popPose();
        }

        if (CosmeticSelection.cape != CosmeticSelection.Cape.NONE) {
            poseStack.pushPose();
            getParentModel().body.translateAndRotate(poseStack);
            renderColoredCutoutModel(capeModel, TEXTURE, poseStack, collector, light, state,
                    CosmeticSelection.cape == CosmeticSelection.Cape.BLACK ? 0xFF101014 : 0xFFFFFFFF, 0);
            poseStack.popPose();
        }

        if (CosmeticSelection.headwear != CosmeticSelection.Headwear.NONE) {
            poseStack.pushPose();
            getParentModel().head.translateAndRotate(poseStack);
            int tint = CosmeticSelection.headwear == CosmeticSelection.Headwear.STRAW_HAT
                    ? 0xFFD8B56A : 0xFFE7B52F;
            renderColoredCutoutModel(headwearModel, TEXTURE, poseStack, collector, light, state, tint, 0);
            poseStack.popPose();
        }
    }

    private enum Part { WINGS, CAPE, HEADWEAR }

    private static final class CosmeticModel extends net.minecraft.client.model.Model<AvatarRenderState> {
        private final Part part;
        private final ModelPart wings;
        private final ModelPart leftWing;
        private final ModelPart rightWing;
        private final ModelPart cape;
        private final ModelPart hat;
        private final ModelPart crown;

        private CosmeticModel(ModelPart root, Part part) {
            super(root, RenderTypes::entityCutout);
            this.part = part;
            wings = root.getChild("wings");
            leftWing = wings.getChild("left_wing");
            rightWing = wings.getChild("right_wing");
            cape = root.getChild("cape");
            hat = root.getChild("hat");
            crown = root.getChild("crown");
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            resetPose();
            wings.visible = part == Part.WINGS;
            cape.visible = part == Part.CAPE;
            hat.visible = part == Part.HEADWEAR
                    && CosmeticSelection.headwear == CosmeticSelection.Headwear.STRAW_HAT;
            crown.visible = part == Part.HEADWEAR
                    && CosmeticSelection.headwear == CosmeticSelection.Headwear.ROYAL_CROWN;

            float flap = (float) Math.sin(state.ageInTicks * 0.075F) * 0.065F;
            leftWing.zRot = -0.10F - flap;
            rightWing.zRot = 0.10F + flap;
            cape.xRot = 0.08F + (float) Math.sin(state.ageInTicks * 0.045F) * 0.025F;
        }
    }
}

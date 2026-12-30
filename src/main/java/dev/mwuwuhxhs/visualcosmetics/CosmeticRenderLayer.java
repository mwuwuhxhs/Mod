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

        // Layered, feathered angel wings. The two roots are mirrored around the player's back.
        PartDefinition wings = root.addOrReplaceChild("wings", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left = wings.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(2, -1, 2));
        // Inner shoulder plumage and broad upper wing.
        left.addOrReplaceChild("left_shoulder", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -3, 0, 4, 8, 2), PartPose.ZERO);
        left.addOrReplaceChild("left_upper_primary", CubeListBuilder.create()
                .texOffs(0, 0).addBox(2, -7, 0, 5, 9, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_outer_primary", CubeListBuilder.create()
                .texOffs(0, 0).addBox(5, -5, 0.2F, 5, 9, 1), PartPose.ZERO);
        // Long flight feathers form the lower fan.
        left.addOrReplaceChild("left_flight_1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(7, 0, 0.4F, 3, 9, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_flight_2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(5, 3, 0.6F, 3, 9, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_flight_3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, 5, 0.8F, 3, 8, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_flight_4", CubeListBuilder.create()
                .texOffs(0, 0).addBox(1, 6, 1.0F, 3, 7, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_flight_5", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, 5, 1.2F, 3, 7, 1), PartPose.ZERO);
        // Short overlapping cover feathers soften the transition from the back to the fan.
        left.addOrReplaceChild("left_cover_1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(1, 0, -0.2F, 4, 5, 2), PartPose.ZERO);
        left.addOrReplaceChild("left_cover_2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, 2, -0.1F, 4, 5, 2), PartPose.ZERO);
        left.addOrReplaceChild("left_cover_3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(5, 1, 0.0F, 4, 5, 2), PartPose.ZERO);

        PartDefinition right = wings.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-2, -1, 2));
        right.addOrReplaceChild("right_shoulder", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -3, 0, 4, 8, 2), PartPose.ZERO);
        right.addOrReplaceChild("right_upper_primary", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -7, 0, 5, 9, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_outer_primary", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10, -5, 0.2F, 5, 9, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_flight_1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10, 0, 0.4F, 3, 9, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_flight_2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, 3, 0.6F, 3, 9, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_flight_3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, 5, 0.8F, 3, 8, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_flight_4", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, 6, 1.0F, 3, 7, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_flight_5", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, 5, 1.2F, 3, 7, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_cover_1", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, 0, -0.2F, 4, 5, 2), PartPose.ZERO);
        right.addOrReplaceChild("right_cover_2", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, 2, -0.1F, 4, 5, 2), PartPose.ZERO);
        right.addOrReplaceChild("right_cover_3", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9, 1, 0.0F, 4, 5, 2), PartPose.ZERO);

        PartDefinition cape = root.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.ZERO);
        cape.addOrReplaceChild("cloth", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, 0, 2.2F, 10, 16, 1), PartPose.ZERO);

        // Chinese straw hat: a broad rounded disc brim with a low, gently stepped raised centre.
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        hat.addOrReplaceChild("brim_mid", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -8.7F, -3, 14, 1, 6), PartPose.ZERO);
        hat.addOrReplaceChild("brim_side", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -8.7F, -6, 10, 1, 12), PartPose.ZERO);
        hat.addOrReplaceChild("brim_front_back", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, -8.7F, -7, 6, 1, 14), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_fl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -8.7F, -5, 2, 1, 2), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_fr", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, -8.7F, -5, 2, 1, 2), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_bl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -8.7F, 3, 2, 1, 2), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_br", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, -8.7F, 3, 2, 1, 2), PartPose.ZERO);
        hat.addOrReplaceChild("raised_center_lower", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -10.0F, -4, 8, 2, 8), PartPose.ZERO);
        hat.addOrReplaceChild("raised_center_upper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, -11.2F, -3, 6, 1.2F, 6), PartPose.ZERO);
        hat.addOrReplaceChild("raised_center_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -12.0F, -2, 4, 1, 4), PartPose.ZERO);

        // Classic solid royal crown: a broad crown body with four short corner tips, no central plunger spike.
        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);
        crown.addOrReplaceChild("crown_rim", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -9, -5, 10, 2, 10), PartPose.ZERO);
        crown.addOrReplaceChild("crown_body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -11, -4, 8, 2, 8), PartPose.ZERO);
        // Four separated, taller corner merlons make the start of each raised point obvious.
        crown.addOrReplaceChild("front_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -14, -4, 2, 3, 2), PartPose.ZERO);
        crown.addOrReplaceChild("front_right_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(2, -14, -4, 2, 3, 2), PartPose.ZERO);
        crown.addOrReplaceChild("back_left_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -14, 2, 2, 3, 2), PartPose.ZERO);
        crown.addOrReplaceChild("back_tip", CubeListBuilder.create()
                .texOffs(0, 0).addBox(2, -14, 2, 2, 3, 2), PartPose.ZERO);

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
        private final ModelPart cape;
        private final ModelPart hat;
        private final ModelPart crown;

        private CosmeticModel(ModelPart root, Part part) {
            super(root, RenderTypes::entityCutout);
            this.part = part;
            wings = root.getChild("wings");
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

            // Gentle idle movement; the mirrored roots move in opposite directions.
            float flap = (float) Math.sin(state.ageInTicks * 0.11F) * 0.11F;
            float drift = (float) Math.sin(state.ageInTicks * 0.055F) * 0.025F;
            ModelPart leftWing = wings.getChild("left_wing");
            ModelPart rightWing = wings.getChild("right_wing");
            leftWing.zRot = -0.10F - flap;
            rightWing.zRot = 0.10F + flap;
            leftWing.xRot = drift;
            rightWing.xRot = drift;
            cape.xRot = 0.08F + (float) Math.sin(state.ageInTicks * 0.045F) * 0.025F;
        }
    }
}

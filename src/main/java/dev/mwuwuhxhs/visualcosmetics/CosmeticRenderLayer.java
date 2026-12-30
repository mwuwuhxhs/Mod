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

        // Broad feathered silhouettes, attached close to the shoulder blades.
        PartDefinition wings = root.addOrReplaceChild("wings", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left = wings.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(2, -1, 2));
        left.addOrReplaceChild("left_inner", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -2, 0, 4, 7, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_outer_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, -3, 0, 4, 5, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_feather_a", CubeListBuilder.create()
                .texOffs(0, 0).addBox(4, 1, 0, 4, 6, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_feather_b", CubeListBuilder.create()
                .texOffs(0, 0).addBox(2, 4, 0, 4, 5, 1), PartPose.ZERO);
        left.addOrReplaceChild("left_feather_c", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, 5, 0, 3, 4, 1), PartPose.ZERO);

        PartDefinition right = wings.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-2, -1, 2));
        right.addOrReplaceChild("right_inner", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -2, 0, 4, 7, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_outer_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -3, 0, 4, 5, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_feather_a", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, 1, 0, 4, 6, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_feather_b", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, 4, 0, 4, 5, 1), PartPose.ZERO);
        right.addOrReplaceChild("right_feather_c", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, 5, 0, 3, 4, 1), PartPose.ZERO);

        PartDefinition cape = root.addOrReplaceChild("cape", CubeListBuilder.create(), PartPose.ZERO);
        cape.addOrReplaceChild("cloth", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -5, 3.2F, 10, 16, 1), PartPose.ZERO);

        // Chinese straw hat: a flat, round-ish octagonal brim with only its centre raised.
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        hat.addOrReplaceChild("brim_center", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8.7F, -4, 8, 1, 8), PartPose.ZERO);
        hat.addOrReplaceChild("brim_x", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -8.7F, -2, 14, 1, 4), PartPose.ZERO);
        hat.addOrReplaceChild("brim_z", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -8.7F, -7, 4, 1, 14), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_fl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, -8.7F, -6, 3, 1, 3), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_fr", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, -8.7F, -6, 3, 1, 3), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_bl", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, -8.7F, 3, 3, 1, 3), PartPose.ZERO);
        hat.addOrReplaceChild("brim_corner_br", CubeListBuilder.create()
                .texOffs(0, 0).addBox(3, -8.7F, 3, 3, 1, 3), PartPose.ZERO);
        // Solid stepped centre: no hollow ring or separate lower band.
        hat.addOrReplaceChild("raised_center_lower", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -10.0F, -4, 8, 2, 8), PartPose.ZERO);
        hat.addOrReplaceChild("raised_center_upper", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -11.5F, -2.5F, 5, 2, 5), PartPose.ZERO);
        hat.addOrReplaceChild("raised_center_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, -12.5F, -1, 2, 1, 2), PartPose.ZERO);

        // Closed, solid gold crown rather than an open band.
        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create(), PartPose.ZERO);
        crown.addOrReplaceChild("crown_base", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -10, -4, 8, 2, 8), PartPose.ZERO);
        crown.addOrReplaceChild("crown_top_lower", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, -11, -3, 6, 1, 6), PartPose.ZERO);
        crown.addOrReplaceChild("crown_top", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -12, -2, 4, 1, 4), PartPose.ZERO);
        crown.addOrReplaceChild("front_point", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, -14, -1, 2, 2, 2), PartPose.ZERO);
        crown.addOrReplaceChild("left_point", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -12, -1, 2, 2, 2), PartPose.ZERO);
        crown.addOrReplaceChild("right_point", CubeListBuilder.create()
                .texOffs(0, 0).addBox(2, -12, -1, 2, 2, 2), PartPose.ZERO);
        crown.addOrReplaceChild("back_point", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1, -12, 2, 2, 2, 2), PartPose.ZERO);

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

            float flap = (float) Math.sin(state.ageInTicks * 0.075F) * 0.035F;
            wings.getChild("left_wing").zRot = -0.035F - flap;
            wings.getChild("right_wing").zRot = 0.035F + flap;
            cape.xRot = 0.08F + (float) Math.sin(state.ageInTicks * 0.045F) * 0.025F;
        }
    }
}

package dev.mwuwuhxhs.visualcosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
    private final CosmeticModel auraModel;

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
                        modelSet.bakeLayer(MODEL_LAYER),
                        modelSet.bakeLayer(MODEL_LAYER)));
            }
        });
    }

    private CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent,
                                ModelPart wingsRoot, ModelPart capeRoot, ModelPart headwearRoot,
                                ModelPart auraRoot) {
        super(parent);
        wingsModel = new CosmeticModel(wingsRoot, Part.WINGS);
        capeModel = new CosmeticModel(capeRoot, Part.CAPE);
        headwearModel = new CosmeticModel(headwearRoot, Part.HEADWEAR);
        auraModel = new CosmeticModel(auraRoot, Part.AURA);
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Volumetric fan-shaped angel wings with separate layered feathers.
        PartDefinition wings = root.addOrReplaceChild("wings", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition left = wings.addOrReplaceChild("left_wing", CubeListBuilder.create(), PartPose.offset(2, -1, 2));
        addWingGeometry(left, 1.0F);
        PartDefinition right = wings.addOrReplaceChild("right_wing", CubeListBuilder.create(), PartPose.offset(-2, -1, 2));
        addWingGeometry(right, -1.0F);

        PartDefinition aura = root.addOrReplaceChild("aura", CubeListBuilder.create(), PartPose.ZERO);
        for (int i = 0; i < 160; i++) {
            aura.addOrReplaceChild("ribbon_" + i, CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-0.9F, -0.34F, -0.12F, 1.8F, 0.68F, 0.24F), PartPose.ZERO);
        }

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

    private static void addWingGeometry(PartDefinition wing, float side) {
        wing.addOrReplaceChild("shoulder", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.6F, -2.0F, -1.4F, 3.2F, 6.5F, 2.8F),
                PartPose.offset(side, 1.0F, 0.0F));
        addWingFeather(wing, "upper_arm", side, 2.0F, 1.5F, 0.0F, 3.4F, 8.5F, 2.4F, 0.0F, 0.0F, 0.52F);
        addWingFeather(wing, "primary_outer", side, 7.3F, 3.8F, 0.9F, 2.6F, 13.0F, 1.5F, 0.10F, -side * 0.10F, 1.05F);
        addWingFeather(wing, "primary_mid", side, 5.7F, 3.0F, 0.4F, 2.8F, 12.0F, 1.7F, 0.06F, -side * 0.05F, 0.78F);
        addWingFeather(wing, "primary_inner", side, 4.0F, 2.2F, 0.1F, 3.0F, 10.5F, 1.9F, 0.02F, 0.0F, 0.52F);
        addWingFeather(wing, "primary_lower", side, 7.0F, 4.2F, 1.1F, 2.5F, 10.5F, 1.5F, 0.18F, side * 0.08F, 0.48F);
        addWingFeather(wing, "secondary_outer", side, 5.2F, 1.5F, -0.9F, 3.0F, 8.5F, 2.0F, -0.10F, side * 0.08F, 0.34F);
        addWingFeather(wing, "secondary_mid", side, 3.4F, 0.7F, -1.1F, 3.2F, 7.8F, 2.1F, -0.12F, 0.0F, 0.18F);
        addWingFeather(wing, "secondary_inner", side, 1.8F, 0.2F, -0.8F, 3.4F, 6.8F, 2.2F, -0.08F, 0.0F, 0.04F);
        addWingFeather(wing, "covert_outer", side, 5.7F, 0.2F, -1.7F, 3.0F, 5.6F, 1.7F, -0.06F, -side * 0.04F, 0.62F);
        addWingFeather(wing, "covert_mid", side, 3.8F, -0.4F, -1.8F, 3.2F, 5.4F, 1.8F, -0.04F, 0.0F, 0.36F);
        addWingFeather(wing, "covert_inner", side, 1.8F, -0.8F, -1.6F, 3.3F, 4.8F, 1.9F, 0.0F, 0.0F, 0.12F);
        addWingFeather(wing, "underfeather_outer", side, 6.5F, 4.0F, 2.0F, 2.4F, 8.8F, 1.4F, 0.20F, -side * 0.08F, 0.92F);
        addWingFeather(wing, "underfeather_inner", side, 3.6F, 2.0F, 1.8F, 2.8F, 7.0F, 1.5F, 0.10F, 0.0F, 0.42F);
    }

    private static void addWingFeather(PartDefinition wing, String name, float side,
                                       float x, float y, float z, float width, float length,
                                       float depth, float xRot, float yRot, float zRot) {
        CubeListBuilder feather = CubeListBuilder.create().texOffs(0, 0)
                .addBox(-width * 0.5F, -length, -depth * 0.5F, width, length, depth);
        wing.addOrReplaceChild(name, feather, PartPose.offsetAndRotation(
                side * x, y, z, xRot, side * yRot, side * zRot));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId()
                || state.isInvisible || state.isSpectator) return;

        if (CosmeticSelection.aura && !client.options.getCameraType().isFirstPerson()) {
            poseStack.pushPose();
            // Cancel the avatar's facing rotation: the orbit follows the player's
            // world position, but does not inherit torso/body yaw.
            poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
            renderColoredCutoutModel(auraModel, TEXTURE, poseStack, collector, light, state, 0xFF73E9FF, 0);
            poseStack.popPose();
        }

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

    private enum Part { WINGS, CAPE, HEADWEAR, AURA }

    private static final class CosmeticModel extends net.minecraft.client.model.Model<AvatarRenderState> {
        private final Part part;
        private final ModelPart wings;
        private final ModelPart cape;
        private final ModelPart hat;
        private final ModelPart crown;
        private final ModelPart aura;
        private final ModelPart[] auraSegments;

        private CosmeticModel(ModelPart root, Part part) {
            super(root, RenderTypes::entityCutout);
            this.part = part;
            wings = root.getChild("wings");
            cape = root.getChild("cape");
            hat = root.getChild("hat");
            crown = root.getChild("crown");
            aura = root.getChild("aura");
            auraSegments = new ModelPart[160];
            for (int i = 0; i < auraSegments.length; i++) {
                auraSegments[i] = aura.getChild("ribbon_" + i);
            }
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
            aura.visible = part == Part.AURA && CosmeticSelection.aura;

            if (part == Part.AURA) {
                // Closely overlapping segments form one continuous-looking floating helical ribbon.
                double rotation = state.ageInTicks * 0.105;
                double turns = Math.PI * 2.0 * 1.55;
                double verticalSpan = 26.0;
                double radius = 17.0;
                double totalAngle = turns;
                double horizontalStep = radius * totalAngle / (auraSegments.length - 1);
                double verticalStep = verticalSpan / (auraSegments.length - 1);
                for (int i = 0; i < auraSegments.length; i++) {
                    double progress = i / (double) (auraSegments.length - 1);
                    double angle = progress * turns + rotation;
                    double tangentX = -Math.sin(angle) * radius * totalAngle;
                    double tangentY = -verticalSpan;
                    double tangentZ = Math.cos(angle) * radius * totalAngle;
                    float horizontalLength = (float) Math.sqrt(tangentX * tangentX + tangentZ * tangentZ);
                    ModelPart segment = auraSegments[i];
                    segment.setPos((float) Math.cos(angle) * (float) radius,
                            19.0F - (float) progress * (float) verticalSpan,
                            (float) Math.sin(angle) * (float) radius);
                    // The segment's long X axis is aligned to the true 3D tangent,
                    // so adjacent pieces overlap along the curve instead of forming beads.
                    segment.yRot = (float) Math.atan2(-tangentZ, tangentX);
                    segment.zRot = (float) Math.atan2(tangentY, horizontalLength);
                }
            }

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

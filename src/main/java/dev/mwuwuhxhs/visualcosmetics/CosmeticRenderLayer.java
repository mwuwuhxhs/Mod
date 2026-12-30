package dev.mwuwuhxhs.visualcosmetics;

import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;

public final class CosmeticRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("visualcosmetics", "textures/cosmetics.png");
    private static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("visualcosmetics", "cosmetics"), "main");

    private final CosmeticModel model;

    public static void register() {
        ModelLayerRegistry.registerModelLayer(MODEL_LAYER, CosmeticRenderLayer::createLayer);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?>) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> playerRenderer =
                        (RenderLayerParent<AvatarRenderState, PlayerModel>) renderer;
                helper.register(new CosmeticRenderLayer(playerRenderer, context.getModelSet().bakeLayer(MODEL_LAYER)));
            }
        });
    }

    private CosmeticRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent, ModelPart root) {
        super(parent);
        this.model = new CosmeticModel(root);
    }

    private static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition wings = root.addOrReplaceChild("wings", CubeListBuilder.create(), net.minecraft.client.model.geom.PartPose.ZERO);
        wings.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(0, -1, 0, 8, 10, 1)
                .texOffs(0, 12).addBox(3, 5, -0.5F, 6, 7, 1),
                net.minecraft.client.model.geom.PartPose.offset(3, 0, 3));
        wings.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -1, 0, 8, 10, 1)
                .texOffs(0, 12).addBox(-9, 5, -0.5F, 6, 7, 1),
                net.minecraft.client.model.geom.PartPose.offset(-3, 0, 3));

        PartDefinition crown = root.addOrReplaceChild("crown", CubeListBuilder.create(), net.minecraft.client.model.geom.PartPose.ZERO);
        crown.addOrReplaceChild("band", CubeListBuilder.create().texOffs(0, 22).addBox(-4, -9, -4, 8, 1, 8),
                net.minecraft.client.model.geom.PartPose.ZERO);
        crown.addOrReplaceChild("front_peak", CubeListBuilder.create().texOffs(0, 28).addBox(-1, -12, -4, 2, 3, 2),
                net.minecraft.client.model.geom.PartPose.ZERO);
        crown.addOrReplaceChild("left_peak", CubeListBuilder.create().texOffs(8, 28).addBox(-4, -11, -1, 2, 2, 2),
                net.minecraft.client.model.geom.PartPose.ZERO);
        crown.addOrReplaceChild("right_peak", CubeListBuilder.create().texOffs(16, 28).addBox(2, -11, -1, 2, 2, 2),
                net.minecraft.client.model.geom.PartPose.ZERO);

        PartDefinition halo = root.addOrReplaceChild("halo", CubeListBuilder.create(), net.minecraft.client.model.geom.PartPose.ZERO);
        halo.addOrReplaceChild("front", CubeListBuilder.create().texOffs(24, 20).addBox(-4, -11, -4, 8, 1, 1), net.minecraft.client.model.geom.PartPose.ZERO);
        halo.addOrReplaceChild("back", CubeListBuilder.create().texOffs(24, 22).addBox(-4, -11, 3, 8, 1, 1), net.minecraft.client.model.geom.PartPose.ZERO);
        halo.addOrReplaceChild("left", CubeListBuilder.create().texOffs(24, 24).addBox(-4, -11, -3, 1, 1, 6), net.minecraft.client.model.geom.PartPose.ZERO);
        halo.addOrReplaceChild("right", CubeListBuilder.create().texOffs(24, 26).addBox(3, -11, -3, 1, 1, 6), net.minecraft.client.model.geom.PartPose.ZERO);

        PartDefinition ears = root.addOrReplaceChild("ears", CubeListBuilder.create(), net.minecraft.client.model.geom.PartPose.ZERO);
        ears.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(36, 0).addBox(-4, -13, -1, 2, 4, 2), net.minecraft.client.model.geom.PartPose.ZERO);
        ears.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(36, 0).addBox(2, -13, -1, 2, 4, 2), net.minecraft.client.model.geom.PartPose.ZERO);

        PartDefinition cape = root.addOrReplaceChild("cape", CubeListBuilder.create()
                .texOffs(40, 0).addBox(-5, 0, 3, 10, 16, 1), net.minecraft.client.model.geom.PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yRot, float xRot) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId() || state.isInvisible || state.isSpectator) {
            return;
        }
        if (CosmeticSelection.wings == CosmeticSelection.Wings.NONE
                && CosmeticSelection.cape == CosmeticSelection.Cape.NONE
                && CosmeticSelection.headwear == CosmeticSelection.Headwear.NONE) {
            return;
        }

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        int color = wingColor();
        model.headwearPass = false;
        renderColoredCutoutModel(model, TEXTURE, poseStack, collector, light, state, color, 0);
        poseStack.popPose();

        if (CosmeticSelection.headwear != CosmeticSelection.Headwear.NONE) {
            poseStack.pushPose();
            this.getParentModel().head.translateAndRotate(poseStack);
            model.headwearPass = true;
            renderColoredCutoutModel(model, TEXTURE, poseStack, collector, light, state, 0xFFFFFFFF, 0);
            model.headwearPass = false;
            poseStack.popPose();
        }
    }

    private static int wingColor() {
        return switch (CosmeticSelection.wings) {
            case ANGEL -> 0xFFE8F3FF;
            case DEMON -> 0xFFFF7777;
            case CRYSTAL -> 0xFF9DEBFF;
            case NONE -> switch (CosmeticSelection.cape) {
                case MIDNIGHT -> 0xFF6D75C8;
                case SUNSET -> 0xFFFFA45B;
                case EMERALD -> 0xFF54D6A0;
                case NONE -> 0xFFFFFFFF;
            };
        };
    }

    private static final class CosmeticModel extends net.minecraft.client.model.Model<AvatarRenderState> {
        private final ModelPart wings;
        private final ModelPart leftWing;
        private final ModelPart rightWing;
        private final ModelPart crown;
        private final ModelPart halo;
        private final ModelPart ears;
        private final ModelPart cape;
        private boolean headwearPass;

        private CosmeticModel(ModelPart root) {
            super(root, RenderTypes::entityCutout);
            wings = root.getChild("wings");
            leftWing = wings.getChild("left_wing");
            rightWing = wings.getChild("right_wing");
            crown = root.getChild("crown");
            halo = root.getChild("halo");
            ears = root.getChild("ears");
            cape = root.getChild("cape");
        }

        @Override
        public void setupAnim(AvatarRenderState state) {
            resetPose();
            wings.visible = !headwearPass && CosmeticSelection.wings != CosmeticSelection.Wings.NONE;
            crown.visible = headwearPass && CosmeticSelection.headwear == CosmeticSelection.Headwear.CROWN;
            halo.visible = headwearPass && CosmeticSelection.headwear == CosmeticSelection.Headwear.HALO;
            ears.visible = headwearPass && CosmeticSelection.headwear == CosmeticSelection.Headwear.CAT_EARS;
            cape.visible = !headwearPass && CosmeticSelection.cape != CosmeticSelection.Cape.NONE;

            float slowFlap = (float) Math.sin(state.ageInTicks * 0.075F) * 0.075F;
            leftWing.zRot = -0.12F - slowFlap;
            rightWing.zRot = 0.12F + slowFlap;
            cape.xRot = 0.08F + (float) Math.sin(state.ageInTicks * 0.045F) * 0.035F;
        }
    }
}

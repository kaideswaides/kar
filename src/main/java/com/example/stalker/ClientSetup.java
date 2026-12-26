package com.example.stalker;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StalkerMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(StalkerMod.STALKER.get(), Renderer::new);
    }

    static class Renderer extends HumanoidMobRenderer<StalkerEntity, HumanoidModel<StalkerEntity>> {
        private static final ResourceLocation SKIN = new ResourceLocation(StalkerMod.ID, "textures/entity/stalker.png");
        private static final RenderType EYES = RenderType.eyes(new ResourceLocation(StalkerMod.ID, "textures/entity/stalker_eyes.png"));

        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
            addLayer(new EyesLayer<StalkerEntity, HumanoidModel<StalkerEntity>>(this) {
                @Override
                public RenderType renderType() { return EYES; }
            });
        }

        @Override
        public ResourceLocation getTextureLocation(StalkerEntity e) { return SKIN; }
    }
}

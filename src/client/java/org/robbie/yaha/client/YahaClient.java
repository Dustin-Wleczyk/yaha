package org.robbie.yaha.client;
@net.neoforged.fml.common.EventBusSubscriber(modid="yaha",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class YahaClient {
 @net.neoforged.bus.api.SubscribeEvent public static void tooltip(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e){e.register(org.robbie.yaha.features.bundles.IotaBundleTooltipData.class,BundleTooltip::new);}
 @net.neoforged.bus.api.SubscribeEvent public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(org.robbie.yaha.registry.YahaEntities.INSTANCE.getPAPER_PLANE_ENTITY().get(),c->new YahaEntityRenderer<>(c,0));e.registerEntityRenderer(org.robbie.yaha.registry.YahaEntities.INSTANCE.getANVIL_ENTITY().get(),c->new YahaEntityRenderer<>(c,1));e.registerEntityRenderer(org.robbie.yaha.registry.YahaEntities.INSTANCE.getTRIDENT_ENTITY().get(),c->new YahaEntityRenderer<>(c,2));e.registerEntityRenderer(org.robbie.yaha.registry.YahaEntities.INSTANCE.getTIME_BOMB_ENTITY().get(),c->new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(c,2f,true));}
}

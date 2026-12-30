package org.robbie.yaha;
@net.neoforged.fml.common.Mod("yaha")
public class Yaha {
 public static final String MOD_ID="yaha";
 public static final org.slf4j.Logger LOGGER=org.slf4j.LoggerFactory.getLogger(MOD_ID);
 public static final net.minecraft.util.RandomSource RANDOM=net.minecraft.util.RandomSource.create();
 public static net.minecraft.resources.Identifier id(String id){return net.minecraft.resources.Identifier.fromNamespaceAndPath(MOD_ID,id);}
 public static final net.neoforged.neoforge.registries.DeferredRegister<net.neoforged.neoforge.attachment.AttachmentType<?>> ATTACHMENTS=net.neoforged.neoforge.registries.DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES,MOD_ID);
 public static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<Integer>> SELECTED=ATTACHMENTS.register("bundle_select",()->net.neoforged.neoforge.attachment.AttachmentType.builder(()->0).serialize(com.mojang.serialization.Codec.INT.fieldOf("Selected")).build());
 static final java.util.function.Supplier<net.neoforged.neoforge.attachment.AttachmentType<java.util.Optional<BundleSelection.Highlight>>> BUNDLE_HIGHLIGHT =
  ATTACHMENTS.register("bundle_highlight", () -> net.neoforged.neoforge.attachment.AttachmentType.builder(
   java.util.Optional::<BundleSelection.Highlight>empty).build());
 public Yaha(net.neoforged.bus.api.IEventBus bus){ATTACHMENTS.register(bus);bus.addListener(BundleSelection::register);bus.addListener(YahaCreative::build);org.robbie.yaha.registry.YahaActions.INSTANCE.register(bus);org.robbie.yaha.registry.YahaItems.INSTANCE.register(bus);org.robbie.yaha.registry.YahaEntities.INSTANCE.register(bus);org.robbie.yaha.registry.YahaSounds.INSTANCE.register(bus);org.robbie.yaha.registry.YahaCriteria.INSTANCE.register(bus);}
}

package org.robbie.yaha;
public final class YahaCreative {
 public static void build(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e){if(e.getTabKey().identifier().equals(net.minecraft.resources.Identifier.parse("hexcasting:hexcasting"))){e.accept(org.robbie.yaha.registry.YahaItems.INSTANCE.getTIME_BOMB().get());e.accept(org.robbie.yaha.registry.YahaItems.INSTANCE.getSPINDLE().get());e.accept(org.robbie.yaha.registry.YahaItems.INSTANCE.getPOUCH().get());}}
}

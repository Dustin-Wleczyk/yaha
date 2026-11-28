package org.robbie.yaha;
public final class SpectrumHooks {
 public interface Adapter {void crush(net.minecraft.world.entity.Entity e);}
 public static void crush(net.minecraft.world.entity.Entity e){if(!net.neoforged.fml.ModList.get().isLoaded("spectrum"))return;var providers=java.util.ServiceLoader.load(Adapter.class).iterator();if(providers.hasNext())providers.next().crush(e);else Yaha.LOGGER.warn("Spectrum anvil crushing adapter is retained but its native external API is unavailable");}
}

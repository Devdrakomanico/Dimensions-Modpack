package br.com.drakomanico.core.client;
import net.minecraftforge.fml.ModList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
/** Guards prevent loading optional API classes when their mods are absent. */
public final class OptionalLibraries {
    public static boolean recipes(){return ModList.get().isLoaded("jei")&&br.com.drakomanico.core.client.integration.DrakoJeiPlugin.ready();}
    public static boolean recipe(ItemStack stack,boolean uses){return recipes()&&br.com.drakomanico.core.client.integration.DrakoJeiPlugin.show(stack,uses);}
    public static boolean maps(){return ModList.get().isLoaded("journeymap")&&br.com.drakomanico.core.client.integration.DrakoJourneyPlugin.ready();}
    public static void minimap(){if(maps())br.com.drakomanico.core.client.integration.DrakoJourneyPlugin.markers();}
    public static void clearMinimap(){if(maps())br.com.drakomanico.core.client.integration.DrakoJourneyPlugin.clearMarkers();}
    public static void tile(ResourceKey<Level> dimension,int x,int z,int chunks,Consumer<NativeImage> callback){if(!maps()){callback.accept(null);return;}br.com.drakomanico.core.client.integration.DrakoJourneyPlugin.tile(dimension,x,z,chunks,callback);}
}

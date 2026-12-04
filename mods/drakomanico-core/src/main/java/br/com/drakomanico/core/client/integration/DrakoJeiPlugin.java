package br.com.drakomanico.core.client.integration;
import mezz.jei.api.*;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
@JeiPlugin
public final class DrakoJeiPlugin implements IModPlugin {
    private static IJeiRuntime runtime;
    @Override public ResourceLocation getPluginUid(){return new ResourceLocation("drakomanico_core","construction");}
    @Override public void onRuntimeAvailable(IJeiRuntime value){runtime=value;br.com.drakomanico.core.DrakomanicoCore.LOGGER.info("DRAKO CONSTRUCTION: public JEI recipe bridge ready");}
    @Override public void onRuntimeUnavailable(){runtime=null;}
    @Override public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration registration){registration.addGlobalGuiHandler(new mezz.jei.api.gui.handlers.IGlobalGuiHandler(){
        private java.util.List<net.minecraft.client.renderer.Rect2i> areas=java.util.List.of();private int width=-1,height=-1;
        @Override public java.util.Collection<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(){var mc=net.minecraft.client.Minecraft.getInstance();var screen=mc.screen;if(!(screen instanceof br.com.drakomanico.core.client.DrakoInventoryScreen||screen instanceof br.com.drakomanico.core.client.GearForgeScreen||screen instanceof br.com.drakomanico.core.client.LegacyHubScreen||screen instanceof br.com.drakomanico.core.client.AtlasPageScreen||screen instanceof br.com.drakomanico.core.client.ControlsHubScreen||screen instanceof br.com.drakomanico.core.client.AttributeInfoScreen||screen instanceof br.com.drakomanico.core.client.StarterSelectionScreen||screen instanceof br.com.drakomanico.core.client.CharacterCreationScreen||screen instanceof br.com.drakomanico.core.client.RuneConfirmScreen))return java.util.List.of();int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();if(w!=width||h!=height){width=w;height=h;areas=java.util.List.of(new net.minecraft.client.renderer.Rect2i(0,0,w,h));}return areas;}
    });}
    public static boolean ready(){return runtime!=null;}
    public static boolean show(ItemStack item,boolean uses){if(runtime==null||item.isEmpty())return false;var focus=runtime.getJeiHelpers().getFocusFactory().createFocus(uses?RecipeIngredientRole.INPUT:RecipeIngredientRole.OUTPUT,VanillaTypes.ITEM_STACK,item.copy());try(var matches=runtime.getRecipeManager().createRecipeCategoryLookup().limitFocus(java.util.List.of(focus)).get()){if(matches.findAny().isEmpty())return false;}runtime.getRecipesGui().show(focus);return true;}
}


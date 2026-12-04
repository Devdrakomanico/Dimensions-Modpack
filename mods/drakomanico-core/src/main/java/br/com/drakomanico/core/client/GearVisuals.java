package br.com.drakomanico.core.client;
import br.com.drakomanico.core.*;
import br.com.drakomanico.core.gear.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
@Mod.EventBusSubscriber(modid=DrakomanicoCore.MOD_ID,value=Dist.CLIENT)
public final class GearVisuals {
    private static List<ItemEntity> ground=List.of();private static int ticks;
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){var s=e.getItemStack();var d=GearData.safe(s).orElse(null);
        if(d!=null){int color=GearData.COLORS[d.tier()];if(!e.getToolTip().isEmpty())e.getToolTip().set(0,e.getToolTip().get(0).copy().withStyle(style->style.withColor(TextColor.fromRgb(color&0xffffff))));
            e.getToolTip().add(Component.literal(GearData.TIERS[d.tier()]+" · Nível "+d.level()+" / 50").withStyle(style->style.withColor(color&0xffffff)));
            e.getToolTip().add(Component.literal("XP do equipamento: "+d.xp()+" / 4900").withStyle(net.minecraft.ChatFormatting.GRAY));
            e.getToolTip().add(Component.literal("Runa: "+GearRules.runeName(d.rune())+" · 1 espaço").withStyle(net.minecraft.ChatFormatting.GOLD));
            if(GearRules.ranged(s))e.getToolTip().add(Component.literal(String.format(Locale.ROOT,"Potência extra em flechas: +%.2f",GearRules.power(d))).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
        }else if(s.hasTag()&&s.getTag().contains(GearData.KEY))e.getToolTip().add(Component.literal("Dados de evolução protegidos").withStyle(net.minecraft.ChatFormatting.RED));
        String rune=GearRegistration.rune(s);if(!rune.equals("none"))e.getToolTip().add(Component.literal(switch(rune){case "ember"->"Arma/flecha: incendeia por3s, recarga10ticks";case "frost"->"Arma/flecha: lentidãoI por3s, recarga10ticks";default->"Armadura: +0.5 tenacidade e +3%resist. repulsão";}).withStyle(net.minecraft.ChatFormatting.GOLD));
        if(s.is(GearRegistration.STONE.get()))e.getToolTip().add(Component.literal("Forja do Legado: elevar raridade com XP vanilla").withStyle(net.minecraft.ChatFormatting.GOLD));
    }
    @SubscribeEvent public static void border(RenderTooltipEvent.Color e){GearData.safe(e.getItemStack()).ifPresent(d->{int color=GearData.COLORS[d.tier()];e.setBorderStart(color);e.setBorderEnd(0xff000000|((color&0x00fefefe)>>1));});}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null){ground=List.of();return;}if(++ticks%10!=0)return;
        if(!ClientConfig.LOOT_GLOW.get()){ground=List.of();return;}
        ground=mc.level.getEntitiesOfClass(ItemEntity.class,mc.player.getBoundingBox().inflate(24),item->item.isAlive()&&GearData.safe(item.getItem()).map(d->d.tier()>0).orElse(false)).stream().limit(32).toList();
        for(var item:ground){var d=GearData.safe(item.getItem()).orElse(null);if(d==null)continue;int color=GearData.COLORS[d.tier()];var dust=new DustParticleOptions(new Vector3f(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f),.65f);double angle=(ticks+item.getId())*.15;
            mc.level.addParticle(dust,item.getX()+Math.cos(angle)*.22,item.getY()+.05,item.getZ()+Math.sin(angle)*.22,0,.005,0);
        }
    }
    @SubscribeEvent public static void beams(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||ground.isEmpty()||!ClientConfig.LOOT_GLOW.get())return;var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null)return;
        var camera=e.getCamera().getPosition();var pose=e.getPoseStack();pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);var matrix=pose.last().pose();var buffers=mc.renderBuffers().bufferSource();var type=RenderType.lightning();var v=buffers.getBuffer(type);boolean drawn=false;
        for(var item:ground){var d=GearData.safe(item.getItem()).orElse(null);if(!item.isAlive()||d==null||d.tier()<2||item.distanceToSqr(mc.player)>24*24)continue;int c=GearData.COLORS[d.tier()];float r=((c>>16)&255)/255f,g=((c>>8)&255)/255f,b=(c&255)/255f;float x=(float)item.getX(),y=(float)item.getY(),z=(float)item.getZ(),w=.025f,h=.8f+d.tier()*.12f,a=.25f;
            v.vertex(matrix,x-w,y,z).color(r,g,b,a).endVertex();v.vertex(matrix,x+w,y,z).color(r,g,b,a).endVertex();v.vertex(matrix,x+w,y+h,z).color(r,g,b,0).endVertex();v.vertex(matrix,x-w,y+h,z).color(r,g,b,0).endVertex();
            v.vertex(matrix,x,y,z-w).color(r,g,b,a).endVertex();v.vertex(matrix,x,y,z+w).color(r,g,b,a).endVertex();v.vertex(matrix,x,y+h,z+w).color(r,g,b,0).endVertex();v.vertex(matrix,x,y+h,z-w).color(r,g,b,0).endVertex();drawn=true;
        }if(drawn)buffers.endBatch(type);pose.popPose();
    }
}


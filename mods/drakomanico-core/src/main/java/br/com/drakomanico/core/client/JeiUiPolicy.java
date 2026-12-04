package br.com.drakomanico.core.client;
import net.minecraft.client.Minecraft;
/** Presentation policy; server permission validation is independently enforced. */
public final class JeiUiPolicy {
    private JeiUiPolicy(){}
    public static boolean restricted(){var mc=Minecraft.getInstance();return mc.player!=null&&!mc.player.isCreative();}
}

package br.com.drakomanico.core.client;

/** One projection shared by rendering and pointer hit testing. */
public record UiLayout(float scale,int width,int height,int left,int top) {
    public static UiLayout fit(int w,int h){float s=Math.min(1f,Math.min((w-8f)/HubTheme.W,(h-8f)/HubTheme.H));int vw=(int)Math.ceil(w/s),vh=(int)Math.ceil(h/s);return new UiLayout(s,vw,vh,(vw-HubTheme.W)/2,(vh-HubTheme.H)/2);}
}

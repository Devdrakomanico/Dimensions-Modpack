package br.com.drakomanico.core.adventure;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public record ReturnPoint(String dimension,double x,double y,double z,float yaw,float pitch){
    public ReturnPoint{
        if(ResourceLocation.tryParse(dimension)==null || !Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(z)
            ||!Float.isFinite(yaw)||!Float.isFinite(pitch)||Math.abs(x)>29999980||Math.abs(z)>29999980||Math.abs(y)>2048)
            throw new IllegalArgumentException("Ponto de retorno inválido.");
    }
    public static ReturnPoint of(ServerPlayer p){return new ReturnPoint(p.level().dimension().location().toString(),p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());}
    public CompoundTag save(){var t=new CompoundTag();t.putString("dimension",dimension);t.putDouble("x",x);t.putDouble("y",y);t.putDouble("z",z);t.putFloat("yaw",yaw);t.putFloat("pitch",pitch);return t;}
    public static ReturnPoint load(CompoundTag t){
        if(!t.contains("dimension",Tag.TAG_STRING))throw new IllegalArgumentException("Dimensão ausente.");
        for(var k:new String[]{"x","y","z","yaw","pitch"})if(!t.contains(k,Tag.TAG_ANY_NUMERIC))throw new IllegalArgumentException("Coordenada ausente.");
        return new ReturnPoint(t.getString("dimension"),t.getDouble("x"),t.getDouble("y"),t.getDouble("z"),t.getFloat("yaw"),t.getFloat("pitch"));
    }
}

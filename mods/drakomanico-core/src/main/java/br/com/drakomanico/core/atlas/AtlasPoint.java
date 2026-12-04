package br.com.drakomanico.core.atlas;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;

/** Coordinates received from the server, never from a mark request. */
public record AtlasPoint(UUID id,String dimension,int x,int y,int z,String name,int kind) {
    public AtlasPoint {
        if(dimension==null||dimension.length()>128||ResourceLocation.tryParse(dimension)==null||Math.abs((long)x)>30000000||Math.abs((long)z)>30000000||y< -2048||y>2048||kind<0||kind>3)throw new IllegalArgumentException("Ponto inválido");
        name=cleanName(name);
    }
    public static String cleanName(String value){
        if(value==null)throw new IllegalArgumentException("Nome ausente");
        String clean=value.replaceAll("[\\p{Cntrl}§]","").strip();
        if(clean.isEmpty()||clean.length()>48)throw new IllegalArgumentException("Use um nome de 1 a 48 caracteres");
        return clean;
    }
}

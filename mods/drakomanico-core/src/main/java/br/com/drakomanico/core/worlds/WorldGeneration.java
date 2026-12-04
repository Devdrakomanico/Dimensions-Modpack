package br.com.drakomanico.core.worlds;
import br.com.drakomanico.core.DrakomanicoCore;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.world.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

/** Data-pack opted-in modifier, applied after normal ADD phases; does not touch native biomes. */
public final class WorldGeneration {
 private static final DeferredRegister<Codec<? extends BiomeModifier>> TYPES=DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,DrakomanicoCore.MOD_ID);
 private static final RegistryObject<Codec<RefugeSpawns>> REFUGE=TYPES.register("refuge_spawns",()->Codec.unit(RefugeSpawns::new));
 private static final RegistryObject<Codec<SoulsSpawns>> SOULS=TYPES.register("souls_spawns",()->Codec.unit(SoulsSpawns::new));
 public static void register(IEventBus bus){TYPES.register(bus);}
 private record RefugeSpawns() implements BiomeModifier {
  @Override public void modify(Holder<Biome> biome,Phase phase,ModifiableBiomeInfo.BiomeInfo.Builder builder){
   if(phase==Phase.REMOVE&&biome.unwrapKey().map(k->k.location().equals(new ResourceLocation("drako_worlds","refuge"))).orElse(false))
    for(var category:MobCategory.values())builder.getMobSpawnSettings().getSpawner(category).clear();
  }
  @Override public Codec<? extends BiomeModifier> codec(){return REFUGE.get();}
 }
 private record SoulsSpawns() implements BiomeModifier {
  @Override public void modify(Holder<Biome> biome,Phase phase,ModifiableBiomeInfo.BiomeInfo.Builder builder){
   if(phase==Phase.REMOVE&&biome.unwrapKey().map(k->k.location().getNamespace().equals("drako_worlds")&&k.location().getPath().startsWith("souls_")).orElse(false)){
    var allowed=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,new ResourceLocation("drako_worlds","souls_natural_mobs"));
    for(var category:MobCategory.values())builder.getMobSpawnSettings().getSpawner(category).removeIf(entry->!entry.type.is(allowed));
   }
  }
  @Override public Codec<? extends BiomeModifier> codec(){return SOULS.get();}
 }
 private WorldGeneration(){}
}

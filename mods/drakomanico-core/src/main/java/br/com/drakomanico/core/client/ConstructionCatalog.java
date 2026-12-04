package br.com.drakomanico.core.client;

import java.util.*;
import java.nio.file.*;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.loading.FMLPaths;

/** Built on demand, invalidated by recipe/tag updates; never scanned per frame. */
public final class ConstructionCatalog {
    public record Entry(ResourceLocation id,ItemStack stack,String name,String search,int category){}
    public static final int ALL=0,WEAPONS=1,ARMOR=2,BLOCKS=3,FAVORITES=10;
    public static final String[] CATEGORIES={"Todos os itens","Armas","Armaduras","Todos os blocos","Portas e janelas","Telhados","Móveis","Iluminação","Paredes e pisos","Natureza","Favoritos"};
    private static final List<net.minecraft.tags.TagKey<Item>> WEAPON_TAGS=java.util.stream.Stream.of("tools/swords","tools/axes","tools/bows","tools/crossbows","tools/tridents","tools/weapons").map(id->net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,new ResourceLocation("forge",id))).toList();
    private static final net.minecraft.tags.TagKey<Item> ARMOR_TAG=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,new ResourceLocation("forge","armors"));
    private static final java.util.regex.Pattern ADDON_WEAPON_NAME=java.util.regex.Pattern.compile(".*(?:sword|katana|tachi|dagger|spear|greatblade|jingubang|scythe|halberd|rapier|uchigatana|greatsaber|greataxe|great_axe|great_hammer|naginata|odachi|mace|knuckles).*");
    public static int revision;private static Object level;private static List<Entry> entries=List.of();private static Map<ResourceLocation,List<Recipe<?>>> recipes=Map.of();
    private static final Set<String> favorites=new LinkedHashSet<>();private static boolean loaded,brokenFavorites;
    public static void invalidate(){revision++;level=null;entries=List.of();recipes=Map.of();}
    public static List<Entry> entries(){var mc=Minecraft.getInstance();if(mc.level==null)return List.of();if(level!=mc.level){level=mc.level;var all=new ArrayList<Entry>();for(var item:ForgeRegistries.ITEMS){var id=ForgeRegistries.ITEMS.getKey(item);if(id==null)continue;var stack=new ItemStack(item);if(stack.isEmpty())continue;String name=stack.getHoverName().getString();all.add(new Entry(id,stack,name,(name+" "+id).toLowerCase(Locale.ROOT),category(stack,id.getPath())));}all.sort(Comparator.comparing(Entry::name,String.CASE_INSENSITIVE_ORDER).thenComparing(e->e.id().toString()));entries=List.copyOf(all);var index=new HashMap<ResourceLocation,List<Recipe<?>>>();for(var recipe:mc.level.getRecipeManager().getRecipes()){try{var result=recipe.getResultItem(mc.level.registryAccess());if(!result.isEmpty())index.computeIfAbsent(ForgeRegistries.ITEMS.getKey(result.getItem()),k->new ArrayList<>()).add(recipe);}catch(RuntimeException ignored){/* Dynamic recipes can require a live container; leave to JEI. */}}recipes=index;}loadFavorites();return entries;}
    private static int category(ItemStack stack,String path){
        var item=stack.getItem();
        if(!(item instanceof BlockItem)){
            if(item instanceof ArmorItem||item instanceof ElytraItem||item instanceof ShieldItem||stack.is(ARMOR_TAG))return ARMOR;
            if(item instanceof SwordItem||item instanceof AxeItem||item instanceof ProjectileWeaponItem||item instanceof TridentItem||WEAPON_TAGS.stream().anyMatch(stack::is))return WEAPONS;
            // Conservative fallback for addon weapons whose category lives in a combat capability.
            if(ADDON_WEAPON_NAME.matcher(path).matches())return WEAPONS;
            return ALL;
        }
        if(path.contains("door")||path.contains("window")||path.contains("shutter"))return 4;if(path.contains("roof")||path.contains("gutter"))return 5;if(path.contains("chair")||path.contains("table")||path.contains("cabinet")||path.contains("shelf")||path.contains("sofa")||path.contains("bed")||path.contains("desk")||path.contains("drawer"))return 6;if(path.contains("lamp")||path.contains("light")||path.contains("lantern")||path.contains("torch")||path.contains("candle"))return 7;if(path.contains("brick")||path.contains("tile")||path.contains("plank")||path.contains("wall")||path.contains("floor")||path.contains("slab")||path.contains("stairs"))return 8;if(path.contains("leaves")||path.contains("sapling")||path.contains("flower")||path.contains("bush")||path.contains("grass")||path.contains("vine"))return 9;return BLOCKS;
    }
    public static boolean matchesCategory(Entry entry,int category){return category==ALL||category==FAVORITES&&favorite(entry)||category==BLOCKS&&entry.stack().getItem() instanceof BlockItem||category!=BLOCKS&&category!=FAVORITES&&category==entry.category();}
    public static List<Recipe<?>> recipes(Entry entry){var list=recipes.getOrDefault(entry.id(),List.of());if(!entry.id().toString().equals("epicfight:skillbook")||!entry.stack().hasTag()||!entry.stack().getTag().contains("skill",net.minecraft.nbt.Tag.TAG_STRING))return list;String skill=entry.stack().getTag().getString("skill");var mc=Minecraft.getInstance();return list.stream().filter(r->{var result=r.getResultItem(mc.level.registryAccess());return result.hasTag()&&skill.equals(result.getTag().getString("skill"));}).toList();}
    public static boolean favorite(Entry entry){return favorites.contains(entry.id().toString());}
    public static void toggle(Entry entry){if(brokenFavorites)return;String id=entry.id().toString();if(!favorites.remove(id)&&favorites.size()<512)favorites.add(id);try{var file=FMLPaths.CONFIGDIR.get().resolve("drakomanico-construction-favorites.json");var tmp=file.resolveSibling(file.getFileName()+".tmp");Files.writeString(tmp,new Gson().toJson(favorites));try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException ex){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}}catch(java.io.IOException ex){br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("Could not save construction favorites: {}",ex.toString());}}
    private static void loadFavorites(){if(loaded)return;loaded=true;var file=FMLPaths.CONFIGDIR.get().resolve("drakomanico-construction-favorites.json");if(!Files.exists(file))return;try{var array=JsonParser.parseString(Files.readString(file)).getAsJsonArray();if(array.size()>512)throw new IllegalArgumentException();for(var value:array){String id=value.getAsString();if(ResourceLocation.tryParse(id)!=null)favorites.add(id);}}catch(Exception ex){favorites.clear();brokenFavorites=true;br.com.drakomanico.core.DrakomanicoCore.LOGGER.warn("Construction favorites protected; invalid file left intact");}}
}

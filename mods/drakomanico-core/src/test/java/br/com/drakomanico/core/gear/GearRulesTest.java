package br.com.drakomanico.core.gear;
import net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GearRulesTest {
    @Test void progressionIsBoundedAndDoesNotRaiseRarityForFree(){var d=new GearData(0,0,2,"none");assertEquals(1,d.level());d=d.gain(100);assertEquals(2,d.level());assertEquals(0,d.tier());assertEquals(4900,new GearData(4850,3,1,"frost").gain(100).xp());assertThrows(IllegalArgumentException.class,()->d0().gain(-1));}
    private GearData d0(){return new GearData(0,0,0,"none");}
    @Test void rarityRequiresWeaponLevelAndStopsAtSeven(){assertThrows(IllegalArgumentException.class,()->d0().ascend());assertEquals(1,new GearData(400,0,0,"none").ascend().tier());assertThrows(IllegalArgumentException.class,()->new GearData(4900,6,0,"none").ascend());}
    @Test void imbuingPreservesProgressAndReplacesOnlyRune(){var d=new GearData(1234,4,3,"ember");assertEquals(new GearData(1234,4,3,"frost"),d.imbue("frost"));assertThrows(IllegalArgumentException.class,()->d.imbue("admin"));}
    @Test void compressedNbtRoundtrip()throws Exception{var d=new GearData(1399,5,2,"guard");var path=java.nio.file.Files.createTempFile("drako-gear",".dat");try{NbtIo.writeCompressed(d.encode(),path.toFile());assertEquals(d,GearData.decode(NbtIo.readCompressed(path.toFile())));}finally{java.nio.file.Files.delete(path);}}
    @Test void unknownAndMalformedNbtAreRejectedWithoutMutation(){var tag=d0().encode();tag.putInt("schema",2);var before=tag.copy();assertThrows(IllegalArgumentException.class,()->GearData.decode(tag));assertEquals(before,tag);var broken=d0().encode();broken.putString("xp","infinite");assertThrows(IllegalArgumentException.class,()->GearData.decode(broken));}
    @Test void maximumStatsRemainFiniteAndPositive(){var d=new GearData(4900,6,3,"guard");assertEquals(50,d.level());assertTrue(GearRules.power(d)<=6.5);assertTrue(GearRules.armorBonus(d)<3.5);assertEquals(13,GearRules.stoneCost(d));}
    @Test void lootCapsFollowRpgLevelAndTopTierRequiresForging(){assertEquals(0,GearRules.lootTier(0,1));assertEquals(1,GearRules.lootTier(9999,1));assertEquals(5,GearRules.lootTier(9999,100));for(int roll=0;roll<10000;roll++)assertTrue(GearRules.lootTier(roll,100)<6);}
}

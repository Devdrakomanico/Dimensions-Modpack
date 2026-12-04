package br.com.drakomanico.core;
import br.com.drakomanico.core.client.ImpactSoundPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ImpactSoundPolicyTest {
    @Test void vanillaExplosionsAndWeaponSoundsRemainUntouched(){var p=new ImpactSoundPolicy();for(var id:new String[]{"minecraft:entity.generic.explode","slu:sword_hit","slu:gundyr_theme"}){assertTrue(p.allow(id,0,0,0,100000,0));assertTrue(p.allow(id,0,0,0,100000,1));}}
    @Test void duplicateImpactSuppressionIsLocalAndExpires(){var p=new ImpactSoundPolicy();String id="slu:jayce_cannon_explosion2";assertTrue(p.allow(id,1,1,1,10,1000));assertFalse(p.allow(id,1,1,1,10,1100));assertTrue(p.allow(id,9,1,1,10,1100));assertTrue(p.allow(id,1,1,1,10,1250));p.clear();assertTrue(p.allow(id,1,1,1,10,1251));}
    @Test void distantImpactDoesNotSuppressLaterNearbyPlayback(){var p=new ImpactSoundPolicy();String id="slu:thunder_attack";assertFalse(p.allow(id,0,0,0,49*49,1000));assertTrue(p.allow(id,0,0,0,48*48,1001));}
}

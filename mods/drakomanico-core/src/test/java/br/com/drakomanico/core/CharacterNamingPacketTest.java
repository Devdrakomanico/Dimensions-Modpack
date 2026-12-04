package br.com.drakomanico.core;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CharacterNamingPacketTest {
    @Test void accentedNameAndResultRoundTrip(){var b=new FriendlyByteBuf(Unpooled.buffer());try{var request=new RpgNetwork.NameRequest(17,"José das Brumas");request.encode(b);assertEquals(request,RpgNetwork.NameRequest.decode(b));b.clear();var result=new RpgNetwork.NameResult(17,true,"José das Brumas","Personagem salvo neste mundo.");result.encode(b);assertEquals(result,RpgNetwork.NameResult.decode(b));}finally{b.release();}}
    @Test void oversizedNameIsRejectedAtWireBoundary(){var b=new FriendlyByteBuf(Unpooled.buffer());try{b.writeVarInt(1);b.writeUtf("a".repeat(49));assertThrows(RuntimeException.class,()->RpgNetwork.NameRequest.decode(b));}finally{b.release();}}
}

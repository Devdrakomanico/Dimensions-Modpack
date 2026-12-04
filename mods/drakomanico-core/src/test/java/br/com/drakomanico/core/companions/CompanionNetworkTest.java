package br.com.drakomanico.core.companions;
import java.util.*;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompanionNetworkTest {
    @Test void requestsRejectOversizedOrInvalidInput(){
        assertThrows(IllegalArgumentException.class,()->new CompanionNetwork.Request(99,null,0,0,""));assertThrows(IllegalArgumentException.class,()->new CompanionNetwork.Request(0,null,0,-1,""));assertThrows(IllegalArgumentException.class,()->new CompanionNetwork.Request(0,null,0,0,"a".repeat(65)));
    }
    @Test void wireRoundtripIsBoundedAndCarriesNoEntityNbt(){
        var entries=new ArrayList<CompanionEntry>();for(int i=0;i<7;i++)entries.add(new CompanionEntry(UUID.randomUUID(),"m:"+"x".repeat(126),"🐉".repeat(48),false,false,false,13,20,i,400+i,1,true,UUID.randomUUID()));
        var data=new CompanionNetwork.Snapshot(true,UUID.randomUUID(),0,0,1024,1024,1024,false,false,4,"Ativo: +0.50 dano base","Ativo: +2.0% movimento",entries.get(0),entries.get(1),entries,"Olá","Luna");
        var b=new FriendlyByteBuf(Unpooled.buffer());try{data.encode(b);assertTrue(b.readableBytes()<8192);assertEquals(data,CompanionNetwork.Snapshot.decode(b));assertEquals(0,b.readableBytes());}finally{b.release();}
    }
    @Test void declaredPageCannotExceedSevenRecords(){
        var e=new CompanionEntry(UUID.randomUUID(),"minecraft:wolf","Luna",false,false,false,13,20);assertThrows(IllegalArgumentException.class,()->new CompanionNetwork.Snapshot(true,UUID.randomUUID(),0,0,8,8,24,false,false,4,"","",null,null,Collections.nCopies(8,e),"",""));
    }
}




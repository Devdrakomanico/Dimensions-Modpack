package br.com.drakomanico.core.companions;
import br.com.drakomanico.core.DrakomanicoCore;
import com.google.gson.JsonObject;
import java.nio.file.*;
import net.minecraft.gametest.framework.*;
import net.minecraftforge.fml.loading.FMLPaths;
/** Bounded diagnostic output only when the explicit disposable-server probe flag is enabled. */
public final class CompanionProbeReporter implements TestReporter {
    @Override public void onTestFailed(GameTestInfo info){record(info,false);}
    @Override public void onTestSuccess(GameTestInfo info){record(info,true);}
    private void record(GameTestInfo info,boolean success){
        var row=new JsonObject();row.addProperty("test",info.getTestName());row.addProperty("success",success);row.addProperty("runtimeMs",info.getRunTime());
        if(!success)row.addProperty("error",CompanionRules.clean(String.valueOf(info.getError()),400));
        DrakomanicoCore.LOGGER.info("DRAKO COMPANIONS RESULT: {}",row);
        try{Files.writeString(FMLPaths.GAMEDIR.get().resolve("companions-results.jsonl"),row+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);}
        catch(java.io.IOException ex){DrakomanicoCore.LOGGER.warn("Probe result file could not be written: {}",ex.toString());}
    }
}

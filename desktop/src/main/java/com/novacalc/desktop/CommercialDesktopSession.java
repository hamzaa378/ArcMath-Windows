package com.novacalc.desktop;

import com.novacalc.app.math.CommercialCalculator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;

/** Independent DJ/MJ state, backed by the original Android v4.21.1 engines. */
public final class CommercialDesktopSession {
    private final EnumMap<CommercialCalculator.Model,CommercialCalculator> sessions =
        new EnumMap<>(CommercialCalculator.Model.class);
    private final Path storage;
    public CommercialDesktopSession(Path folder) {
        storage=folder;
        for(CommercialCalculator.Model model:CommercialCalculator.Model.values()) {
            CommercialCalculator calc=new CommercialCalculator(model);
            sessions.put(model,calc);
            try {
                Path file=stateFile(model);
                if(Files.isRegularFile(file))calc.restoreState(Files.readString(file,StandardCharsets.UTF_8));
            }catch(IOException | IllegalArgumentException ignored){/* Bad session must not prevent app launch. */}
        }
    }
    private Path stateFile(CommercialCalculator.Model model){
        return storage.resolve(model.name()+".state");
    }
    public CommercialCalculator forModel(CommercialCalculator.Model model){
        if(model==null)throw new IllegalArgumentException("model");
        return sessions.get(model);
    }
    public void press(CommercialCalculator.Model model,String action){
        CommercialCalculator calculator=forModel(model);
        calculator.press(action);
        persist(model);
    }
    public void persist(CommercialCalculator.Model model){
        try {
            Files.createDirectories(storage);
            Path path=stateFile(model);
            Path temp=Files.createTempFile(storage,"novacalc-", ".state");
            try{
                Files.writeString(temp,forModel(model).saveState(),StandardCharsets.UTF_8);
                try{Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
                catch(java.nio.file.AtomicMoveNotSupportedException ex){
                    Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
                }
            }finally{Files.deleteIfExists(temp);}
        }catch(IOException ex){System.err.println("ArcMath Studio: commercial session not saved: "+ex.getMessage());}
    }
    public static Path defaultDirectory(){
        String isolated=System.getProperty("arcmath.userDataDir", "");
        if(!isolated.isBlank())return Path.of(isolated).toAbsolutePath().normalize().resolve("commercial");
        String home=System.getProperty("user.home", ".");
        return Path.of(home,".arcmathstudio","commercial");
    }
}

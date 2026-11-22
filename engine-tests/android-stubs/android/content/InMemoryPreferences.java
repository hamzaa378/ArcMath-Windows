package android.content;
import java.util.*;
/** Test-only SharedPreferences implementation for JVM UI-path replay. */
public final class InMemoryPreferences implements SharedPreferences {
    private final Map<String,Object> values=new HashMap<>();
    public String getString(String key,String fallback){Object v=values.get(key);return v instanceof String?(String)v:fallback;}
    public long getLong(String key,long fallback){Object v=values.get(key);return v instanceof Number?((Number)v).longValue():fallback;}
    public int getInt(String key,int fallback){Object v=values.get(key);return v instanceof Number?((Number)v).intValue():fallback;}
    public boolean getBoolean(String key,boolean fallback){Object v=values.get(key);return v instanceof Boolean?(Boolean)v:fallback;}
    public Editor edit(){return new Writer();}
    private final class Writer implements Editor {
        private final Map<String,Object> changed=new HashMap<>();private final Set<String> removed=new HashSet<>();
        public Editor putString(String k,String v){changed.put(k,v);return this;}
        public Editor putLong(String k,long v){changed.put(k,v);return this;}
        public Editor putInt(String k,int v){changed.put(k,v);return this;}
        public Editor putBoolean(String k,boolean v){changed.put(k,v);return this;}
        public Editor remove(String k){removed.add(k);return this;}
        public void apply(){for(String k:removed)values.remove(k);values.putAll(changed);}
        public boolean commit(){apply();return true;}
    }
}

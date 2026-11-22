package android.content;
public interface SharedPreferences {
    String getString(String key,String value);
    long getLong(String key,long value);
    int getInt(String key,int value);
    boolean getBoolean(String key,boolean value);
    Editor edit();
    interface Editor {
        Editor putString(String key,String value);
        Editor putLong(String key,long value);
        Editor putInt(String key,int value);
        Editor putBoolean(String key,boolean value);
        Editor remove(String key);
        void apply();
        boolean commit();
    }
}

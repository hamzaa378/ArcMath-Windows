package android.net; public final class Uri {private final String s;private Uri(String v){s=v;} public static Uri parse(String v){return new Uri(v);} @Override public String toString(){return s;}}

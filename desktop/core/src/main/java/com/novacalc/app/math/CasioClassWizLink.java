package com.novacalc.app.math;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;

/**
 * Strict envelope inspection for QR URLs captured from actual CASIO ClassWiz calculators.
 * This DOES NOT decode calculation opcodes, verify checksums, forge Casio identity,
 * or generate manufacturer-compatible payloads. Unrecognized formats fail closed.
 */
public final class CasioClassWizLink {
    private CasioClassWizLink() {}
    public static final int MAX_URL_LENGTH=8192;
    public static final String OFFICIAL_HOST="wes.casio.com";
    public static final class Inspection {
        public final String originalUrl;
        public final String route;
        public final Map<String,String> fields;
        public final int encodedCharacterCount;
        public final boolean secureTransport;
        private Inspection(String url, String route, Map<String,String> fields, int count, boolean secure) {
            this.originalUrl=url;this.route=route;
            this.fields=Collections.unmodifiableMap(new LinkedHashMap<>(fields));
            this.encodedCharacterCount=count;this.secureTransport=secure;
        }
        public boolean hasCommonEnvelope(){return fields.containsKey("I")&&fields.containsKey("M")&&fields.containsKey("S");}
        public String summary(){return "Official Casio domain: "+OFFICIAL_HOST+"\n"+
            "Route: "+route+"\nFields: "+fields.keySet()+"\nPayload characters: "+encodedCharacterCount+
            "\nTransport: "+(secureTransport?"HTTPS":"HTTP (legacy, not encrypted)")+"\n"+
            "Envelope: "+(hasCommonEnvelope()?"recognizable":"incomplete/unknown")+"\n"+
            "No calculation semantics, checksum or Casio service acceptance have been verified.";}
    }
    public static Inspection inspect(String text) {
        if(text==null||text.length()>MAX_URL_LENGTH)throw new IllegalArgumentException("Invalid QR URL length");
        String trimmed=text.trim();
        if(trimmed.length()<16||trimmed.length()>MAX_URL_LENGTH||containsControl(trimmed))
            throw new IllegalArgumentException("Invalid QR URL");
        URI url;
        try{url=URI.create(trimmed);}catch(RuntimeException e){throw new IllegalArgumentException("Malformed QR URL");}
        String scheme=url.getScheme();
        if(scheme==null||(!"http".equalsIgnoreCase(scheme)&&!"https".equalsIgnoreCase(scheme)))
            throw new IllegalArgumentException("Only official HTTP(S) ClassWiz URLs are accepted");
        if(url.getUserInfo()!=null||url.getFragment()!=null||url.getHost()==null||
           !OFFICIAL_HOST.equalsIgnoreCase(url.getHost())||url.getPort()!=-1)
            throw new IllegalArgumentException("QR URL must use the exact official Casio host");
        String path=url.getPath();
        if(!("/math/index.php".equals(path)||"/ncal/index.php".equals(path)||"/calc/index.php".equals(path)))
            throw new IllegalArgumentException("Unsupported ClassWiz route");
        String rawQuery=url.getRawQuery();
        if(rawQuery==null||!rawQuery.startsWith("q=")||rawQuery.indexOf('&')!=-1)
            throw new IllegalArgumentException("Expected a single q= ClassWiz payload");
        String payload;
        try{payload=URLDecoder.decode(rawQuery.substring(2),StandardCharsets.UTF_8);}catch(RuntimeException e){
            throw new IllegalArgumentException("Invalid URL-encoded ClassWiz payload");
        }
        if(payload.length()<4||payload.length()>7000||containsControl(payload))
            throw new IllegalArgumentException("Invalid ClassWiz payload length");
        String[] tokens=payload.trim().split("[+\\s]+",-1);
        if(tokens.length>24)throw new IllegalArgumentException("Too many ClassWiz field tokens");
        Map<String,String> fields=new LinkedHashMap<>();
        for(String token:tokens){
            if(!token.matches("[A-Z]-[A-Z0-9-]{1,6500}"))
                throw new IllegalArgumentException("Unknown ClassWiz field token");
            String key=token.substring(0,1),value=token.substring(2);
            if(fields.put(key,value)!=null)throw new IllegalArgumentException("Duplicate ClassWiz field "+key);
        }
        if(!fields.containsKey("I"))throw new IllegalArgumentException("Missing ClassWiz I- field");
        return new Inspection(trimmed,path,fields,payload.length(),"https".equalsIgnoreCase(scheme));
    }
    private static boolean containsControl(String value){
        for(int i=0;i<value.length();i++)if(value.charAt(i)<32||value.charAt(i)==127)return true;
        return false;
    }
}

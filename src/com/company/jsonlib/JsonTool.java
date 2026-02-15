package com.company.jsonlib;
import com.company.jsonlib.instrospectors.DesrialisationIntrospector;
import com.company.jsonlib.instrospectors.Introspector;
import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.StringTokenizer;

public class JsonTool {
    //Permettra d'éviter d'analyser un type 2x.
    // stocker ici les type rencontrés
    private HashMap<Class<?>, Introspector> introspectorHashMap;
    public JsonTool(){
        introspectorHashMap = new HashMap<>();
    }
    public String toJson(Object o){
        if (o == null) return "null";

        Class<?> type = o.getClass();

        // 1) chercher dans le cache
        Introspector cached = introspectorHashMap.get(type);

        // 2) si absent, créer + stocker
        SerialisationIntrospector serialize;
        if (cached == null) {
            serialize = new SerialisationIntrospector(o);
            introspectorHashMap.put(type, serialize);
        } else {
            if (cached instanceof SerialisationIntrospector) {
                serialize = (SerialisationIntrospector) cached;
            } else {
                serialize = new SerialisationIntrospector(o);
                introspectorHashMap.put(type, serialize);
            }
        }

        // 3) retourner le JSON
        return serialize.toJson(o);

    }

    /***
    Lire sur java tokenizer
    https://www.geeksforgeeks.org/stringtokenizer-class-in-java/
     ***/
    public <T>  T toDTO(String jsonString, Class<T> toType){

        StringTokenizer tokenizer = new StringTokenizer(jsonString, " ;,:{}");

        Introspector cached = introspectorHashMap.get(toType);
        DesrialisationIntrospector deserialize;
        if (cached == null) {
            try {
                T instance = toType.getDeclaredConstructor().newInstance();
                deserialize = new DesrialisationIntrospector(instance);
                introspectorHashMap.put(toType, deserialize);
            } catch (Exception e) {
                throw new RuntimeException("Cannot create instance of '" + toType.getName() + "'", e);
            }
        } else {   if (cached instanceof DesrialisationIntrospector) {
            deserialize = (DesrialisationIntrospector) cached;
        } else {
            try {
                T instance = toType.getDeclaredConstructor().newInstance();
                deserialize = new DesrialisationIntrospector(instance);
                introspectorHashMap.put(toType, deserialize);
            } catch (Exception e) {
                throw new RuntimeException("Cannot create instance of '" + toType.getName() + "'", e);
            }
        }
        }
        return deserialize.toDTO(jsonString, toType);
    }
}

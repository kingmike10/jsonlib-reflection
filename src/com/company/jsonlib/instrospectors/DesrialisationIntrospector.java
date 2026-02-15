package com.company.jsonlib.instrospectors;

import com.company.jsonlib.annotations.Ignore;
import com.company.jsonlib.fields.CollectionTypeFieldInfo;
import com.company.jsonlib.fields.FieldInfo;
import com.company.jsonlib.fields.ObjectTypeFieldInfo;
import com.company.jsonlib.fields.SimpleTypeFieldInfo;

import java.lang.reflect.Field;
import java.util.*;

public class DesrialisationIntrospector  extends Introspector  {


    private HashMap<String, FieldInfo> fieldByJsonName;

    public DesrialisationIntrospector(Object instance){
        // fill different inherited fields  by alysing the object
        dtoType = instance.getClass();

        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();
        fieldByJsonName = new HashMap<>();

        introspect();
    }

    public<T> T toDTO(String json, Class<T> dtoType){

        StringTokenizer tokenizer = new StringTokenizer(json, " \t\r\n,:{}[]\"", true);


        Object parsedRoot = readJsonValue(tokenizer);
        if (!(parsedRoot instanceof Map)) {
            throw new RuntimeException("JSON invalide pour un DTO : l'élément racine doit être un objet { ... }");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> jsonObject = (Map<String, Object>) parsedRoot;

        return buildFromMap(jsonObject, dtoType);

    }


    private void introspect() {
        Field[] fields = dtoType.getDeclaredFields();

        for (Field f : fields) {
            f.setAccessible(true);

            if (f.isAnnotationPresent(Ignore.class)) {
                continue;
            }

            Class<?> t = f.getType();
            FieldInfo info;

            if (t.isArray() || Collection.class.isAssignableFrom(t)) {
                info = new CollectionTypeFieldInfo(f);
                collectionFields.add(info);
            }
            else if (isSimpleType(t)) {
                info = SimpleTypeFieldInfo.create(f);
                simpleFiels.add(info);
            }
            else {
                info = ObjectTypeFieldInfo.create(f);
                objectFields.add(info);
            }

            // nom JSON
            fieldByJsonName.put(info.getName(), info);
        }
    }

 // Crée une instance de type T à partir de la Map
    public <T> T buildFromMap(Map<String, Object> objMap, Class<T> type) {
        return buildObject(objMap, type);
    }

    // Crée une instance de type T et remplit ses champs à partir de la Map

    private <T> T buildObject(Map<String, Object> objMap, Class<T> type) {
        try {
            T instance = type.getDeclaredConstructor().newInstance();

            for (Map.Entry<String, Object> e : objMap.entrySet()) {
                String key = e.getKey();
                Object val = e.getValue();

                FieldInfo fi = fieldByJsonName.get(key);
                if (fi == null) {
                    // clé inconnue => ignorée
                    continue;
                }

             // on délègue à la catégorie via fillField
                fi.fillField(instance, val);
            }

            return instance;

        } catch (Exception ex) {
            throw new RuntimeException("Erreur création DTO: " + type.getName(), ex);
        }
    }

    // Lit une valeur JSON (objet, tableau, string, nombre, booléen, null)
    private Object readJsonValue(StringTokenizer tokenizer) {
        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (token.isEmpty() || token.equals(",") || token.equals(" ")) {
                continue;
            }

            if (token.equals("{")) {
                return readJsonObject(tokenizer);
            } else if (token.equals("[")) {
                return readJsonArray(tokenizer);
            } else if (token.equals("null")) {
                return null;
            } else if (token.equals("\"")) {
                return readJsonString(tokenizer); // on a déjà consommé le "
            } else if (token.equals("true") || token.equals("false")) {
                return Boolean.parseBoolean(token);
            } else {
                if (token.contains(".")) return Double.parseDouble(token);
                return Integer.parseInt(token);
            }
        }
        throw new RuntimeException("JSON invalide : fin inattendue");
    }

    // Lit un objet JSON { ... }
    private Map<String, Object> readJsonObject(StringTokenizer tokenizer) {
        Map<String, Object> obj = new HashMap<>();

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (token.isEmpty() || token.equals(",") || token.equals(" ")) {
                continue;
            }
            if (token.equals("}")) {
                break;
            }

            // clé doit commencer par "
            if (!token.equals("\"")) {
                throw new RuntimeException("JSON invalide : attendu une clé d'objet");
            }

            String key = readJsonString(tokenizer); // lit jusqu'au prochain "

            // attendre ':'
            String colon = tokenizer.nextToken().trim();
            while (colon.isEmpty() || colon.equals(" ")) {
                colon = tokenizer.nextToken().trim();
            }
            if (!colon.equals(":")) {
                throw new RuntimeException("JSON invalide : attendu ':' après la clé");
            }

            Object value = readJsonValue(tokenizer);
            obj.put(key, value);
        }
        return obj;
    }

// Lit un tableau JSON [ ... ]
    private List<Object> readJsonArray(StringTokenizer tokenizer) {
        List<Object> array = new ArrayList<>();

        while (tokenizer.hasMoreTokens()) {
            String token = tokenizer.nextToken().trim();
            if (token.isEmpty() || token.equals(",") || token.equals(" ")) {
                continue;
            }
            if (token.equals("]")) {
                break;
            }

            // Ici, on a déjà consommé le début d'une valeur.
            // On le traite comme si c’était un "premier token" :
            // - si c'est "{" => on délègue
            // - si c'est "[" => on délègue
            // - si c'est "\"" => string
            // - sinon => nombre/bool/null
            if (token.equals("{")) {
                array.add(readJsonObject(tokenizer));
            } else if (token.equals("[")) {
                array.add(readJsonArray(tokenizer));
            } else if (token.equals("\"")) {
                array.add(readJsonString(tokenizer));
            } else if (token.equals("null")) {
                array.add(null);
            } else if (token.equals("true") || token.equals("false")) {
                array.add(Boolean.parseBoolean(token));
            } else {
                if (token.contains(".")) array.add(Double.parseDouble(token));
                else array.add(Integer.parseInt(token));
            }
        }
        return array;
    }

// Lit une chaîne JSON (entre guillemets)
    private String readJsonString(StringTokenizer tokenizer) {
        String token = tokenizer.nextToken();

        // Si on reçoit un quote seul, on lit jusqu'au prochain quote
        if (token.equals("\"")) {
            String content = "";
            while (tokenizer.hasMoreTokens()) {
                String t = tokenizer.nextToken();
                if (t.equals("\"")) break;
                content += t;
            }
            return content;
        }

        token = token.trim();

        // Si on reçoit déjà le contenu (ex: name) à cause d'un flux bizarre,
        // on considère que c'est le début du contenu et on lit jusqu'au prochain quote.
        String content = token;

        while (tokenizer.hasMoreTokens()) {
            String t = tokenizer.nextToken();
            if (t.equals("\"")) break;
            content += t;
        }
        return content;
    }


}

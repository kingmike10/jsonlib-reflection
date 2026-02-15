package com.company.jsonlib.instrospectors;

import com.company.jsonlib.annotations.Ignore;
import com.company.jsonlib.fields.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;

public class SerialisationIntrospector extends Introspector {

    public SerialisationIntrospector(Object instance){
        // fill different inherited fields
        dtoType = instance.getClass();

        simpleFiels = new ArrayList<>();
        objectFields = new ArrayList<>();
        collectionFields = new ArrayList<>();

        introspect();
    }

    private void introspect() {
        Field[] fields = dtoType.getDeclaredFields();

        for (Field f : fields) {
            // rendre le champ accessible
            f.setAccessible(true);

          //on ignore les champs annotés avec @Ignore
            if (f.isAnnotationPresent(Ignore.class)) {
                continue;
            }

            Class<?> t = f.getType();

            // Collections / tableaux
            if (t.isArray() || Collection.class.isAssignableFrom(t)) {
                collectionFields.add(new CollectionTypeFieldInfo(f));
            }
            // Champs simples (inclut String)
            else if (isSimpleType(t)) {
                simpleFiels.add(SimpleTypeFieldInfo.create(f));
            }
            // Objet DTO
            else {
                objectFields.add(ObjectTypeFieldInfo.create(f));
            }
        }
    }


        //afficher selon la categorie du champ
    public String toJson(Object instance){
        String json = "{";

        // simples
        for (FieldInfo fi : simpleFiels) {
            json += fi.asJson(instance) + ",";
        }

        // objets
        for (FieldInfo fi : objectFields) {
            json += fi.asJson(instance) + ",";
        }

        // collections
        for (FieldInfo fi : collectionFields) {
            json += fi.asJson(instance) + ",";
        }

        // enlever la dernière virgule
        if (json.endsWith(",")) {
            json = json.substring(0, json.length() - 1);
        }

        json += "}";
        return json;
    }
}

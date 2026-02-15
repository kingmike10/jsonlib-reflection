package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.DesrialisationIntrospector;
import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Field;
import java.util.Map;

public class ObjectTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector;



    private Field field;

    private ObjectTypeFieldInfo(Field field){
        super(field);
        this.field = field;
        this.reflector = null;
    }


   //remplir le champ de l'instance avec la valeur donnée
   @Override
   public void fillField(Object instance, Object value) {
       try {
           // null
           if (value == null) {
               getField().set(instance, null);
               return;
           }

           if (!(value instanceof Map)) {
               throw new RuntimeException("Valeur attendue objet JSON pour '" + getName() + "'");
           }

           Class<?> type = getField().getType();

           // construire le sous DTO via DesrialisationIntrospector
           Object DTO = type.getDeclaredConstructor().newInstance();
           DesrialisationIntrospector sub =
                   new com.company.jsonlib.instrospectors.DesrialisationIntrospector(DTO);

           @SuppressWarnings("unchecked")
           Map<String, Object> subMap = (Map<String, Object>) value;

           Object built = sub.buildFromMap(subMap, (Class) type);
           getField().set(instance, built);

       } catch (Exception e) {
           throw new RuntimeException("Cannot fill object field '" + getName() + "'", e);
       }
   }


    //Pour créer une instance de ObjectTypeFieldInfo
    public static ObjectTypeFieldInfo create(Field field){
        return new ObjectTypeFieldInfo(field);
    }

    @Override
    protected String toJson(Object instance) {
        try {
            Object value = getField().get(instance);

            // null
            if (value == null) {
                return "\"" + getName() + "\":null";
            }

            // objet DTO -> sérialisation récursive (simple, ligne du cours)
            reflector = new SerialisationIntrospector(value);
            String objJson = reflector.toJson(value);

            return "\"" + getName() + "\":" + objJson;

        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot read field '" + getName() + "'", e);
        }
    }





}

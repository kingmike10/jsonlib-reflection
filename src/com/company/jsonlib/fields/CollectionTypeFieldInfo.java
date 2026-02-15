package com.company.jsonlib.fields;

import com.company.jsonlib.instrospectors.SerialisationIntrospector;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.List;

public class CollectionTypeFieldInfo extends FieldInfo {

    private SerialisationIntrospector reflector; // may be null for simple types


    public CollectionTypeFieldInfo(Field field){
        super(field);
    }

    Object getValue(Object instance){
        try {
            return getField().get(instance);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot read field '" + getName() + "'", e);
        }
    }


    @Override
    public String getName(){
        return super.getName();
    }




    @Override
    public void fillField(Object instance, Object value) {
        try {
            if (value == null) {
                getField().set(instance, null);
                return;
            }

            if (!(value instanceof java.util.List)) {
                throw new RuntimeException("Valeur attendue tableau JSON pour '" + getName() + "'");
            }

            java.util.List<?> list = (java.util.List<?>) value;
            Class<?> ft = getField().getType();

            Object built;

            // =========================
            // A) Tableau (T[])
            // =========================
            if (ft.isArray()) {
                Class<?> comp = ft.getComponentType();
                Object arr = java.lang.reflect.Array.newInstance(comp, list.size());

                for (int i = 0; i < list.size(); i++) {
                    Object elem = buildElement(comp, list.get(i));
                    java.lang.reflect.Array.set(arr, i, elem);
                }
                built = arr;
            }

            // =========================
            // B) Collection (List<T>)
            // =========================
            else {
                Class<?> elemType = getGenericElementType(getField());
                java.util.ArrayList<Object> result = new java.util.ArrayList<>();

                for (Object rawElem : list) {
                    if (elemType == null) {
                        result.add(rawElem);
                    } else {
                        result.add(buildElement(elemType, rawElem));
                    }
                }
                built = result;
            }

            getField().set(instance, built);

        } catch (Exception e) {
            throw new RuntimeException("Cannot fill collection field '" + getName() + "'", e);
        }
    }




    @Override
    protected String toJson(Object instance) {

        Object value = getValue(instance);
        if (value == null) {
            return "\"" + getName() + "\":null";
        }

        String json = "\"" + getName() + "\":[";

        // tableau
        if (getField().getType().isArray()) {
            int len = Array.getLength(value);
            for (int i = 0; i < len; i++) {
                Object elem = Array.get(value, i);
                json += elementToJson(elem) + ",";
            }
        }

        // collection
        else if (value instanceof Collection) {
            for (Object elem : (Collection<?>) value) {
                json += elementToJson(elem) + ",";
            }
        }

        else {
            // mauvaise classification
            throw new RuntimeException("Field '" + getName() + "' n'est ni un tableau ni une Collection.");
        }

        if (json.endsWith(",")) {
            json = json.substring(0, json.length() - 1);
        }
        json += "]";
        return json;

      }

      // Helpers
      private String elementToJson(Object elem) {
          if (elem == null) return "null";

          // String -> guillemets
          if (elem.getClass() == String.class) {
              return "\"" + elem + "\"";
          }

          // simples -> direct
          if (elem instanceof Number || elem instanceof Boolean) {
              return elem.toString();
          }

          // sinon -> DTO (récursif simple)
          reflector = new SerialisationIntrospector(elem);
          return reflector.toJson(elem);
      }

    private Object buildElement(Class<?> targetType, Object rawElem) {
        if (rawElem == null) return null;

        // simple
        if (isSimpleClass(targetType)) {
            return rawElem;
        }

        // DTO
        if (rawElem instanceof java.util.Map) {
            try {
                Object dummy = targetType.getDeclaredConstructor().newInstance();
                com.company.jsonlib.instrospectors.DesrialisationIntrospector sub =
                        new com.company.jsonlib.instrospectors.DesrialisationIntrospector(dummy);

                @SuppressWarnings("unchecked")
                java.util.Map<String, Object> subMap = (java.util.Map<String, Object>) rawElem;

                return sub.buildFromMap(subMap, (Class) targetType);

            } catch (Exception e) {
                throw new RuntimeException("Cannot build element DTO: " + targetType.getName(), e);
            }
        }

        return rawElem;
    }

    //Helpers
    private boolean isSimpleClass(Class<?> cls) {
        return cls.isPrimitive() ||
                cls == String.class ||
                Number.class.isAssignableFrom(cls) ||
                cls == Boolean.class ||
                cls == Character.class;
    }

    private Class<?> getGenericElementType(Field f) {
        java.lang.reflect.Type gt = f.getGenericType();
        if (!(gt instanceof java.lang.reflect.ParameterizedType)) return null;

        java.lang.reflect.Type[] args =
                ((java.lang.reflect.ParameterizedType) gt).getActualTypeArguments();

        if (args.length != 1) return null;
        return (args[0] instanceof Class) ? (Class<?>) args[0] : null;
    }
}





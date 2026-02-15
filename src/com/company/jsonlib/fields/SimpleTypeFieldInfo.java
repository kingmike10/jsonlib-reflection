package com.company.jsonlib.fields;

import java.lang.reflect.Field;

public class SimpleTypeFieldInfo extends FieldInfo {

    private SimpleTypeFieldInfo(Field field){
        super(field);
    }
    //Pour créer une instance de SimpleTypeFieldInfo
    public static SimpleTypeFieldInfo create(Field field){
        return new SimpleTypeFieldInfo(field);
    }


    @Override
    public void fillField(Object instance, Object value) {

        try {
            Field f = getField();//issu du parent
            Class<?> type = f.getType();
            Object converted = convert(value, type);
            f.set(instance, converted);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot set field '" + getName() + "'", e);
        }
    }

    @Override
    protected String toJson(Object instance) {


        try {
            Object value = getField().get(instance);

            // null
            if (value == null) {
                return "\"" + getName() + "\":null";
            }

            // String -> guillemets
            if (getField().getType() == String.class) {
                return "\"" + getName() + "\":\"" + value + "\"";
            }

            // sinon (int, double, boolean, etc.)
            return "\"" + getName() + "\":" + value;

        } catch (IllegalAccessException e) {
            throw new RuntimeException("Cannot read field '" + getName() + "'", e);
        }
    }

    //Helpers

    //Enleve les guillemets si la valeur est une chaîne de caractères entre guillemets
    private String unquoteIfNeeded(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }
    //Convertit la valeur en le type cible
    private Object convert(Object value, Class<?> targetType) {
        if (value == null) return null;

        String s = value.toString().trim();

        //null
        if (s.equals("null")) return null;

        //String
        if (targetType == String.class) {
            return unquoteIfNeeded(s);
        }

        //char et Character
        if (targetType == char.class || targetType == Character.class) {
            String u = unquoteIfNeeded(s);
            if (u.length() != 1)
                throw new IllegalArgumentException("Valeur non convertible en char: " + s);
            return u.charAt(0);
        }

        //Nombres
        if (targetType == int.class || targetType == Integer.class) return Integer.parseInt(s);
        if (targetType == long.class || targetType == Long.class) return Long.parseLong(s);
        if (targetType == double.class || targetType == Double.class) return Double.parseDouble(s);
        if (targetType == float.class || targetType == Float.class) return Float.parseFloat(s);
        if (targetType == short.class || targetType == Short.class) return Short.parseShort(s);
        if (targetType == byte.class || targetType == Byte.class) return Byte.parseByte(s);
        if (targetType == boolean.class || targetType == Boolean.class) return Boolean.parseBoolean(s);

        throw new IllegalArgumentException("Type non supporté pour la conversion: " + targetType.getName());
    }







}

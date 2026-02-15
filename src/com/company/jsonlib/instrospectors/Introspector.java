package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.FieldInfo;

import java.lang.reflect.Field;
import java.util.List;

public class Introspector  {
    protected Class<?> dtoType;
    protected List<FieldInfo> simpleFiels;
    protected List<FieldInfo> objectFields;
    protected List<FieldInfo> collectionFields;

    public boolean isSimpleType(Class<?> t) {
        if (t.isPrimitive()) return true;
        if (t == String.class) return true;

        return (t == Integer.class || t == Long.class || t == Double.class || t == Float.class
                || t == Short.class || t == Byte.class
                || t == Boolean.class || t == Character.class);
    }



}


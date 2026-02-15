package com.company.jsonlib.fields;

import com.company.jsonlib.annotations.FieldName;
import com.company.jsonlib.annotations.Ignore;
import java.lang.reflect.Field;


public abstract class FieldInfo {

    private String name;
    private FieldName overrideAnnotation;
    private Ignore ignoredAnnotation;

    private Field field;

    public FieldInfo(Field field){
        this.field = field;
        this.field.setAccessible(true); // accès aux champs privés du DTO
        this.overrideAnnotation = field.getAnnotation(FieldName.class);
        this.ignoredAnnotation  = field.getAnnotation(Ignore.class);

        // nom JSON (override si présent)
        this.name = (overrideAnnotation != null)
                ? overrideAnnotation.override()
                : field.getName();//le nom du chmap n'a pas été override
    }
    public String getName() {
        return name;
    }

    public Field getField() {
        return field;
    }

    //Creer l'acces a toJson
    public String asJson(Object instance) {
        return toJson(instance);
    }



    // Modifiable
    public   abstract void fillField(Object instance, Object value) ;

    protected abstract  String toJson(Object instance);


}

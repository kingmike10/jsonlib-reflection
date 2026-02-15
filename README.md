\# JSONLib – Java Reflection Serializer



JSONLib est une petite librairie Java développée dans le cadre du cours Concepts Avancees en Objet(INF1035).

Elle permet de sérialiser et désérialiser des objets Java en JSON en utilisant la Reflection.



\## Fonctionnalités



\- Sérialisation d’objets simples

\- Support des objets imbriqués

\- Support des collections et tableaux

\- Annotations personnalisées :

&nbsp; - @Ignore

&nbsp; - @FieldName

\- Cache d’introspection pour optimiser les performances



\## Structure du projet



\- jsonlib/  Cœur de la librairie

\- annotations/  Annotations personnalisées

\- fields/  Gestion des types de champs

\- introspectors/  Analyse des classes via Reflection

\- test/ → DTO et classe principale de test



\## Exemple d’utilisation



```java

JsonTool tool = new JsonTool();

String json = tool.toJson(object);

System.out.println(json);




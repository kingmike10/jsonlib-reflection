package com.company.test;

import com.company.jsonlib.JsonTool;

import java.util.ArrayList;
import java.util.List;

public class MainClass {

    public static void main(String[] args) {

        System.out.println("===== DÉBUT SCÉNARIO JSON =====\n");

        // SCÉNARIO 1 : ProgramDTO + tableau CoursDTO[]
        System.out.println("1) Création des DTO Java (ProgramDTO)");

        ProgramDTO p = new ProgramDTO();
        p.setName("Baccalauréat en informatique");
        p.setCode("BINF");// @FieldName attendu
        p.setDomain(1);
        p.setLimited(true);

        CoursDTO c1 = new CoursDTO();
        c1.setCode("INF1035");
        c1.setName("Concepts avancés objet");
        c1.setDescription("C# / Java / UML");
        c1.setMaxStudents(60); // @Ignore attendu

        CoursDTO c2 = new CoursDTO();
        c2.setCode("SIF1015");
        c2.setName("Systèmes d'exploitation");
        c2.setDescription("Processus et concurrence");
        c2.setMaxStudents(55); // @Ignore attendu

        p.setComposition(new CoursDTO[]{ c1, c2 });

        System.out.println("ProgramDTO et CoursDTO créés en mémoire\n");

        // 2) Sérialisation
        System.out.println("2) Sérialisation Java -> JSON (ProgramDTO)");

        JsonTool jt = new JsonTool();
        String jsonProgram = jt.toJson(p);

        System.out.println("JSON généré (ProgramDTO) :");
        System.out.println(jsonProgram);
        System.out.println();

        System.out.println("Observation attendue :");
        System.out.println("- le champ maxStudents (@Ignore) n'apparaît PAS");
        System.out.println("- le champ code utilise le nom @FieldName (ex: program_code)\n");

        // 3) Désérialisation
        System.out.println("3) Désérialisation JSON -> Java (ProgramDTO)");

        ProgramDTO pg = jt.toDTO(jsonProgram, ProgramDTO.class);

        System.out.println("Programme reconstruit :");
        System.out.println("Nom      : " + pg.getName());
        System.out.println("Code     : " + pg.getCode());
        System.out.println("Domaine  : " + pg.getDomain());
        System.out.println("Limité   : " + pg.isLimited());
        System.out.println();

        System.out.println("Cours offerts :");
        for (CoursDTO c : pg.getComposition()) {
            System.out.println("- Code         : " + c.getCode());
            System.out.println("  Nom          : " + c.getName());
            System.out.println("  Description  : " + c.getDescription());
            System.out.println("  Max étudiants: " + c.getMaxStudents() + " (doit être 0 car @Ignore)");
            System.out.println();
        }

        // SCÉNARIO 2 : StudentDTO +    List<CoursDTO>
        System.out.println("\n===== SCÉNARIO LIST (StudentDTO) =====\n");

        System.out.println("4) Création des DTO Java (StudentDTO)");

        StudentDTO s = new StudentDTO();
        s.setId(10);
        s.setFirstName("Michel");
        s.setLastName("Ngoumou");
        s.setAge(22);
        s.setGender("M");

        // On réutilise les cours
        List<CoursDTO> ins = new ArrayList<>();
        ins.add(c1);
        ins.add(c2);
        s.setInscriptions(ins);

        System.out.println("StudentDTO créé en mémoire\n");

        // 5) Sérialisation StudentDTO
        System.out.println("5) Sérialisation Java -> JSON (StudentDTO)");

        String jsonStudent = jt.toJson(s);

        System.out.println("JSON généré (StudentDTO) :");
        System.out.println(jsonStudent);
        System.out.println();

        System.out.println("Observation attendue :");
        System.out.println("- inscriptions doit être un tableau JSON [...]");
        System.out.println("- chaque élément doit être un objet JSON { ... }");
        System.out.println("- maxStudents (@Ignore) n'apparaît PAS\n");

        // 6) Désérialisation StudentDTO
        System.out.println("6) Désérialisation JSON -> Java (StudentDTO)");

        StudentDTO sg = jt.toDTO(jsonStudent, StudentDTO.class);

        System.out.println("Étudiant reconstruit :");
        System.out.println("Id        : " + sg.getId());
        System.out.println("Prénom    : " + sg.getFirstName());
        System.out.println("Nom       : " + sg.getLastName());
        System.out.println("Âge       : " + sg.getAge());
        System.out.println("Genre     : " + sg.getGender());
        System.out.println();

        System.out.println("Inscriptions :");
        if (sg.getInscriptions() == null) {
            System.out.println("inscriptions est null (erreur)");
        } else {
            System.out.println("Nb cours : " + sg.getInscriptions().size());

            for (CoursDTO c : sg.getInscriptions()) {
                System.out.println("- Code         : " + c.getCode());
                System.out.println("  Nom          : " + c.getName());
                System.out.println("  Description  : " + c.getDescription());
                System.out.println("  Max étudiants: " + c.getMaxStudents() + " (doit être 0 car @Ignore)");
                System.out.println();
            }
        }
    }
}

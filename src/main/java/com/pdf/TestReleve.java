package com.pdf;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.classe.Student;
import com.model.Note;

public class TestReleve {
    public static void main(String[] args) throws Exception {
        Student s = new Student(1025, "Étudiant Exemple", "", "test@example.com",
                "Informatique", 2);
        List<Note> notes = List.of(
                new Note(1025, "Programmation", 3, 15),
                new Note(1025, "Probabilités", 3, 13),
                new Note(1025, "Réseaux", 3, 16));

        Files.write(Path.of("ReleveDeNotes.pdf"), new RelevePdfService().generer(s, 3, notes));
        System.out.println("PDF créé : ReleveDeNotes.pdf");
    }
}
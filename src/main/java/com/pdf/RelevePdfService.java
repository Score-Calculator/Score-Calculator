package com.pdf;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import com.classe.Student;
import com.model.Note;

public class RelevePdfService 
{

    private final PDFont normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private final PDFont gras = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    public byte[] generer(Student student, int semestre, List<Note> notes) throws IOException 
    {
        try (PDDocument document = new PDDocument()) 
        {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream contenu = new PDPageContentStream(document, page);

            // y = hauteur sur la page (0 est en BAS)
            float y = 780;
            ecrire(contenu, gras, 18, 180, y, "RELEVÉ DE NOTES");
            y -= 50;
            ecrire(contenu, normal, 12, 60, y, "Nom : " + student.getName());
            y -= 18;
            ecrire(contenu, normal, 12, 60, y, "Identifiant : " + student.getId());
            y -= 18;
            ecrire(contenu, normal, 12, 60, y, "Mention : " + student.getMention());
            y -= 18;
            ecrire(contenu, normal, 12, 60, y, "Niveau : " + student.getNiveau());
            y -= 18;
            ecrire(contenu, normal, 12, 60, y, "Semestre : S" + semestre);

            y -= 40;
            ecrire(contenu, gras, 12, 60, y, "Matière");
            ecrire(contenu, gras, 12, 420, y, "Note");
            y -= 8;
            contenu.moveTo(60, y);
            contenu.lineTo(535, y);
            contenu.stroke();
            y -= 20;

            for (Note note : notes) 
            {
                if (y < 60)  // plus de place : nouvelle page
                {
                    contenu.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    contenu = new PDPageContentStream(document, page);
                    y = 780;
                }
                ecrire(contenu, normal, 12, 60, y, note.getMatiere());
                ecrire(contenu, normal, 12, 420, y,
                        String.format(Locale.FRANCE, "%.2f / 20", note.getValue()));
                y -= 20;
            }
            contenu.close();

            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            document.save(sortie);
            return sortie.toByteArray();
        }
    }

    // Écrit une ligne de texte à la position (x, y)
    private void ecrire(PDPageContentStream contenu, PDFont police, int taille, float x, float y, String texte) throws IOException 
    {
        contenu.beginText();
        contenu.setFont(police, taille);
        contenu.newLineAtOffset(x, y);
        contenu.showText(texte);
        contenu.endText();
    }
}
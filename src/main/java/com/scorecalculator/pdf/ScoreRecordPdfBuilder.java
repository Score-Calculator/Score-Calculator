package com.scorecalculator.pdf;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Met en page la fiche individuelle de résultats. */
public class ScoreRecordPdfBuilder
{
    private final DateTimeFormatter dates =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE);

    /**
     * identite : libellé et valeur, dans l'ordre d'affichage.
     * semestres : numéro et lignes (UE, note, résultat).
     * moyennes : numéro du semestre et moyenne.
     * conclusion : moyenne générale et résultat final, ou liste vide.
     */
    public ByteArrayOutputStream build(String annee, Map<String, String> identite,
            Map<Integer, List<List<String>>> semestres, Map<Integer, String> moyennes,
            List<String> conclusion)
    {
        PdfPage page = new PdfPage();
        header(page, annee);
        Integer y = identity(page, identite);
        y = tables(page, y - 15, semestres, moyennes) - 40;

        for (String line : conclusion)
        {
            page.bold(40, y, 10, line);
            y = y - 16;
        }

        signature(page, y - 40);
        return new PdfDocument().build(page);
    }

    private void header(PdfPage page, String annee)
    {
        page.text(40, 800, 10, "UNIVERSITÉ D'ANTANANARIVO");
        page.text(40, 786, 10, "FACULTÉ DES SCIENCES");
        page.text(385, 793, 9, "Année universitaire : " + annee);
        page.bold(178, 735, 13, "FICHE INDIVIDUELLE DE RÉSULTATS");
        page.line(178, 731, 415, 731);
    }

    private Integer identity(PdfPage page, Map<String, String> identite)
    {
        Integer y = 695;

        for (Map.Entry<String, String> field : identite.entrySet())
        {
            page.text(40, y, 10, field.getKey() + " :");
            page.bold(200, y, 10, field.getValue());
            y = y - 16;
        }

        return y;
    }

    private Integer tables(PdfPage page, Integer top,
            Map<Integer, List<List<String>>> semestres, Map<Integer, String> moyennes)
    {
        List<Integer> widths = semestres.size() > 1
                ? List.of(117, 50, 30, 60)
                : List.of(255, 80, 60, 120);
        Integer x = 40;
        Integer lowest = top;

        for (Map.Entry<Integer, List<List<String>>> semestre : semestres.entrySet())
        {
            PdfTable table = new PdfTable(page, x, top, widths);
            table.header(List.of("Unité d'enseignement", "Épreuve écrite", "Sur",
                    "Résultat S" + semestre.getKey()));

            for (List<String> row : semestre.getValue())
            {
                table.row(List.of(row.get(0), row.get(1), "20", row.get(2)));
            }

            Integer y = table.bottom() - 18;
            page.bold(x, y, 10, "Moyenne semestre " + semestre.getKey() + " : "
                    + moyennes.get(semestre.getKey()) + " /20");

            lowest = Math.min(lowest, y);
            x = x + 258;
        }

        return lowest;
    }

    private void signature(PdfPage page, Integer y)
    {
        page.text(340, y, 10, "Fait à Antananarivo, le " + dates.format(LocalDate.now()));
        page.text(380, y - 17, 10, "Le Doyen de la Faculté");
    }
}
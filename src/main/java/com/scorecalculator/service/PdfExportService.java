package com.scorecalculator.service;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import com.scorecalculator.pdf.ScoreRecordPdfBuilder;

/** Prépare les données des PDF. */
public class PdfExportService
{
    private final ScoreRecordPdfBuilder builder;
    private final String anneeUniversitaire;

    public PdfExportService(ScoreRecordPdfBuilder builder, String anneeUniversitaire)
    {
        this.builder = builder;
        this.anneeUniversitaire = anneeUniversitaire;
    }

    public ByteArrayOutputStream scoreRecord(Map<String, String> identite,
            Map<Integer, List<List<String>>> semestres, Map<Integer, String> moyennes,
            List<String> conclusion)
    {
        return builder.build(anneeUniversitaire, identite, semestres, moyennes, conclusion);
    }
}
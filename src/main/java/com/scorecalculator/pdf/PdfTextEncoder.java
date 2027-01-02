package com.scorecalculator.pdf;

import java.nio.charset.Charset;

/** Échappe et encode le texte écrit dans le PDF. */
public class PdfTextEncoder
{
    private final Charset charset = Charset.forName("windows-1252");

    public String escape(String text)
    {
        return text.replace("\\", "\\\\")
                   .replace("(", "\\(")
                   .replace(")", "\\)")
                   .replace("\r", " ")
                   .replace("\n", " ");
    }

    public Charset charset()
    {
        return charset;
    }
}
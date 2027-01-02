package com.scorecalculator.pdf;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

/** Assemble une page au format de fichier PDF 1.4. */
public class PdfDocument
{
    private final PdfTextEncoder encoder = new PdfTextEncoder();

    public ByteArrayOutputStream build(PdfPage page)
    {
        String content = page.content();

        List<String> objects = List.of(
            "<< /Type /Catalog /Pages 2 0 R >>",
            "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>",
            font("Helvetica"),
            font("Helvetica-Bold"),
            "<< /Length " + content.getBytes(encoder.charset()).length + " >>\nstream\n"
                + content + "endstream");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(out, "%PDF-1.4\n");

        for (String object : objects)
        {
            offsets.add(out.size());
            write(out, offsets.size() + " 0 obj\n" + object + "\nendobj\n");
        }

        Integer xref = out.size();
        Integer count = objects.size() + 1;
        write(out, "xref\n0 " + count + "\n0000000000 65535 f \n");

        for (Integer offset : offsets)
        {
            write(out, String.format("%010d 00000 n \n", offset));
        }

        write(out, "trailer\n<< /Size " + count + " /Root 1 0 R >>\nstartxref\n"
                + xref + "\n%%EOF\n");
        return out;
    }

    private String font(String name)
    {
        return "<< /Type /Font /Subtype /Type1 /BaseFont /" + name
                + " /Encoding /WinAnsiEncoding >>";
    }

    private void write(ByteArrayOutputStream out, String text)
    {
        out.writeBytes(text.getBytes(encoder.charset()));
    }
}
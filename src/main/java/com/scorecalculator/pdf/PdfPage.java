package com.scorecalculator.pdf;

/** Instructions de dessin d'une page A4 (origine en bas à gauche). */
public class PdfPage
{
    private final PdfTextEncoder encoder = new PdfTextEncoder();
    private final StringBuilder content = new StringBuilder();

    public void text(Integer x, Integer y, Integer size, String value)
    {
        write("F1", x, y, size, value);
    }

    public void bold(Integer x, Integer y, Integer size, String value)
    {
        write("F2", x, y, size, value);
    }

    public void line(Integer x1, Integer y1, Integer x2, Integer y2)
    {
        content.append("0.5 w " + x1 + " " + y1 + " m " + x2 + " " + y2 + " l S\n");
    }

    public void rectangle(Integer x, Integer y, Integer width, Integer height)
    {
        content.append("0.5 w " + x + " " + y + " " + width + " " + height + " re S\n");
    }

    public String content()
    {
        return content.toString();
    }

    private void write(String font, Integer x, Integer y, Integer size, String value)
    {
        content.append("BT /" + font + " " + size + " Tf " + x + " " + y + " Td ("
                + encoder.escape(value) + ") Tj ET\n");
    }
}
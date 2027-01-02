package com.scorecalculator.pdf;

import java.util.ArrayList;
import java.util.List;

/** Tableau à bordures, avec retour à la ligne dans les cellules. */
public class PdfTable
{
    private final PdfPage page;
    private final Integer left;
    private final List<Integer> widths;
    private Integer top;

    public PdfTable(PdfPage page, Integer left, Integer top, List<Integer> widths)
    {
        this.page = page;
        this.left = left;
        this.top = top;
        this.widths = widths;
    }

    public void header(List<String> cells)
    {
        draw(cells, true);
    }

    public void row(List<String> cells)
    {
        draw(cells, false);
    }

    public Integer bottom()
    {
        return top;
    }

    private void draw(List<String> cells, Boolean isHeader)
    {
        List<List<String>> wrapped = new ArrayList<>();
        Integer lines = 1;

        for (String cell : cells)
        {
            List<String> parts = wrap(cell, (widths.get(wrapped.size()) - 6) / 4);
            wrapped.add(parts);
            lines = Math.max(lines, parts.size());
        }

        Integer height = lines * 10 + 6;
        Integer x = left;
        Integer column = 0;

        for (List<String> parts : wrapped)
        {
            page.rectangle(x, top - height, widths.get(column), height);
            Integer y = top - 11;

            for (String part : parts)
            {
                if (isHeader)
                {
                    page.bold(x + 3, y, 8, part);
                }
                else
                {
                    page.text(x + 3, y, 8, part);
                }
                y = y - 10;
            }

            x = x + widths.get(column);
            column = column + 1;
        }

        top = top - height;
    }

    private List<String> wrap(String text, Integer limit)
    {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String word : text.split(" "))
        {
            if (!current.isEmpty() && current.length() + word.length() + 1 > limit)
            {
                lines.add(current.toString());
                current.setLength(0);
            }
            if (!current.isEmpty())
            {
                current.append(' ');
            }
            current.append(word);
        }

        lines.add(current.toString());
        return lines;
    }
}
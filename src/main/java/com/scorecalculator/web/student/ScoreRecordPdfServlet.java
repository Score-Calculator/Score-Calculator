package com.scorecalculator.web.student;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.scorecalculator.service.PdfExportService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /student/record.pdf : télécharge le relevé de notes (module B).
 *
 * État : incomplet. La récupération des résultats attend :
 * - l'identification de l'étudiant connecté (SessionUser, module A) ;
 * - le contrôle des semestres autorisés (SemesterVisibilityService, module E) ;
 * - la lecture et le calcul des résultats (DAO, CalculationService, ResultService).
 */
public class ScoreRecordPdfServlet extends HttpServlet
{
    private final PdfExportService export;

    public ScoreRecordPdfServlet(PdfExportService export)
    {
        this.export = export;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException
    {
        Integer semester = readSemester(request);

        if (semester == null)
        {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Semestre invalide");
            return;
        }

        // TODO : identifier l'étudiant à partir de la session, jamais de l'URL.
        // TODO : vérifier que ce semestre lui est autorisé.
        // TODO : obtenir ses résultats, puis appeler export.scoreRecord(...) et send(...).
        response.sendError(HttpServletResponse.SC_NOT_IMPLEMENTED, "Pas encore disponible");
    }

    /** Lit le paramètre "semester" (1 à 10). Renvoie null s'il est absent ou invalide. */
    private Integer readSemester(HttpServletRequest request)
    {
        String value = request.getParameter("semester");

        if (value == null || !value.matches("[1-9]|10"))
        {
            return null;
        }

        return Integer.valueOf(value);
    }

    /** Envoie le PDF au navigateur sous forme de téléchargement. */
    private void send(HttpServletResponse response, ByteArrayOutputStream pdf)
            throws IOException
    {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"releve-de-notes.pdf\"");
        response.setHeader("Cache-Control", "no-store");
        response.setContentLength(pdf.size());
        pdf.writeTo(response.getOutputStream());
    }
}
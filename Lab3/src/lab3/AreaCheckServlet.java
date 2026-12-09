package lab3;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;

@WebServlet("/area-check")
public class AreaCheckServlet extends HttpServlet {
    @EJB
    private PointResultDAO dao;
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        long startTime = System.nanoTime();
        String[] xValues = request.getParameterValues("x");
        String[] yValues = request.getParameterValues("y");
        String[] rValues = request.getParameterValues("r");

        if (xValues == null || xValues.length != 1 ||
            yValues == null || yValues.length != 1 ||
            rValues == null || rValues.length != 1) {

            response.sendError(400, "Некорректный набор параметров!");
            return;
        }
        double x, y, r;
        try {
            x = Double.parseDouble(xValues[0]);
            y = Double.parseDouble(yValues[0]);
            r = Double.parseDouble(rValues[0]);

        } catch (NumberFormatException e) {
            response.sendError(400, "Параметры должны быть числами!");
            return;
        }
        if (!Double.isFinite(y)) {
            response.sendError(400, "Недопустимое значение Y!");
            return;
        }
        if (!Double.isFinite(r) || r < 0) {
            response.sendError(400, "Недопустимое значение R!");
            return;
        }
        if (!Double.isFinite(x)) {
            response.sendError(400, "Недопустимое значение X!");
            return;
        }

        boolean hit = check(x, y, r);
        long timestamp = Instant.now().getEpochSecond();
        double executionTime = (System.nanoTime() - startTime) / 1_000_000.0;
        PointResult result = new PointResult(x, y, r, hit, timestamp, executionTime);
        dao.save(result);

        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();
        printResultPage(out, result, request.getContextPath());
    }

    private static void printResultPage(PrintWriter out, PointResult point, String contextPath) {
    out.printf("""
            <!DOCTYPE html>
            <html lang="ru">
            <head>
                <meta charset="UTF-8">
                <title>Результат проверки</title>
                <link rel="stylesheet" href="%s/style.css">
            </head>
            <body>
                <div class="container">
                    <h2>Результат проверки точки</h2>

                    <table>
                        <tr>
                            <th>X</th>
                            <th>Y</th>
                            <th>R</th>
                            <th>Результат</th>
                        </tr>
                        <tr>
                            <td>%s</td>
                            <td>%s</td>
                            <td>%s</td>
                            <td>%s</td>
                        </tr>
                    </table>

                    <a href="%s/controller">Вернуться к форме</a>
                </div>
            </body>
            </html>
            """,
            contextPath,
            point.getX(),
            point.getY(),
            point.getR(),
            point.isHit() ? "Попадание" : "Промах",
            contextPath
    );
}
    private static boolean check(double x, double y, double r) {
    if (x >= 0 && y >= 0 && x * x + y * y <= r * r) {
        return true;
    }
    else if (x <= 0 && y >= 0 && x >= -r && y <= (x + r) / 2) {
        return true;
    }
    else if (x <= 0 && y <= 0 && x >= -r && y >= -r / 2) {
        return true;
    }
    else {
        return false;
    }
}
}

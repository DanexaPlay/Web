package lab3;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;

import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;

import java.util.Arrays;

@WebServlet("/controller")
public class ControllerServlet extends HttpServlet {
    @EJB
    private PointResultDAO dao;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getParameterValues("x") != null &&
        request.getParameter("y") != null &&
        request.getParameter("r") != null)
        {
            request.getRequestDispatcher("/area-check").forward(request, response);
        }
        else {
            request.setAttribute("history", dao.getAll());
            request.getRequestDispatcher("/WEB-INF/views/lab3.jsp").forward(request, response);
    }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {
        request.setAttribute("history", dao.getAll());
        request.getRequestDispatcher("/WEB-INF/views/lab3.jsp").forward(request, response);
    }
}
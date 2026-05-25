package servlets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/calc")
public class CalculatorServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        renderPage(out, null, null, request.getSession());
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String n1 = request.getParameter("number1");
        String n2 = request.getParameter("number2");
        String op = request.getParameter("op");

        String message = null;
        String lineForHistory = null;

        try {
            double a = parseNumber(n1);
            double b = parseNumber(n2);
            double result;

            switch (op) {
                case "+": result = a + b; break;
                case "-": result = a - b; break;
                case "*": result = a * b; break;
                case "/":
                    if (b == 0.0) throw new ArithmeticException("Division by zero");
                    result = a / b; break;
                default:
                    throw new IllegalArgumentException("Please choose an operation (+, -, *, /).");
            }

            NumberFormat nf = NumberFormat.getNumberInstance();
            nf.setMaximumFractionDigits(6);
            String resStr = nf.format(result);

            lineForHistory = nf.format(a) + " " + op + " " + nf.format(b) + " = " + resStr;

            HttpSession session = request.getSession();
            @SuppressWarnings("unchecked")
            List<String> history = (List<String>) session.getAttribute("history");
            if (history == null) {
                history = new ArrayList<>();
                session.setAttribute("history", history);
            }
            history.add(lineForHistory);

            renderPage(out, message, null, session);

        } catch (Exception e) {
            renderPage(out, null, "<span style='color:red'>" + e.getMessage() + "</span>", request.getSession());
        } finally {
            out.flush();
        }
    }

    private double parseNumber(String s) {
        if (s == null || s.trim().isEmpty()) {
            throw new IllegalArgumentException("Both numbers are required.");
        }
        return Double.parseDouble(s.trim());
    }

    private void renderPage(PrintWriter out, String resultHtml, String errorHtml, HttpSession session) {
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Simple Calculator</title></head><body>");
        out.println("<h2>SIMPLE CALCULATOR</h2>");

        if (errorHtml != null) out.println(errorHtml);
        if (resultHtml != null) out.println(resultHtml);

        out.println("<form method='post' action='calc'>");
        out.println("Enter the first number:<br>");
        out.println("<input type='text' name='number1'><br><br>");
        out.println("Enter the second number:<br>");
        out.println("<input type='text' name='number2'><br><br>");
        out.println("Choose the operation:<br><br>");
        out.println("<label><input type='radio' name='op' value='+'> add</label><br>");
        out.println("<label><input type='radio' name='op' value='-'> sub</label><br>");
        out.println("<label><input type='radio' name='op' value='*'> mul</label><br>");
        out.println("<label><input type='radio' name='op' value='/'> div</label><br><br>");
        out.println("<input type='submit' value='submit'>");
        out.println("</form>");

        // history section
        @SuppressWarnings("unchecked")
        List<String> history = (List<String>) session.getAttribute("history");
        if (history != null && !history.isEmpty()) {
            String latest = history.get(history.size() - 1);
            out.println("<hr>");
            out.println("<h3>The result of " + latest + "</h3>");

            out.println("<table border='1' cellpadding='5'>");
            out.println("<tr><th>first</th><th>operation</th><th>second</th><th>result</th></tr>");

            for (String record : history) {
                String[] parts = record.split(" ");
                if (parts.length == 5 && "=".equals(parts[3])) {
                    out.println("<tr>");
                    out.println("<td>" + parts[0] + "</td>");
                    out.println("<td>" + parts[1] + "</td>");
                    out.println("<td>" + parts[2] + "</td>");
                    out.println("<td>" + parts[4] + "</td>");
                    out.println("</tr>");
                }
            }

            out.println("</table>");
        }
        out.println("</body></html>");
    }
}

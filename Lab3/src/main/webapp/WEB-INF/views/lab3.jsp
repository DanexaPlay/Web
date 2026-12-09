<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.time.Instant" %>
<%@ page import="java.time.ZoneId" %>
<%@ page import="java.time.format.DateTimeFormatter" %>
<%@ page import="java.util.Locale" %>
<%@ page import="lab3.PointResult" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lab3</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>
    <div class="container">
        <header>
            <h1>Лыба Данил P3210 Вариант 43253</h1>
        </header>

        <canvas id="graph" width="600" height="600"></canvas>

        <div class="values">
            <form id="point-form" method="post" action="${pageContext.request.contextPath}/controller">

                <div class="xValue">
                    <label><input type="radio" name="x" value="-5" required> -5</label>
                    <label><input type="radio" name="x" value="-4"> -4</label>
                    <label><input type="radio" name="x" value="-3"> -3</label>
                    <label><input type="radio" name="x" value="-2"> -2</label>
                    <label><input type="radio" name="x" value="-1"> -1</label>
                    <label><input type="radio" name="x" value="0"> 0</label>
                    <label><input type="radio" name="x" value="1"> 1</label>
                    <label><input type="radio" name="x" value="2"> 2</label>
                    <label><input type="radio" name="x" value="3"> 3</label>
                    <p>Выберите X</p>
                </div>

                <div class="yValue">
                    <input type="text" id="y" name="y" placeholder="Выберите Y" required>
                </div>

                <div class="rValue">
                    <label><input type="radio" name="r" value="1" required> 1</label>
                    <label><input type="radio" name="r" value="2"> 2</label>
                    <label><input type="radio" name="r" value="3"> 3</label>
                    <label><input type="radio" name="r" value="4"> 4</label>
                    <label><input type="radio" name="r" value="5"> 5</label>
                    <p>Выберите R</p>
                </div>

                <button type="submit">Проверить</button>
            </form>
        </div>

        <div class="table">
            <table>
                <thead>
                    <tr>
                        <th>X</th>
                        <th>Y</th>
                        <th>R</th>
                        <th>Результат</th>
                        <th>Дата и время</th>
                        <th>Время выполнения</th>
                    </tr>
                </thead>
                    
<tbody id="results-body">
    <%
        List<PointResult> history =
                (List<PointResult>) request.getAttribute("history");

        if (history == null || history.isEmpty()) {
    %>
        <tr>
            <td colspan="6">История проверок пуста</td>
        </tr>
    <%
        } else {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("dd.MM.yyyy HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

            for (PointResult point : history) {
    %>
        <tr>
            <td><%= point.getX() %></td>
            <td><%= point.getY() %></td>
            <td><%= point.getR() %></td>
            <td><%= point.isHit() ? "Попадание" : "Промах" %></td>
            <td><%= formatter.format(Instant.ofEpochSecond(point.getTimestamp())) %></td>
            <td><%= String.format(Locale.US, "%.3f", point.getExecutionTime()) %> мс</td>
        </tr>
    <%
            }
        }
    %>

                </tbody>
            </table>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/lab3.js"></script>
</body>
</html>

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.*;
import java.util.*;

public class EmployeeServer {

    static EmployeeDAO dao = new EmployeeDAO();

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8082), 0
        );

        server.createContext("/", exchange -> {
            try {
                String path = exchange.getRequestURI().getPath();
                String method = exchange.getRequestMethod();

                // ADMIN LOGIN
                if (path.equals("/admin-login") && method.equals("POST")) {
                    Map<String,String> data = readForm(exchange);

                    boolean valid = AdminLogin.checkLogin(
                        data.getOrDefault("username", ""),
                        data.getOrDefault("password", "")
                    );

                    if (valid) {
                        exchange.getResponseHeaders().set(
                            "Location", "/dashboard.html"
                        );
                        exchange.sendResponseHeaders(303, -1);
                    } else {
                        send(exchange, 401,
                            "Invalid username or password",
                            "text/plain");
                    }
                    return;
                }

                // ADD EMPLOYEE
                if (path.equals("/api/employees") && method.equals("POST")) {
                    Map<String,String> d = readForm(exchange);

                    boolean ok = dao.addEmployee(
                        d.get("name"),
                        d.get("email"),
                        d.getOrDefault("phone", ""),
                        d.get("department"),
                        d.get("designation"),
                        Double.parseDouble(d.getOrDefault("salary", "0")),
                        d.getOrDefault("password", "")
                    );

                    send(exchange, ok ? 200 : 400,
                        ok ? "{\"message\":\"Employee added\"}" :
                        "{\"message\":\"Could not add employee\"}",
                        "application/json");
                    return;
                }

                // VIEW EMPLOYEES
                if (path.equals("/api/employees") && method.equals("GET")) {
                    List<Map<String,Object>> list = dao.viewEmployees();
                    send(exchange, 200, toJson(list), "application/json");
                    return;
                }

                // UPDATE EMPLOYEE
                if (path.equals("/api/employees") && method.equals("PUT")) {
                    Map<String,String> d = readForm(exchange);

                    boolean ok = dao.updateEmployee(
                        Integer.parseInt(d.get("id")),
                        d.get("name"),
                        d.get("email"),
                        d.getOrDefault("phone", ""),
                        d.get("department"),
                        d.get("designation"),
                        Double.parseDouble(d.getOrDefault("salary", "0"))
                    );

                    send(exchange, ok ? 200 : 400,
                        ok ? "{\"message\":\"Employee updated\"}" :
                        "{\"message\":\"Update failed\"}",
                        "application/json");
                    return;
                }

                // DELETE EMPLOYEE
                if (path.equals("/api/employees") && method.equals("DELETE")) {
                    String query = exchange.getRequestURI().getRawQuery();
                    Map<String,String> d = parse(query == null ? "" : query);

                    boolean ok = dao.deleteEmployee(
                        Integer.parseInt(d.get("id"))
                    );

                    send(exchange, ok ? 200 : 400,
                        ok ? "{\"message\":\"Employee deleted\"}" :
                        "{\"message\":\"Delete failed\"}",
                        "application/json");
                    return;
                }

                // WEBSITE FILES
                if (path.equals("/")) path = "/index.html";

                Path base = Paths.get("web").toAbsolutePath().normalize();
                Path file = base.resolve(path.substring(1)).normalize();

                if (!file.startsWith(base) ||
                    !Files.exists(file) || Files.isDirectory(file)) {
                    send(exchange, 404, "Page Not Found", "text/plain");
                    return;
                }

                byte[] content = Files.readAllBytes(file);
                String type = "text/html";

                if (path.endsWith(".css")) type = "text/css";
                if (path.endsWith(".js")) type = "application/javascript";

                exchange.getResponseHeaders().set(
                    "Content-Type", type + "; charset=UTF-8"
                );

                exchange.sendResponseHeaders(200, content.length);

                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(content);
                }

            } catch (Exception e) {
                e.printStackTrace();
                try {
                    send(exchange, 500,
                        "Server Error: " + e.getMessage(), "text/plain");
                } catch (Exception ignored) {}
            }
        });

        server.start();

        System.out.println("--------------------------------");
        System.out.println("Employee Management Server Started!");
        System.out.println("Website Link: http://localhost:8082");
        System.out.println("--------------------------------");
    }

    static Map<String,String> readForm(HttpExchange ex) throws Exception {
        String body = new String(
            ex.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );
        return parse(body);
    }

    static Map<String,String> parse(String body) throws Exception {
        Map<String,String> map = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] p = pair.split("=", 2);

            if (p.length == 2) {
                map.put(
                    URLDecoder.decode(p[0], "UTF-8"),
                    URLDecoder.decode(p[1], "UTF-8")
                );
            }
        }
        return map;
    }

    static void send(HttpExchange ex, int status,
                     String response, String type) throws Exception {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().set(
            "Content-Type", type + "; charset=UTF-8"
        );

        ex.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    static String toJson(List<Map<String,Object>> list) {
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < list.size(); i++) {
            if (i > 0) json.append(",");

            Map<String,Object> emp = list.get(i);
            json.append("{");

            int j = 0;

            for (Map.Entry<String,Object> entry : emp.entrySet()) {
                if (j++ > 0) json.append(",");

                json.append("\"").append(entry.getKey()).append("\":");

                Object value = entry.getValue();

                if (value instanceof Number) {
                    json.append(value);
                } else {
                    String s = String.valueOf(value)
                        .replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n");

                    json.append("\"").append(s).append("\"");
                }
            }
            json.append("}");
        }

        return json.append("]").toString();
    }
}
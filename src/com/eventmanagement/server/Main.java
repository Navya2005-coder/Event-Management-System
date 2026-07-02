package com.eventmanagement.server;

import com.eventmanagement.model.User;
import com.eventmanagement.model.Event;
import com.eventmanagement.model.Booking;
import com.eventmanagement.service.UserService;
import com.eventmanagement.service.EventService;
import com.eventmanagement.service.BookingService;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Main – Lightweight backend server using Java's built-in HttpServer.
 *
 * Why this approach (instead of Tomcat + Servlets):
 *   - No Tomcat installation needed
 *   - No web.xml / WAR packaging needed
 *   - Runs directly from VS Code terminal: `javac` then `java`
 *   - Still uses the SAME model/service classes (OOP layers untouched)
 *
 * Serves:
 *   - Static frontend files from /frontend  →  http://localhost:8080/
 *   - REST API endpoints                    →  http://localhost:8080/api/...
 */
public class Main {

    private static final int PORT = 8080;
    private static final UserService    userService    = new UserService();
    private static final EventService   eventService   = new EventService();
    private static final BookingService bookingService = new BookingService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // ── API routes ───────────────────────────────────────────────────
        server.createContext("/api/users",    Main::handleUsers);
        server.createContext("/api/events",   Main::handleEvents);
        server.createContext("/api/bookings", Main::handleBookings);

        // ── Static frontend files ──────────────────────────────────────
        server.createContext("/", Main::handleStatic);

        server.setExecutor(null);
        server.start();

        System.out.println("================================================");
        System.out.println(" EventHub server started!");
        System.out.println(" Open in browser: http://localhost:" + PORT + "/pages/index.html");
        System.out.println(" API base:        http://localhost:" + PORT + "/api/");
        System.out.println(" Press Ctrl+C to stop.");
        System.out.println("================================================");
    }

    // ====================================================================
    // STATIC FILE SERVING (serves the frontend/ folder)
    // ====================================================================
    private static void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/pages/index.html";

        // Map URL path to file inside the "frontend" directory
        Path filePath = Paths.get("frontend" + path).normalize();

        if (!Files.exists(filePath) || Files.isDirectory(filePath)) {
            sendText(ex, 404, "404 - File not found: " + path);
            return;
        }

        String contentType = guessContentType(filePath.toString());
        byte[] bytes = Files.readAllBytes(filePath);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static String guessContentType(String filename) {
        if (filename.endsWith(".html")) return "text/html; charset=UTF-8";
        if (filename.endsWith(".css"))  return "text/css; charset=UTF-8";
        if (filename.endsWith(".js"))   return "application/javascript; charset=UTF-8";
        if (filename.endsWith(".png"))  return "image/png";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        if (filename.endsWith(".svg"))  return "image/svg+xml";
        return "application/octet-stream";
    }

    // ====================================================================
    // USER ENDPOINTS  →  /api/users/...
    // ====================================================================
    private static void handleUsers(HttpExchange ex) throws IOException {
        setCors(ex);
        String method = ex.getRequestMethod();
        String path   = ex.getRequestURI().getPath().replaceFirst("/api/users", "");

        try {
            if ("OPTIONS".equals(method)) { ex.sendResponseHeaders(200, -1); return; }

            if ("POST".equals(method) && path.equals("/register")) {
                String body = readBody(ex);
                User user = new User();
                user.setName(field(body, "name"));
                user.setEmail(field(body, "email"));
                user.setPassword(field(body, "password"));
                user.setPhone(field(body, "phone"));
                int id = userService.registerUser(user);
                user.setId(id);
                sendJson(ex, 201, userJson(user, "user"));

            } else if ("POST".equals(method) && path.equals("/login")) {
                String body = readBody(ex);
                User user = userService.login(field(body, "email"), field(body, "password"), "user");
                if (user != null) sendJson(ex, 200, userJson(user, "user"));
                else sendJson(ex, 401, "{\"error\":\"Invalid credentials.\"}");

            } else if ("POST".equals(method) && path.equals("/admin-login")) {
                String body = readBody(ex);
                User user = userService.login(field(body, "email"), field(body, "password"), "admin");
                if (user != null) sendJson(ex, 200, userJson(user, "admin"));
                else sendJson(ex, 401, "{\"error\":\"Invalid admin credentials.\"}");

            } else if ("GET".equals(method) && path.equals("")) {
                List<User> users = userService.getAllUsers();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < users.size(); i++) {
                    sb.append(userJson(users.get(i), "user"));
                    if (i < users.size() - 1) sb.append(",");
                }
                sb.append("]");
                sendJson(ex, 200, sb.toString());

            } else if ("GET".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                User user = userService.getUserById(id);
                if (user != null) sendJson(ex, 200, userJson(user, "user"));
                else sendJson(ex, 404, "{\"error\":\"User not found.\"}");

            } else if ("PUT".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                String body = readBody(ex);
                User user = new User();
                user.setId(id);
                user.setName(field(body, "name"));
                user.setPhone(field(body, "phone"));
                boolean ok = userService.updateUser(user);
                sendJson(ex, ok ? 200 : 404, ok ? "{\"message\":\"Profile updated.\"}" : "{\"error\":\"Not found.\"}");

            } else if ("DELETE".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                boolean ok = userService.deleteUser(id);
                sendJson(ex, ok ? 200 : 404, ok ? "{\"message\":\"User deleted.\"}" : "{\"error\":\"Not found.\"}");

            } else {
                sendJson(ex, 404, "{\"error\":\"Endpoint not found.\"}");
            }
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"Database error: " + esc(e.getMessage()) + "\"}");
        }
    }

    // ====================================================================
    // EVENT ENDPOINTS  →  /api/events/...
    // ====================================================================
    private static void handleEvents(HttpExchange ex) throws IOException {
        setCors(ex);
        String method = ex.getRequestMethod();
        String fullPath = ex.getRequestURI().getPath();
        String query = ex.getRequestURI().getQuery();
        String path = fullPath.replaceFirst("/api/events", "");

        try {
            if ("OPTIONS".equals(method)) { ex.sendResponseHeaders(200, -1); return; }

            if ("GET".equals(method) && path.equals("/search")) {
                String q = queryParam(query, "q");
                String type = queryParam(query, "type");
                List<Event> results;
                if ("category".equalsIgnoreCase(type)) results = eventService.searchEventsByCategory(q);
                else if ("date".equalsIgnoreCase(type)) results = eventService.searchEvents(LocalDate.parse(q));
                else results = eventService.searchEvents(q);
                sendJson(ex, 200, eventsToJson(results));

            } else if ("GET".equals(method) && path.equals("")) {
                sendJson(ex, 200, eventsToJson(eventService.getAllEvents()));

            } else if ("GET".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                Event e = eventService.getEventById(id);
                if (e != null) sendJson(ex, 200, eventJson(e, eventService.getBookedCount(id)));
                else sendJson(ex, 404, "{\"error\":\"Event not found.\"}");

            } else if ("POST".equals(method) && path.equals("")) {
                String body = readBody(ex);
                Event event = parseEvent(body);
                int id = eventService.createEvent(event);
                event.setEventId(id);
                sendJson(ex, 201, eventJson(event, 0));

            } else if ("PUT".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                String body = readBody(ex);
                Event event = parseEvent(body);
                event.setEventId(id);
                boolean ok = eventService.updateEvent(event);
                sendJson(ex, ok ? 200 : 404, ok ? "{\"message\":\"Event updated.\"}" : "{\"error\":\"Not found.\"}");

            } else if ("DELETE".equals(method) && path.matches("/\\d+")) {
                int id = Integer.parseInt(path.substring(1));
                boolean ok = eventService.deleteEvent(id);
                sendJson(ex, ok ? 200 : 404, ok ? "{\"message\":\"Event deleted.\"}" : "{\"error\":\"Not found.\"}");

            } else {
                sendJson(ex, 404, "{\"error\":\"Endpoint not found.\"}");
            }
        } catch (IllegalArgumentException e) {
            sendJson(ex, 400, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"Database error: " + esc(e.getMessage()) + "\"}");
        }
    }

    // ====================================================================
    // BOOKING ENDPOINTS  →  /api/bookings/...
    // ====================================================================
    private static void handleBookings(HttpExchange ex) throws IOException {
        setCors(ex);
        String method = ex.getRequestMethod();
        String fullPath = ex.getRequestURI().getPath();
        String query = ex.getRequestURI().getQuery();
        String path = fullPath.replaceFirst("/api/bookings", "");

        try {
            if ("OPTIONS".equals(method)) { ex.sendResponseHeaders(200, -1); return; }

            if ("POST".equals(method) && path.equals("")) {
                String body = readBody(ex);
                int userId  = Integer.parseInt(field(body, "userId"));
                int eventId = Integer.parseInt(field(body, "eventId"));
                int bookingId = bookingService.bookEvent(userId, eventId);
                sendJson(ex, 201, "{\"bookingId\":" + bookingId + ",\"message\":\"Booking confirmed!\"}");

            } else if ("GET".equals(method) && path.startsWith("/user/")) {
                int userId = Integer.parseInt(path.substring(6));
                sendJson(ex, 200, bookingsToJson(bookingService.getUserBookings(userId)));

            } else if ("GET".equals(method) && path.equals("")) {
                sendJson(ex, 200, bookingsToJson(bookingService.getAllBookings()));

            } else if ("DELETE".equals(method) && path.matches("/\\d+")) {
                int bookingId = Integer.parseInt(path.substring(1));
                int userId = 0;
                String uidParam = queryParam(query, "userId");
                if (uidParam != null) userId = Integer.parseInt(uidParam);
                boolean ok = bookingService.cancelBooking(bookingId, userId);
                sendJson(ex, ok ? 200 : 404, ok ? "{\"message\":\"Booking cancelled.\"}" : "{\"error\":\"Not found.\"}");

            } else {
                sendJson(ex, 404, "{\"error\":\"Endpoint not found.\"}");
            }
        } catch (IllegalStateException e) {
            sendJson(ex, 409, "{\"error\":\"" + esc(e.getMessage()) + "\"}");
        } catch (NumberFormatException e) {
            sendJson(ex, 400, "{\"error\":\"Invalid ID.\"}");
        } catch (SQLException e) {
            sendJson(ex, 500, "{\"error\":\"Database error: " + esc(e.getMessage()) + "\"}");
        }
    }

    // ====================================================================
    // JSON SERIALIZATION HELPERS
    // ====================================================================
    private static String userJson(User u, String role) {
        return String.format(
            "{\"id\":%d,\"name\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\",\"role\":\"%s\"}",
            u.getId(), esc(u.getName()), esc(u.getEmail()),
            esc(u.getPhone() == null ? "" : u.getPhone()), role);
    }

    private static String eventJson(Event e, int booked) {
        return String.format(
            "{\"eventId\":%d,\"eventName\":\"%s\",\"category\":\"%s\"," +
            "\"eventDate\":\"%s\",\"venue\":\"%s\",\"capacity\":%d," +
            "\"booked\":%d,\"description\":\"%s\",\"createdBy\":%d}",
            e.getEventId(), esc(e.getEventName()), esc(e.getCategory()),
            e.getEventDate(), esc(e.getVenue()), e.getCapacity(),
            booked, esc(e.getDescription()), e.getCreatedBy());
    }

    private static String eventsToJson(List<Event> list) throws SQLException {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(eventJson(list.get(i), eventService.getBookedCount(list.get(i).getEventId())));
            if (i < list.size() - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    private static String bookingJson(Booking b) {
        return String.format(
            "{\"bookingId\":%d,\"userId\":%d,\"eventId\":%d," +
            "\"bookingDate\":\"%s\",\"status\":\"%s\"," +
            "\"userName\":\"%s\",\"eventName\":\"%s\",\"eventDate\":\"%s\"}",
            b.getBookingId(), b.getUserId(), b.getEventId(),
            b.getBookingDate(), b.getStatus(),
            esc(b.getUserName()), esc(b.getEventName()), esc(b.getEventDate()));
    }

    private static String bookingsToJson(List<Booking> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(bookingJson(list.get(i)));
            if (i < list.size() - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    private static Event parseEvent(String body) {
        Event e = new Event();
        e.setEventName(field(body, "eventName"));
        e.setCategory(field(body, "category"));
        String date = field(body, "eventDate");
        if (!date.isEmpty()) e.setEventDate(LocalDate.parse(date));
        e.setVenue(field(body, "venue"));
        String cap = field(body, "capacity");
        if (!cap.isEmpty()) e.setCapacity(Integer.parseInt(cap));
        e.setDescription(field(body, "description"));
        String cb = field(body, "createdBy");
        if (!cb.isEmpty()) e.setCreatedBy(Integer.parseInt(cb));
        return e;
    }

    // ====================================================================
    // LOW-LEVEL HTTP HELPERS
    // ====================================================================
    private static void setCors(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static String readBody(HttpExchange ex) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        InputStream is = ex.getRequestBody();
        byte[] chunk = new byte[1024];
        int n;
        while ((n = is.read(chunk)) != -1) buf.write(chunk, 0, n);
        return buf.toString(StandardCharsets.UTF_8);
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private static void sendText(HttpExchange ex, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    /** Extracts a string value for "key" from a flat JSON body (no external library needed). */
    private static String field(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return "";
        idx = json.indexOf(":", idx) + 1;
        while (idx < json.length() && json.charAt(idx) == ' ') idx++;
        if (idx < json.length() && json.charAt(idx) == '"') {
            int start = idx + 1, end = json.indexOf('"', start);
            return end == -1 ? "" : json.substring(start, end);
        }
        int end = json.indexOf(',', idx);
        if (end == -1) end = json.indexOf('}', idx);
        return end == -1 ? json.substring(idx).trim() : json.substring(idx, end).trim();
    }

    /** Extracts a query-string parameter, e.g. q=foo&type=bar */
    private static String queryParam(String query, String key) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                try { return java.net.URLDecoder.decode(kv[1], "UTF-8"); }
                catch (Exception e) { return kv[1]; }
            }
        }
        return null;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

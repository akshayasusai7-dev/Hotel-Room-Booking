package com.anudip.hotel;

import com.anudip.hotel.entity.*;
import com.anudip.hotel.service.HotelService;
import com.anudip.hotel.service.HotelServiceImpl;
import com.anudip.hotel.util.HibernateUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.hibernate.Session;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class HotelWebServer {

    private static final HotelService service = new HotelServiceImpl();
    private static String ADMIN_USER = "admin";
    private static String ADMIN_PASS = "admin123";
    private static final String ADMIN_TOKEN = "LUXESTAY_ADMIN_SECRET_2026";
    private static final int PORT = 8086;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Serve index.html (no-cache so updates load immediately)
        server.createContext("/", exchange -> {
            exchange.getResponseHeaders().set("Cache-Control", "no-store, no-cache, must-revalidate");
            exchange.getResponseHeaders().set("Pragma", "no-cache");
            try (InputStream is = HotelWebServer.class.getClassLoader().getResourceAsStream("index.html")) {
                if (is == null) {
                    sendResponse(exchange, 404, "text/plain", "index.html not found in src/main/resources");
                    return;
                }
                sendResponse(exchange, 200, "text/html", new String(is.readAllBytes(), StandardCharsets.UTF_8));
            }
        });

        // Admin Login
        server.createContext("/api/admin/login", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> params = parseForm(exchange);
                String user = params.getOrDefault("username", "").trim();
                String pass = params.getOrDefault("password", "");
                if (ADMIN_USER.equals(user) && ADMIN_PASS.equals(pass)) {
                    sendResponse(exchange, 200, "application/json", "{\"success\":true,\"token\":\"" + ADMIN_TOKEN + "\"}");
                } else {
                    sendResponse(exchange, 401, "application/json", "{\"success\":false,\"message\":\"Invalid Admin credentials!\"}");
                }
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed");
            }
        });

        // Change Admin Username & Password (ADMIN ONLY)
        server.createContext("/api/admin/credentials", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                if (!isAdmin(exchange)) {
                    sendResponse(exchange, 403, "text/plain", "Access Denied: Admin login required!");
                    return;
                }
                Map<String, String> params = parseForm(exchange);
                String currentPass = params.getOrDefault("currentPassword", "");
                String newUser = params.getOrDefault("newUsername", "").trim();
                String newPass = params.getOrDefault("newPassword", "").trim();

                if (!ADMIN_PASS.equals(currentPass)) {
                    sendResponse(exchange, 400, "text/plain", "Error: Current password is incorrect!");
                    return;
                }
                if (newUser.isEmpty() || newPass.length() < 4) {
                    sendResponse(exchange, 400, "text/plain", "Error: Username required & password must be at least 4 characters!");
                    return;
                }

                ADMIN_USER = newUser;
                ADMIN_PASS = newPass;
                sendResponse(exchange, 200, "text/plain", "Credentials updated! Please login again with new details.");
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed");
            }
        });

        // Add Room (ADMIN ONLY + DUPLICATE CHECK)
        server.createContext("/api/rooms", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                if (!isAdmin(exchange)) {
                    sendResponse(exchange, 403, "text/plain", "Access Denied: Admin login required!");
                    return;
                }
                Map<String, String> params = parseForm(exchange);
                String roomNumber = params.getOrDefault("roomNumber", "").trim();
                String roomType = params.getOrDefault("roomType", "AC").trim();

                if (roomNumber.isEmpty()) {
                    sendResponse(exchange, 400, "text/plain", "Error: Room number is required!");
                    return;
                }

                double price;
                try {
                    price = Double.parseDouble(params.getOrDefault("price", "").trim());
                } catch (NumberFormatException e) {
                    sendResponse(exchange, 400, "text/plain", "Error: Enter a valid price!");
                    return;
                }

                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Long count = session.createQuery(
                            "SELECT COUNT(r) FROM Room r WHERE LOWER(r.roomNumber) = LOWER(:rno)", Long.class)
                            .setParameter("rno", roomNumber)
                            .uniqueResult();
                    if (count != null && count > 0) {
                        sendResponse(exchange, 409, "text/plain", "Error: Room " + roomNumber + " already exists!");
                        return;
                    }
                }

                service.addRoom(roomNumber, roomType, price);
                sendResponse(exchange, 200, "text/plain", "Room added successfully!");
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed");
            }
        });

        // Available Rooms (HQL) - Public
        server.createContext("/api/rooms/available", exchange -> {
            List<Room> rooms = service.viewAvailableRooms();
            sendResponse(exchange, 200, "application/json", roomsToJson(rooms));
        });

        // Search Rooms by Price (HQL) - Public
        server.createContext("/api/rooms/search", exchange -> {
            Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
            double min = 0;
            double max = 999999;
            try {
                String minStr = query.getOrDefault("min", "0").trim();
                String maxStr = query.getOrDefault("max", "999999").trim();
                if (!minStr.isEmpty()) min = Double.parseDouble(minStr);
                if (!maxStr.isEmpty()) max = Double.parseDouble(maxStr);
            } catch (NumberFormatException e) {
                sendResponse(exchange, 400, "text/plain", "Error: Invalid price filter values!");
                return;
            }
            List<Room> rooms = service.searchRoomsByPrice(min, max);
            sendResponse(exchange, 200, "application/json", roomsToJson(rooms));
        });

        // Register Guest (ADMIN ONLY + VALIDATION + DUPLICATE CHECK) & List Guests
        server.createContext("/api/guests", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                if (!isAdmin(exchange)) {
                    sendResponse(exchange, 403, "text/plain", "Access Denied: Only Admin can register guests!");
                    return;
                }
                Map<String, String> params = parseForm(exchange);
                String name = params.getOrDefault("name", "").trim();
                String phone = params.getOrDefault("phone", "").replaceAll("[\\s-]", "");
                String proofType = params.getOrDefault("proofType", "Aadhaar").trim();
                String proofNumber = params.getOrDefault("proofNumber", "").replaceAll("[\\s-]", "").toUpperCase();

                String validationError = validateGuestDetails(name, phone, proofType, proofNumber);
                if (validationError != null) {
                    sendResponse(exchange, 400, "text/plain", validationError);
                    return;
                }

                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Long count = session.createQuery(
                            "SELECT COUNT(g) FROM Guest g WHERE g.phone = :phone", Long.class)
                            .setParameter("phone", phone)
                            .uniqueResult();
                    if (count != null && count > 0) {
                        sendResponse(exchange, 409, "text/plain", "Error: Guest with phone " + phone + " already exists!");
                        return;
                    }
                }

                try {
                    service.registerGuest(name, phone, proofType, proofNumber);
                    sendResponse(exchange, 200, "text/plain", "Guest registered successfully!");
                } catch (Exception e) {
                    sendResponse(exchange, 409, "text/plain", "Error: Guest or ID Proof already exists!");
                }
            } else {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    List<Guest> guests = session.createQuery("FROM Guest", Guest.class).list();
                    String json = "[" + guests.stream()
                            .map(g -> String.format("{\"id\":%d,\"name\":\"%s\",\"phone\":\"%s\"}",
                                    g.getId(), esc(g.getName()), esc(g.getPhone())))
                            .collect(Collectors.joining(",")) + "]";
                    sendResponse(exchange, 200, "application/json", json);
                }
            }
        });

        // Add Amenity (ADMIN ONLY + DUPLICATE CHECK) & List Amenities
        server.createContext("/api/amenities", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                if (!isAdmin(exchange)) {
                    sendResponse(exchange, 403, "text/plain", "Access Denied: Admin login required!");
                    return;
                }
                Map<String, String> params = parseForm(exchange);
                String amenityName = params.getOrDefault("name", "").trim();

                if (amenityName.isEmpty()) {
                    sendResponse(exchange, 400, "text/plain", "Error: Amenity name is required!");
                    return;
                }

                double cost;
                try {
                    cost = Double.parseDouble(params.getOrDefault("cost", "").trim());
                } catch (NumberFormatException e) {
                    sendResponse(exchange, 400, "text/plain", "Error: Enter a valid extra cost!");
                    return;
                }

                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Long count = session.createQuery(
                            "SELECT COUNT(a) FROM Amenity a WHERE LOWER(a.name) = LOWER(:aname)", Long.class)
                            .setParameter("aname", amenityName)
                            .uniqueResult();
                    if (count != null && count > 0) {
                        sendResponse(exchange, 409, "text/plain", "Error: Amenity '" + amenityName + "' already exists!");
                        return;
                    }
                }

                service.addAmenity(amenityName, cost);
                sendResponse(exchange, 200, "text/plain", "Amenity added successfully!");
            } else {
                List<Amenity> amenities = service.viewAllAmenities();
                String json = "[" + amenities.stream()
                        .map(a -> String.format("{\"id\":%d,\"name\":\"%s\",\"extraCost\":%.2f}",
                                a.getId(), esc(a.getName()), a.getExtraCost()))
                        .collect(Collectors.joining(",")) + "]";
                sendResponse(exchange, 200, "application/json", json);
            }
        });

        // Admin Booking (existing guestId) & List Bookings
        server.createContext("/api/bookings", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                synchronized (HotelWebServer.class) {
                    Map<String, String> params = parseForm(exchange);
                    int guestId;
                    int roomId;
                    int days;
                    try {
                        guestId = Integer.parseInt(params.getOrDefault("guestId", "").trim());
                        roomId = Integer.parseInt(params.getOrDefault("roomId", "").trim());
                        days = Integer.parseInt(params.getOrDefault("days", "1").trim());
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "text/plain", "Error: Select a valid guest, room, and nights!");
                        return;
                    }
                    if (days < 1) {
                        sendResponse(exchange, 400, "text/plain", "Error: Nights must be at least 1!");
                        return;
                    }

                    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                        Room room = session.get(Room.class, roomId);
                        if (room == null || !room.isAvailable()) {
                            sendResponse(exchange, 409, "text/plain", "Error: This room is already booked!");
                            return;
                        }
                        Long existing = session.createQuery(
                                "SELECT COUNT(b) FROM Booking b WHERE b.guest.id = :gid AND b.room.id = :rid", Long.class)
                                .setParameter("gid", guestId)
                                .setParameter("rid", roomId)
                                .uniqueResult();
                        if (existing != null && existing > 0) {
                            sendResponse(exchange, 409, "text/plain", "Error: Booking already exists!");
                            return;
                        }
                    }

                    List<Integer> amenityIds = new ArrayList<>();
                    String idsStr = params.getOrDefault("amenityIds", "");
                    if (!idsStr.isBlank()) {
                        for (String id : idsStr.split(",")) {
                            if (!id.trim().isEmpty()) {
                                amenityIds.add(Integer.parseInt(id.trim()));
                            }
                        }
                    }
                    service.bookRoom(guestId, roomId, days, amenityIds);
                    sendResponse(exchange, 200, "text/plain", "Room booked successfully!");
                }
            } else {
                List<Booking> bookings = service.viewAllBookings();
                String json = "[" + bookings.stream()
                        .map(b -> {
                            String ams = b.getAmenities().stream().map(Amenity::getName).collect(Collectors.joining(", "));
                            return String.format(
                                    "{\"id\":%d,\"guestName\":\"%s\",\"roomNumber\":\"%s\",\"checkInDate\":\"%s\",\"days\":%d,\"totalAmount\":%.2f,\"amenities\":\"%s\"}",
                                    b.getId(), esc(b.getGuest().getName()), esc(b.getRoom().getRoomNumber()),
                                    b.getCheckInDate(), b.getDays(), b.getTotalAmount(), esc(ams));
                        })
                        .collect(Collectors.joining(",")) + "]";
                sendResponse(exchange, 200, "application/json", json);
            }
        });

        // User Self-Booking (VALIDATES PHONE & ID PROOF, auto-registers guest if phone is new)
        server.createContext("/api/bookings/user", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                synchronized (HotelWebServer.class) {
                    Map<String, String> params = parseForm(exchange);
                    String guestName = params.getOrDefault("guestName", "").trim();
                    String phone = params.getOrDefault("phone", "").replaceAll("[\\s-]", "");
                    String proofType = params.getOrDefault("proofType", "Aadhaar").trim();
                    String proofNumber = params.getOrDefault("proofNumber", "").replaceAll("[\\s-]", "").toUpperCase();

                    String validationError = validateGuestDetails(guestName, phone, proofType, proofNumber);
                    if (validationError != null) {
                        sendResponse(exchange, 400, "text/plain", validationError);
                        return;
                    }

                    int roomId;
                    int days;
                    try {
                        roomId = Integer.parseInt(params.getOrDefault("roomId", "").trim());
                        days = Integer.parseInt(params.getOrDefault("days", "1").trim());
                    } catch (NumberFormatException e) {
                        sendResponse(exchange, 400, "text/plain", "Error: Select a valid room and nights!");
                        return;
                    }
                    if (days < 1) {
                        sendResponse(exchange, 400, "text/plain", "Error: Nights must be at least 1!");
                        return;
                    }

                    Guest guest;
                    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                        Room room = session.get(Room.class, roomId);
                        if (room == null || !room.isAvailable()) {
                            sendResponse(exchange, 409, "text/plain", "Error: This room is already booked!");
                            return;
                        }
                        guest = session.createQuery("FROM Guest g WHERE g.phone = :phone", Guest.class)
                                .setParameter("phone", phone)
                                .setMaxResults(1)
                                .uniqueResult();
                    }

                    if (guest == null) {
                        try {
                            service.registerGuest(guestName, phone, proofType, proofNumber);
                        } catch (Exception e) {
                            sendResponse(exchange, 409, "text/plain", "Error: Could not register guest (ID Proof may already exist)!");
                            return;
                        }
                        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                            guest = session.createQuery("FROM Guest g WHERE g.phone = :phone", Guest.class)
                                    .setParameter("phone", phone)
                                    .setMaxResults(1)
                                    .uniqueResult();
                        }
                    }

                    if (guest == null) {
                        sendResponse(exchange, 500, "text/plain", "Error: Could not save guest details.");
                        return;
                    }

                    try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                        Long existing = session.createQuery(
                                "SELECT COUNT(b) FROM Booking b WHERE b.guest.id = :gid AND b.room.id = :rid", Long.class)
                                .setParameter("gid", guest.getId())
                                .setParameter("rid", roomId)
                                .uniqueResult();
                        if (existing != null && existing > 0) {
                            sendResponse(exchange, 409, "text/plain", "Error: Booking already exists!");
                            return;
                        }
                    }

                    List<Integer> amenityIds = new ArrayList<>();
                    String idsStr = params.getOrDefault("amenityIds", "");
                    if (!idsStr.isBlank()) {
                        for (String id : idsStr.split(",")) {
                            if (!id.trim().isEmpty()) {
                                amenityIds.add(Integer.parseInt(id.trim()));
                            }
                        }
                    }
                    service.bookRoom(guest.getId(), roomId, days, amenityIds);
                    sendResponse(exchange, 200, "text/plain", "Room booked successfully!");
                }
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed");
            }
        });

        // Cancel Booking (ADMIN ONLY)
        server.createContext("/api/bookings/cancel", exchange -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                if (!isAdmin(exchange)) {
                    sendResponse(exchange, 403, "text/plain", "Access Denied: Only Admin can cancel bookings!");
                    return;
                }
                Map<String, String> params = parseForm(exchange);
                try {
                    int bookingId = Integer.parseInt(params.getOrDefault("bookingId", "").trim());
                    service.cancelBooking(bookingId);
                    sendResponse(exchange, 200, "text/plain", "Booking cancelled! Room is now available.");
                } catch (NumberFormatException e) {
                    sendResponse(exchange, 400, "text/plain", "Error: Invalid booking ID!");
                }
            } else {
                sendResponse(exchange, 405, "text/plain", "Method Not Allowed");
            }
        });

        // Total Bookings Count (HQL Aggregate)
        server.createContext("/api/bookings/count", exchange -> {
            sendResponse(exchange, 200, "text/plain", String.valueOf(service.getTotalBookingsCount()));
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Hotel Booking Website is running at: http://localhost:" + PORT);
    }

    private static String validateGuestDetails(String name, String phone, String proofType, String proofNumber) {
        if (name.isEmpty()) {
            return "Error: Full name is required!";
        }
        if (!phone.matches("[6-9][0-9]{9}")) {
            return "Error: Enter a valid 10-digit mobile number (starting with 6-9)!";
        }
        if ("Aadhaar".equalsIgnoreCase(proofType)) {
            if (!proofNumber.matches("[2-9][0-9]{11}")) {
                return "Error: Enter a valid 12-digit Aadhaar number (starting with 2-9)!";
            }
        } else if ("Passport".equalsIgnoreCase(proofType)) {
            if (!proofNumber.matches("[A-Z][0-9]{7}")) {
                return "Error: Enter a valid Passport number (1 letter + 7 digits)!";
            }
        } else if ("Driving License".equalsIgnoreCase(proofType)) {
            if (!proofNumber.matches("[A-Z]{2}[0-9]{13}")) {
                return "Error: Enter a valid 15-character Driving License number!";
            }
        } else if (proofNumber.length() < 6) {
            return "Error: Enter a valid ID Proof number!";
        }
        return null;
    }

    private static boolean isAdmin(HttpExchange exchange) {
        String token = exchange.getRequestHeaders().getFirst("X-Admin-Token");
        return ADMIN_TOKEN.equals(token);
    }

    private static String roomsToJson(List<Room> rooms) {
        return "[" + rooms.stream()
                .map(r -> String.format("{\"id\":%d,\"roomNumber\":\"%s\",\"roomType\":\"%s\",\"pricePerNight\":%.2f,\"available\":%b}",
                        r.getId(), esc(r.getRoomNumber()), esc(r.getRoomType()), r.getPricePerNight(), r.isAvailable()))
                .collect(Collectors.joining(",")) + "]";
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isBlank()) return map;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
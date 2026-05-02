package com.klef.fsad.exam;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class LocalhostServer {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        SessionFactory sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        runHibernateOperations(sessionFactory);

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", exchange -> showRestaurants(exchange, sessionFactory));
        server.setExecutor(null);
        server.start();

        System.out.println("Restaurant HQL demo is running at http://localhost:" + PORT);
        waitForRequests();
    }

    private static void waitForRequests() {
        Object lock = new Object();
        synchronized (lock) {
            try {
                lock.wait();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void runHibernateOperations(SessionFactory sessionFactory) {
        insertRestaurants(sessionFactory);
        updateRestaurantById(sessionFactory, 102, "Urban Tadka", "ACTIVE");
    }

    private static void insertRestaurants(SessionFactory sessionFactory) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            session.saveOrUpdate(new Restaurant(
                    101,
                    "Spice Garden",
                    LocalDate.now(),
                    "OPEN",
                    "Vijayawada",
                    "Indian",
                    4.5
            ));

            session.saveOrUpdate(new Restaurant(
                    102,
                    "Food Street",
                    LocalDate.now(),
                    "PENDING",
                    "Hyderabad",
                    "Multi Cuisine",
                    4.2
            ));

            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw exception;
        }
    }

    private static void updateRestaurantById(SessionFactory sessionFactory, int id, String name, String status) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Query<?> query = session.createQuery(
                    "update Restaurant r set r.name = :name, r.status = :status where r.id = :id"
            );
            query.setParameter("name", name);
            query.setParameter("status", status);
            query.setParameter("id", id);
            query.executeUpdate();

            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw exception;
        }
    }

    private static void showRestaurants(HttpExchange exchange, SessionFactory sessionFactory) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        List<Restaurant> restaurants;
        try (Session session = sessionFactory.openSession()) {
            restaurants = session.createQuery("from Restaurant", Restaurant.class).list();
        }

        String html = buildHtml(restaurants);
        byte[] response = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(response);
        }
    }

    private static String buildHtml(List<Restaurant> restaurants) {
        StringBuilder rows = new StringBuilder();

        for (Restaurant restaurant : restaurants) {
            rows.append("<tr>")
                    .append("<td>").append(restaurant.getId()).append("</td>")
                    .append("<td>").append(escape(restaurant.getName())).append("</td>")
                    .append("<td>").append(restaurant.getDate()).append("</td>")
                    .append("<td>").append(escape(restaurant.getStatus())).append("</td>")
                    .append("<td>").append(escape(restaurant.getLocation())).append("</td>")
                    .append("<td>").append(escape(restaurant.getCuisine())).append("</td>")
                    .append("<td>").append(restaurant.getRating()).append("</td>")
                    .append("</tr>");
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Restaurant HQL Demo</title>
                    <style>
                        body {
                            margin: 0;
                            font-family: Arial, sans-serif;
                            background: #f5f7fb;
                            color: #1f2937;
                        }
                        main {
                            max-width: 1000px;
                            margin: 40px auto;
                            padding: 0 20px;
                        }
                        h1 {
                            margin-bottom: 8px;
                            font-size: 30px;
                        }
                        p {
                            margin-top: 0;
                            color: #4b5563;
                        }
                        table {
                            width: 100%;
                            border-collapse: collapse;
                            background: #ffffff;
                            border: 1px solid #d9e0ea;
                        }
                        th, td {
                            padding: 12px 14px;
                            border-bottom: 1px solid #d9e0ea;
                            text-align: left;
                        }
                        th {
                            background: #e8eef7;
                        }
                        tr:last-child td {
                            border-bottom: 0;
                        }
                    </style>
                </head>
                <body>
                    <main>
                        <h1>Restaurant HQL Demo</h1>
                        <p>Database: fsadendexam | HQL update applied using named parameters.</p>
                        <table>
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Name</th>
                                    <th>Date</th>
                                    <th>Status</th>
                                    <th>Location</th>
                                    <th>Cuisine</th>
                                    <th>Rating</th>
                                </tr>
                            </thead>
                            <tbody>
                """ + rows + """
                            </tbody>
                        </table>
                    </main>
                </body>
                </html>
                """;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

package com.klef.fsad.exam;

import java.time.LocalDate;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

public class ClientDemo {

    public static void main(String[] args) {
        try (SessionFactory sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory()) {
            insertRestaurants(sessionFactory);
            updateRestaurantById(sessionFactory, 102, "Urban Tadka", "ACTIVE");
            displayRestaurants(sessionFactory);
        }
    }

    private static void insertRestaurants(SessionFactory sessionFactory) {
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Restaurant restaurant1 = new Restaurant(
                    101,
                    "Spice Garden",
                    LocalDate.now(),
                    "OPEN",
                    "Vijayawada",
                    "Indian",
                    4.5
            );

            Restaurant restaurant2 = new Restaurant(
                    102,
                    "Food Street",
                    LocalDate.now(),
                    "PENDING",
                    "Hyderabad",
                    "Multi Cuisine",
                    4.2
            );

            session.saveOrUpdate(restaurant1);
            session.saveOrUpdate(restaurant2);

            transaction.commit();
            System.out.println("Restaurant records inserted using persistent objects.");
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

            int rowsUpdated = query.executeUpdate();
            transaction.commit();

            System.out.println(rowsUpdated + " restaurant record(s) updated using HQL named parameters.");
        } catch (RuntimeException exception) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw exception;
        }
    }

    private static void displayRestaurants(SessionFactory sessionFactory) {
        try (Session session = sessionFactory.openSession()) {
            List<Restaurant> restaurants = session
                    .createQuery("from Restaurant", Restaurant.class)
                    .list();

            restaurants.forEach(System.out::println);
        }
    }
}

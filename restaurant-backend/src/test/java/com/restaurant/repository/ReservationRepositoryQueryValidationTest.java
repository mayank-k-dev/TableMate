package com.restaurant.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.restaurant.entity.Customer;
import com.restaurant.entity.DiningTable;
import com.restaurant.entity.MenuCategory;
import com.restaurant.entity.MenuItem;
import com.restaurant.entity.Reservation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.dialect.MySQLDialect;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Query;

class ReservationRepositoryQueryValidationTest {

  @Test
  void allReservationRepositoryJpqlQueriesValidateWithHibernateSession() {
    StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
        .applySetting(AvailableSettings.DIALECT, MySQLDialect.class.getName())
        .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
        .applySetting(AvailableSettings.HBM2DDL_AUTO, "none")
        .build();

    try (SessionFactory sessionFactory = new MetadataSources(registry)
        .addAnnotatedClass(Customer.class)
        .addAnnotatedClass(DiningTable.class)
        .addAnnotatedClass(MenuCategory.class)
        .addAnnotatedClass(MenuItem.class)
        .addAnnotatedClass(Reservation.class)
        .buildMetadata()
        .buildSessionFactory();
        var session = sessionFactory.openSession()) {

      List<String> queries = new ArrayList<>();
      for (Method method : ReservationRepository.class.getDeclaredMethods()) {
        Query annotation = method.getAnnotation(Query.class);
        if (annotation != null) {
          queries.add(annotation.value());
        }
      }

      assertThat(queries).hasSize(8);
      for (String jpql : queries) {
        assertThat(session.createQuery(jpql, Object[].class)).isNotNull();
      }
    } finally {
      StandardServiceRegistryBuilder.destroy(registry);
    }
  }
}

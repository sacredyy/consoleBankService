package org.bankservice.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

abstract class AbstractDAO {
    protected final EntityManagerFactory emf;
    protected final EntityManager em;

    public AbstractDAO() {
        this.emf = Persistence.createEntityManagerFactory("bankdb");
        this.em = emf.createEntityManager();
    }

    public void close() {
        em.close();
        emf.close();
    }
}

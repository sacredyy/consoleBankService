package org.bankservice.dao;

import jakarta.persistence.EntityTransaction;
import org.bankservice.entity.User;

import java.util.*;

public class UserDAO extends AbstractDAO{
    public UserDAO() {}

    public User saveUser(User user){
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(user);
            tx.commit();
        } catch (Exception ex) {
            tx.rollback();
        }
        return user;
    }

    public Optional<User> getUserById(UUID id){
        return Optional.ofNullable(em.find(User.class, id));
    }

    public List<User> getAllUsers(){
        return em.createQuery("select y from User y",  User.class).getResultList();
    }

}

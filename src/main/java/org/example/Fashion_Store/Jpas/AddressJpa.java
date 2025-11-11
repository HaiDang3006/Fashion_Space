package org.example.Fashion_Store.Jpas;

import org.example.Fashion_Store.Model.Address;
import org.example.Fashion_Store.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressJpa extends JpaRepository<Address, Integer> {

    List<Address> findByUser(User user);

    @Query("SELECT a FROM Address a WHERE a.defaults = true and a.user.id = :userId")
    Address findAddressByUser(@Param("userId") int userId);

}

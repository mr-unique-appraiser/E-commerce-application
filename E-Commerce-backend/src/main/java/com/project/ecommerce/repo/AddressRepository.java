package com.project.ecommerce.repo;

import com.project.ecommerce.entity.Address;
import com.project.ecommerce.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findAllByUser(User user);
    Address findByStreetAndCityAndStateAndCountryAndPincodeAndUser(String street,String city,String state,String country,String pincode,User user);
}

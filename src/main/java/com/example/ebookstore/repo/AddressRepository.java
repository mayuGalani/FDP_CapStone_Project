package com.example.ebookstore.repo;

import com.example.ebookstore.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserIdOrderById(Long userId);
    Optional<Address> findByIdAndUserId(Long id, Long userId);
}


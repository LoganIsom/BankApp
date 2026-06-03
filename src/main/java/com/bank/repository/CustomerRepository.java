package com.bank.repository;

import com.bank.model.Customer;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// MongoRepository<Customer, String>:
//   Customer → the document type this repository manages
//   String   → the type of the @Id field (MongoDB ObjectId stored as String)
//
// Spring Data generates all CRUD implementations at runtime.
// The derived query method below is translated to a MongoDB regex query automatically.
@Repository
public interface CustomerRepository extends MongoRepository<Customer, String> {

    // → db.customers.find({ name: { $regex: "keyword", $options: "i" } })
    List<Customer> findByNameContainingIgnoreCase(String name);
}

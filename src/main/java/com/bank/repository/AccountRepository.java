package com.bank.repository;

import com.bank.model.Account;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository extends MongoRepository<Account, String> {

    // → db.accounts.find({ customerId: "507f1f77bcf86cd799439011" })
    List<Account> findByCustomerId(String customerId);

    // → db.accounts.find({ customer.name: { $regex: "keyword", $options: "i" } })
    // Spring Data navigates the stored customerId to a separate collection lookup —
    // this works because Spring Data MongoDB supports cross-collection derived queries.
    List<Account> findByCustomer_NameContainingIgnoreCase(String name);
}

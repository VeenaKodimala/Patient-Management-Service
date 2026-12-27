package com.pms.billingservice.repo;

import com.pms.billingservice.model.BillingAccounts;
import org.hibernate.boot.jaxb.mapping.spi.JaxbPersistentAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillingRepo extends JpaRepository<BillingAccounts, Integer> {

}

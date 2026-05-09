package org.example.lab5_20223291.repository;

import org.example.lab5_20223291.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

}
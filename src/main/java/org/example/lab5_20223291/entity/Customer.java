package org.example.lab5_20223291.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "customer")

public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "El número de documento es obligatorio")
    @Column(name = "document", nullable = false, length = 11)
    private String document;

    @Pattern(regexp = "DNI|RUC", message = "El tipo debe ser DNI o RUC")
    @Column(name = "document_type", nullable = false, length = 10)
    private String documentType;


}
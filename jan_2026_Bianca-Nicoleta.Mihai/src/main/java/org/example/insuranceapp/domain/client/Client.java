package org.example.insuranceapp.domain.client;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.insuranceapp.domain.enums.ClientType;

@Entity
@Table(name = "client")
@Getter
@Setter
@NoArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "client_type", nullable = false, length = 20)
    private ClientType clientType;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String name;

    @NotBlank
    @Size(max = 30)
    @Column(nullable = false, length = 30, unique = true)
    private String identifier;

    @NotBlank
    @Email
    @Size(max = 200)
    @Column(length = 200, unique = true)
    private String email;

    @NotBlank
    @Size(max = 50)
    @Column(length = 50, unique = true)
    private String phone;

    @Size(max = 255)
    @Column(name = "address_line", length = 255)
    private String addressLine;
}

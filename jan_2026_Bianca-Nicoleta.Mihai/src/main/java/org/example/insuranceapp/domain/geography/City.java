package org.example.insuranceapp.domain.geography;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "city", uniqueConstraints = @UniqueConstraint(name = "uq_city_county_name", columnNames = {"county_id", "name"}))
@Getter
@Setter
@NoArgsConstructor
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "county_id", nullable = false, foreignKey = @ForeignKey(name = "fk_city_county"))
    private County county;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String name;
}

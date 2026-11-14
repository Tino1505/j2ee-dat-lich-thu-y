package com.cuncung.entity;

import com.cuncung.entity.enums.PetGender;
import com.cuncung.entity.enums.Species;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

/**
 * Bảng 15/23: product_pet_details – Thông tin riêng của thú cưng đang bán (1-1 với products loại PET).
 */
@Entity
@Table(name = "product_pet_details")
@Getter
@Setter
@NoArgsConstructor
public class ProductPetDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(name = "species", nullable = false, length = 20)
    private Species species;

    @Nationalized
    @Column(name = "breed", nullable = false, length = 100)
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 10)
    private PetGender gender;

    @Column(name = "age_months", nullable = false)
    private Integer ageMonths;

    @Nationalized
    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "vaccinated", nullable = false)
    private boolean vaccinated = false;

    @Column(name = "dewormed", nullable = false)
    private boolean dewormed = false;

    @Nationalized
    @Column(name = "health_note", length = 500)
    private String healthNote;
}


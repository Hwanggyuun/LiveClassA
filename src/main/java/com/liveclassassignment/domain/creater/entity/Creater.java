package com.liveclassassignment.domain.creater.entity;

import com.liveclassassignment.domain.auth.entity.AuthRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "creaters")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Creater {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuthRole role = AuthRole.CREATER;

    public Creater(String name, String email) {
        this.name = name;
        this.email = email;
        this.role = AuthRole.CREATER;
    }
}

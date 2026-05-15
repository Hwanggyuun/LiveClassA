package com.liveclassassignment.domain.classes.entity;

import com.liveclassassignment.domain.creater.entity.Creater;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "classes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LiveClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creater_id", nullable = false)
    private Creater creater;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private LocalDate enrollmentStartDate;

    @Column(nullable = false)
    private LocalDate enrollmentEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClassStatus status = ClassStatus.DRAFT;

    public LiveClass(
            Creater creater,
            String title,
            String description,
            BigDecimal price,
            int capacity,
            LocalDate enrollmentStartDate,
            LocalDate enrollmentEndDate
    ) {
        this.creater = creater;
        this.title = title;
        this.description = description;
        this.price = price;
        this.capacity = capacity;
        this.enrollmentStartDate = enrollmentStartDate;
        this.enrollmentEndDate = enrollmentEndDate;
        this.status = ClassStatus.DRAFT;
    }

    public void open() {
        this.status = ClassStatus.OPEN;
    }

    public void close() {
        this.status = ClassStatus.CLOSED;
    }
}

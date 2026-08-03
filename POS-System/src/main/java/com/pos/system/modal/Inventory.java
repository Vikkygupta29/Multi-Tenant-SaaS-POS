package com.pos.system.modal;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Inventory {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    @ManyToOne
    private Product product;

    @ManyToOne
    private Branch branch;
    @Column(nullable = false)
    private Integer quantity;


    private LocalDateTime lastUpdate;
    @PreUpdate
    @PrePersist
    protected void uonUpdate(){
        lastUpdate= LocalDateTime.now();
    }


}

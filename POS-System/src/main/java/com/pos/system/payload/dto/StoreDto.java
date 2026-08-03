package com.pos.system.payload.dto;

import com.pos.system.domain.StoreStatus;
import com.pos.system.modal.StoreContact;
import com.pos.system.modal.User;
import jakarta.persistence.Column;
import jakarta.persistence.OneToOne;
import lombok.Data;

import java.time.LocalDateTime;


@Data
public class StoreDto {

    private Long id;

    private String brand;

    private UserDto storeAdmin;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private String description;
    private String storeType;

    private StoreStatus status;

    private StoreContact contact;

}

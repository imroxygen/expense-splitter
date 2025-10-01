package com.spilt_money.expense_splitter.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class GroupDto {
    private Long id;

    @NotNull(message = "Group name cannot be null")
    private String name;
    @NotNull(message = "Creator ID cannot be null")
    private Long creatorId;
    @NotEmpty(message = "Member IDs cannot be empty")
    private List<Long> memberIds;
}

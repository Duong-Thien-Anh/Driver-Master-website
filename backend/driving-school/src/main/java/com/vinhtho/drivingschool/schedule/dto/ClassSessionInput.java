package com.vinhtho.drivingschool.schedule.dto;

import java.util.UUID;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public record ClassSessionInput(
        @NotNull UUID courseId,
        @NotNull LocalDate startDate,
        @NotBlank @Size(max=160) String location,
        @NotNull @Positive Integer capacity,
        @NotNull @Pattern(regexp="OPEN|CLOSED") String status) {}

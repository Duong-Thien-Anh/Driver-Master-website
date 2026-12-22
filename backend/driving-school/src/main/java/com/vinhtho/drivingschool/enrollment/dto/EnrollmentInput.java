package com.vinhtho.drivingschool.enrollment.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record EnrollmentInput(@NotNull UUID courseId, UUID classSessionId,
        @NotBlank @Size(min=2,max=100) String fullName,
        @NotNull @Pattern(regexp="0[0-9]{9}") String phone,
        @Email @Size(max=254) String email, @Size(max=1500) String note) {
    public EnrollmentInput {
        if (phone != null) phone = phone.replaceAll("[ .-]", "").replaceFirst("^(?:\\+84|84)", "0");
        if (fullName != null) fullName = fullName.strip();
    }
}

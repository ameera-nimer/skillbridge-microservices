package com.skillbridge.user.dto;

import java.time.*;

public record UserResponse(Long id, String fullName, String email, String role, String fieldOfExpertise, Boolean active) {}

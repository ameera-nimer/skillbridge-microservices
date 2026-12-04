package com.skillbridge.user.dto;

import java.time.*;

public record LoginRequest(String email, String password) {}

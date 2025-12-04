package com.kaabuydev.kaabuy.Services;

import com.kaabuydev.kaabuy.DTO.Authentication.LoginRequest;
import com.kaabuydev.kaabuy.DTO.Authentication.LoginResponse;
import com.kaabuydev.kaabuy.DTO.Authentication.RegisterRequest;
import com.kaabuydev.kaabuy.Models.Staff;
import com.kaabuydev.kaabuy.Repositories.StaffRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final StaffRepository staffRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;

    public AuthService(StaffRepository staffRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenService jwtTokenService,
                       AuthenticationManager authenticationManager) {
        this.staffRepository = staffRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.authenticationManager = authenticationManager;
    }

    public Staff register(RegisterRequest request) {
        if (staffRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        Staff staff = new Staff();
        staff.setUsername(request.getUsername());
        staff.setPassword(passwordEncoder.encode(request.getPassword()));
        staff.setFirstName(request.getFirstName());
        staff.setLastName(request.getLastName());
        staff.setStoreName(request.getStoreName());
        // Automatically set role to OWNER for all registrations
        staff.setRole("OWNER");

        return staffRepository.save(staff);
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Staff staff = staffRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtTokenService.generateToken(authentication);

        return new LoginResponse(
                token,
                staff.getStaffId(),
                staff.getUsername(),
                staff.getFirstName(),
                staff.getLastName(),
                staff.getStoreName(),
                staff.getRole()
        );
    }
}


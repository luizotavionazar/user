package com.luizotavionazar.user.service;

import com.luizotavionazar.user.domain.Role;
import com.luizotavionazar.user.domain.User;
import com.luizotavionazar.user.dto.PasswordChangeRequest;
import com.luizotavionazar.user.dto.UserCreateRequest;
import com.luizotavionazar.user.dto.UserResponse;
import com.luizotavionazar.user.dto.UserUpdateRequest;
import com.luizotavionazar.user.repo.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public UserResponse create(UserCreateRequest r) {
        if (repo.existsByEmailIgnoreCase(r.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        User u = new User();
        u.setName(r.name());
        u.setEmail(r.email().trim().toLowerCase());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRoles(Set.of(Role.USER));
        User saved = repo.save(u);
        return toResponse(saved);
    }

    public UserResponse get(UUID id) {
        User u = repo.findById(id)
            .filter(User::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        return toResponse(u);
    }

    public Page<UserResponse> list(Pageable pageable) {
        Page<User> page = repo.findAllByActiveTrue(pageable);
        return page.map((User u) -> toResponse(u));
    }

    public UserResponse update(UUID id, UserUpdateRequest r) {
        User u = repo.findById(id)
            .filter(User::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        String newEmail = r.email().trim().toLowerCase();
        if (!u.getEmail().equalsIgnoreCase(newEmail) && repo.existsByEmailIgnoreCase(newEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        u.setName(r.name());
        u.setEmail(newEmail);
        User updated = repo.save(u);
        return toResponse(updated);
    }

    public void changePassword(UUID id, PasswordChangeRequest r) {
        User u = repo.findById(id)
            .filter(User::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));

        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Senha atual inválida");
        }

        u.setPasswordHash(encoder.encode(r.newPassword()));
        repo.save(u);
    }

    public void deactivate(UUID id) {
        User u = repo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        if (!u.isActive()) {
            return;
        }
        u.setActive(false);
        repo.save(u);
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(
            u.getId(),
            u.getName(),
            u.getEmail(),
            u.isActive(),
            u.getCreatedAt(),
            u.getUpdatedAt(),
            u.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
    }
}

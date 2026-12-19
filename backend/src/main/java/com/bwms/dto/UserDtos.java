package com.bwms.dto;
import com.bwms.entity.User;
import jakarta.validation.constraints.*;
public class UserDtos {
  public record UserReq(@NotBlank @Size(min = 3, max = 50) String username, @NotBlank @Email String email, String password, @NotNull User.Role role) {}
  public record UserRes(Long id, String username, String email, String role, boolean active) {}
  public record PasswordReq(@NotBlank @Size(min = 8, max = 72) String newPassword) {}
  public record ChangePasswordReq(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 72) String newPassword) {}
}

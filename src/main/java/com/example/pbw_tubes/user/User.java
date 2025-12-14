package com.example.pbw_tubes.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {

  private Integer id; 

  @NotNull
  @Size(min = 4, max = 50, message = "username must between 4-50 words")
  private String username;

  @NotNull
  @Email
  private String email;

  @NotNull
  @Size(min = 8, max = 32)
  private String password;

  @NotNull
  @Size(min = 8, max = 32)
  private String confirmPassword;

  private String role = "MEMBER";

  @NotNull
  @Size(max = 100)
  private String full_name;

  private boolean is_active = true;

  private String profilePic;

}

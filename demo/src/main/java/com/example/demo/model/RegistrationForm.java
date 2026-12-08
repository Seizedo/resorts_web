package com.example.demo.model;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
public class RegistrationForm {
 @NotBlank(message="Укажіть ім’я") @Size(max=100) private String displayName;
 @NotBlank(message="Укажіть електронну пошту") @Email(message="Перевірте електронну адресу") @Size(max=254) private String email;
 @NotBlank @Size(min=8,max=72,message="Пароль має містити від 8 до 72 символів") private String password;
 @NotBlank(message="Повторіть пароль") private String confirmPassword;
 @AssertTrue(message="Паролі не збігаються") public boolean isPasswordsMatch() { return java.util.Objects.equals(password,confirmPassword); }
 @AssertTrue(message="Пароль задовгий: щонайбільше 72 байти UTF-8") public boolean isPasswordBytesValid() { return password==null || password.getBytes(StandardCharsets.UTF_8).length<=72; }
 public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public String getConfirmPassword(){return confirmPassword;} public void setConfirmPassword(String v){confirmPassword=v;}
}


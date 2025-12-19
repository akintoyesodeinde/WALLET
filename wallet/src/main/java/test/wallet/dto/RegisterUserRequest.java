package test.wallet.dto;



import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class RegisterUserRequest {
    @NotBlank private String name;
    @Email @NotBlank private String email;
    @NotBlank @Size(min=6) private String password;
}

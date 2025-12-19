package test.wallet.controller;


import test.wallet.dto.RegisterUserRequest;
import test.wallet.dto.UserDto;
import test.wallet.repository.UserRepository;
import test.wallet.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;




import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;


    public ResponseEntity<UserDto> create(@Validated @RequestBody RegisterUserRequest req) {
        var u = userService.createUser(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(u);
    }






}


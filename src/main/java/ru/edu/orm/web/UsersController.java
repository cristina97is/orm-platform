package ru.edu.orm.web;
import ru.edu.orm.dto.Dtos.*;
import ru.edu.orm.service.UsersService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.net.URI;
import java.util.List;
@RestController @RequestMapping("/api")
public class UsersController {
    private final UsersService service;
    public UsersController(UsersService service) { this.service=service; }
    private static <T> ResponseEntity<T> created(String path, Long id, T body) { return ResponseEntity.created(URI.create("/api"+path+"/"+id)).body(body); }
    @GetMapping("/users")
    public List<UserView> listUser() { return service.listUser(); }
    @GetMapping("/users/{id}")
    public UserView getUser(@PathVariable Long id) { return service.getUser(id); }
    @DeleteMapping("/users/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) { service.deleteUser(id); }
    @PostMapping("/users")
    public ResponseEntity<UserView> createUser(@Valid @RequestBody UserInput input) { var result = service.createUser(input); return created("/users", result.id(), result); }
    @PutMapping("/users/{id}")
    public UserView updateUser(@PathVariable Long id, @Valid @RequestBody UserInput input) { return service.updateUser(id, input); }
    @GetMapping("/profiles")
    public List<ProfileView> listProfile() { return service.listProfile(); }
    @GetMapping("/profiles/{id}")
    public ProfileView getProfile(@PathVariable Long id) { return service.getProfile(id); }
    @DeleteMapping("/profiles/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable Long id) { service.deleteProfile(id); }
    @GetMapping(value="/profiles", params="userId")
    public List<ProfileView> listProfileByUser(@RequestParam("userId") Long id) { return service.listProfileByUser(id); }
    @PostMapping("/profiles")
    public ResponseEntity<ProfileView> createProfile(@Valid @RequestBody ProfileInput input) { var result = service.createProfile(input); return created("/profiles", result.id(), result); }
    @PutMapping("/profiles/{id}")
    public ProfileView updateProfile(@PathVariable Long id, @Valid @RequestBody ProfileInput input) { return service.updateProfile(id, input); }
}

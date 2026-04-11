package dwsc.user.config.client.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import dwsc.user.config.client.domain.User;
import dwsc.user.config.client.domain.Users;
import dwsc.user.config.client.exception.CustomResponse;
import dwsc.user.config.client.exception.UserAlreadyExistsException;
import dwsc.user.config.client.exception.UserNotFoundException;
import dwsc.user.config.client.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/users")
@Tag(name = "users", description = "User management API")
public class UserController {

	@Autowired
	private UserService userService;

	// Lista en formato JSON
	// @ResponseBody para indicar que este método devuelve datos, no una vista
	@Operation(summary = "Get all users", description = "Retrieves a list of all users from the database")
	@ApiResponse(responseCode = "200", description = "Users list obtained")
	@GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<Users> getAllUsersJson() {
		Users users = userService.getUsersFromDB();
		return ResponseEntity.ok(users);
	}

	// Obtener un usuario particular en JSON
	@Operation(summary = "Find user by username", description = "Operation to obtain a user from a given username")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "User obtained"),
			@ApiResponse(responseCode = "404", description = "User does not exist", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@GetMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<User> getUserJson(
			@Parameter(description = "The name of the user") @PathVariable("username") String username) {
		User user = userService.getUserByUsername(username);
		if (user == null) {
			// Si el usuario no existe en la DB, devolvemos 404
			throw new UserNotFoundException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + username);
		}
		// Si existe, devolvemos 200 OK con el objeto User
		return ResponseEntity.ok(user);
	}

	// Insertar un nuevo usuario con validacion de duplicados
	@Operation(summary = "Add new user", description = "Operation to register a new user in the system")
	@ApiResponses({ @ApiResponse(responseCode = "201", description = "User created successfully"),
			@ApiResponse(responseCode = "409", description = "User or DNI already exists", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<String> addUser(@RequestBody User user) {
		boolean inserted = userService.insertUser(user);

		if (!inserted) {
			// Error 409 si el username o DNI ya estan registrados
			throw new UserAlreadyExistsException(HttpStatus.CONFLICT, "Error: Usuario o DNI duplicado");
		}

		// Retorno 201 indicando que el recurso se ha creado correctamente
		return new ResponseEntity<>("Usuario creado con exito", HttpStatus.CREATED);
	}
}

package dwsc.student.config.client.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import dwsc.student.config.client.domain.Degree;
import dwsc.student.config.client.exception.CustomResponse;
import dwsc.student.config.client.exception.ResourceNotFoundException;
import dwsc.student.config.client.repository.DegreeRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@Tag(name = "degrees", description = "Degree management API")
public class DegreeController {

	@Autowired
	DegreeRepository degreeRepo;

	@Operation(summary = "Get all degrees", description = "Retrieves a list of all academic degrees")
	@ApiResponse(responseCode = "200", description = "Degrees list obtained")
	@GetMapping(value = "/degrees", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Iterable<Degree>> getDegrees() {
		return ResponseEntity.ok(degreeRepo.findAll());
	}

	@Operation(summary = "Find degree by code", description = "Operation to obtain a degree from a given unique code")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Degree obtained"),
			@ApiResponse(responseCode = "404", description = "Degree code not found", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@GetMapping(value = "/degrees/{code}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Degree> getDegreeByCode(
			@Parameter(description = "The unique code of the degree") @PathVariable String code) {
		Degree degree = degreeRepo.findByCode(code);
		if (degree != null) {
			return ResponseEntity.ok(degree);
		} else {
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND, "Grado con código " + code + " no encontrado");
		}
	}

	@Operation(summary = "Create degree", description = "Operation to register a new academic degree")
	@ApiResponse(responseCode = "200", description = "Degree created successfully")
	@PostMapping(value = "/degrees", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Degree> createDegree(@RequestBody Degree degree) {
		return ResponseEntity.ok(degreeRepo.save(degree));
	}

	@Operation(summary = "Update degree", description = "Operation to update an existing degree by its ID")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Degree updated successfully"),
			@ApiResponse(responseCode = "404", description = "Degree ID not found", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@PutMapping(value = "/degrees/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Degree> updateDegree(
			@Parameter(description = "The internal ID of the degree") @PathVariable Long id,
			@RequestBody Degree degreeDetails) {
		return degreeRepo.findById(id).map(degree -> {
			degree.setCode(degreeDetails.getCode());
			degree.setName(degreeDetails.getName());
			degree.setProgramme(degreeDetails.getProgramme());
			return ResponseEntity.ok(degreeRepo.save(degree));
		}).orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "ID de grado " + id + " no encontrado"));
	}

	@Operation(summary = "Delete degree", description = "Operation to remove a degree from the system")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Degree deleted successfully"),
			@ApiResponse(responseCode = "404", description = "Degree ID not found", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@DeleteMapping("/degrees/{id}")
	public ResponseEntity<Void> deleteDegree(
			@Parameter(description = "The internal ID of the degree to delete") @PathVariable Long id) {
		if (degreeRepo.existsById(id)) {
			degreeRepo.deleteById(id);
			return ResponseEntity.noContent().build();
		} else {
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND, "No se puede eliminar: ID " + id + " no existe");
		}
	}
}

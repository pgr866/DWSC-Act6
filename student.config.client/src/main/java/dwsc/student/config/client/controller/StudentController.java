package dwsc.student.config.client.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import dwsc.student.config.client.domain.Student;
import dwsc.student.config.client.exception.CustomResponse;
import dwsc.student.config.client.exception.ResourceNotFoundException;
import dwsc.student.config.client.repository.StudentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@Tag(name = "students", description = "Student management API")
public class StudentController {

	@Autowired
	StudentRepository studentRepo;

	@Operation(summary = "Get all students", description = "Retrieves a list of all registered students")
	@ApiResponse(responseCode = "200", description = "Students list obtained")
	@GetMapping(value = "/students", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Iterable<Student>> getStudents() {
		return ResponseEntity.ok(studentRepo.findAll());
	}

	@Operation(summary = "Find student by DNI", description = "Operation to obtain a student from a given DNI")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Student obtained"),
			@ApiResponse(responseCode = "404", description = "Student does not exist", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@GetMapping(value = "/students/{dni}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Student> getStudentByDni(
			@Parameter(description = "The DNI of the student") @PathVariable String dni) {
		Student student = studentRepo.findByDni(dni);
		if (student != null) {
			return ResponseEntity.ok(student);
		} else {
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND, "Estudiante con DNI " + dni + " no existe");
		}
	}

	@Operation(summary = "Create student", description = "Operation to register a new student")
	@ApiResponse(responseCode = "200", description = "Student created successfully")
	@PostMapping(value = "/students", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Student> createStudent(@RequestBody Student student) {
		return ResponseEntity.ok(studentRepo.save(student));
	}

	@Operation(summary = "Update student", description = "Operation to update an existing student by ID")
	@ApiResponses({ @ApiResponse(responseCode = "200", description = "Student updated successfully"),
			@ApiResponse(responseCode = "404", description = "Student ID not found", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@PutMapping(value = "/students/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Student> updateStudent(
			@Parameter(description = "The ID of the student") @PathVariable Long id,
			@RequestBody Student studentDetails) {
		return studentRepo.findById(id).map(student -> {
			student.setDni(studentDetails.getDni());
			student.setName(studentDetails.getName());
			student.setSurnames(studentDetails.getSurnames());
			return ResponseEntity.ok(studentRepo.save(student));
		}).orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND, "Estudiante con ID " + id + " no encontrado"));
	}

	@Operation(summary = "Delete student", description = "Operation to remove a student from the system")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Student deleted successfully"),
			@ApiResponse(responseCode = "404", description = "Student ID not found", content = @Content(schema = @Schema(implementation = CustomResponse.class))) })
	@DeleteMapping("/students/{id}")
	public ResponseEntity<Void> deleteStudent(
			@Parameter(description = "The ID of the student to delete") @PathVariable Long id) {
		if (studentRepo.existsById(id)) {
			studentRepo.deleteById(id);
			return ResponseEntity.noContent().build();
		} else {
			throw new ResourceNotFoundException(HttpStatus.NOT_FOUND, "No existe estudiante con ID " + id);
		}
	}
}

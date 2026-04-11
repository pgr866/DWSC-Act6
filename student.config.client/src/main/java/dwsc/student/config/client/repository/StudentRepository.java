package dwsc.student.config.client.repository;

import org.springframework.data.repository.CrudRepository;
import dwsc.student.config.client.domain.Student;

public interface StudentRepository extends CrudRepository<Student, Long> {
	Student findByDni(String dni);
}

package dwsc.student.config.client.repository;

import org.springframework.data.repository.CrudRepository;
import dwsc.student.config.client.domain.Degree;

public interface DegreeRepository extends CrudRepository<Degree, Long> {
	Degree findByCode(String code);
}

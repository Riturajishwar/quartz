package quartz.quartz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import quartz.quartz.domain.QuartzJob;


@Repository
public interface IQuartzJobRepository extends JpaRepository<QuartzJob, Long> {
	QuartzJob findByName(String name);

}

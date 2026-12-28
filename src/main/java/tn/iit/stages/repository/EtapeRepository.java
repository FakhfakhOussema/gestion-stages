package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.model.Etape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

	List<Etape> findByStageIdOrderByOrdre(Long stageId);

	void deleteByStageId(Long stageId);
}

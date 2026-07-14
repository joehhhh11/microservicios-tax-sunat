package pe.edu.utp.sunat.analysis.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.sunat.analysis.domain.TaxAnalysis;

import java.util.Optional;
import java.util.UUID;

public interface TaxAnalysisRepository extends JpaRepository<TaxAnalysis, Long> {

    Optional<TaxAnalysis> findByPublicId(UUID publicId);

    Page<TaxAnalysis> findByRuc(String ruc, Pageable pageable);
}

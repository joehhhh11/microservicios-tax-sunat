package pe.edu.utp.sunat.advisory.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.utp.sunat.advisory.domain.TaxAlert;

import java.util.Optional;
import java.util.UUID;

public interface TaxAlertRepository extends JpaRepository<TaxAlert, Long> {

    Optional<TaxAlert> findByPublicId(UUID publicId);

    Page<TaxAlert> findByRuc(String ruc, Pageable pageable);
}

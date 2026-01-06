package com.complisutra.krikci.app.domain.repository;
import com.complisutra.krikci.app.domain.entity.KriInterpretation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface KriInterpretationRepository extends JpaRepository<KriInterpretation,Integer> {
    KriInterpretation findTrendByKriValueIndication(String kriValueIndication);

}

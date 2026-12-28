package com.divjazz.recommendic.medication.repository;

import com.divjazz.recommendic.medication.model.MedicationCatalogue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.Set;

public interface MedicationCatalogueRepository extends JpaRepository<MedicationCatalogue, Long> {
    @Query(value = """
    select 
        mc.medication_id,
        mc.id,
        mc.brand_name,
        mc.generic_name,
        mc.created_at,
        mc.created_by,
        mc.updated_at,
        mc.updated_by,
        mc.active_ingredient,
        mc.display_name,
        mc.dosage_form,
        mc.is_active,
        mc.requires_prescription,
        mc.route,
        mc.strength,
        mc.therapeutic_class,
        (ts_rank(mc.search_vector, websearch_to_tsquery('english', :searchTerm)) + similarity(mc.generic_name, :searchTerm)) as total_rank
    from medication_catalogues mc
    where mc.search_vector @@ websearch_to_tsquery('english', :searchTerm)
    or mc.generic_name % :searchTerm
    order by total_rank desc
    limit 10
""", nativeQuery = true)
    Set<MedicationCatalogue> findTop10ResultsBySearchTerm(String searchTerm);

    Optional<MedicationCatalogue> findByMedicationIdAndIsActiveTrue(String medicationId);
}

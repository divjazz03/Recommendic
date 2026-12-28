select
    icd.sub_code as sub_code,
    icd.domain as domain,
    icd.definition as definition,
    icd.url as ref_url,
    (ts_rank(icd.search_vector, websearch_to_tsquery('english', :searchTerm)) + similarity(icd.definition, :searchTerm)) as total_rank
from icd10_codes icd
where icd.search_vector @@ websearch_to_tsquery('english', :searchTerm)
   or icd.domain % :searchTerm
order by total_rank desc
limit 10
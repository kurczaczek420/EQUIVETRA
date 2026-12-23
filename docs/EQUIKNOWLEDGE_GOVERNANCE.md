# EquiKnowledge — governance and recommendation design

## Purpose
EquiKnowledge is the evidence layer for exercise search, personalization and training-plan drafting. It is not a free-form collection of internet snippets.

## Source hierarchy
1. Official legislation, federation rules and public authority guidance, within their exact scope.
2. Peer-reviewed research and systematic reviews; record study design, population, limitations and date.
3. Recognized equestrian welfare and professional organizations.
4. Expert-authored educational material with clear authorship and review date.
5. Community material may be a research lead or user observation, never a verified rule.

## Provenance required for every source
Stable ID, title, canonical URL, publisher, source type, publication/update date when available, access date, review date, language, authority tier, scope notes and license/usage constraints. Summaries must be paraphrased, not copied from copyrighted books or articles.

## Knowledge rule contract
Each rule stores domain, discipline, applicable goals, horse factors, rider factors, environment factors, contraindication tags, guidance text, linked source IDs, confidence score, review state and last review timestamp.

## Review lifecycle
IMPORTED -> NEEDS_REVIEW -> VERIFIED or REJECTED -> STALE when source or rule changes. Only VERIFIED rules linked to at least one source may enter automated recommendation ranking. Critical welfare rules require qualified human review before verification.

## Recommendation requirements
- Explain which horse, rider, goal and environment factors matched.
- Show missing information and confidence limitations.
- Exclude rules whose contraindications match the reported context.
- Fail closed when horse health is not assessed or a concern is reported.
- User-reported "no known concerns" is not veterinary clearance.
- Never infer medical clearance from missing health data.
- Never recommend training through pain, lameness, distress or abnormal recovery.
- Numeric ranking is relevance ordering, not a safety probability.
- If evidence is weak or context incomplete, ask for more data or return no recommendation.

## Initial curated sources
- British Horse Society — Developing a fitness programme: https://www.bhs.org.uk/horse-care-and-welfare/health-care-management/horse-health/horse-fitness/developing-a-fitness-programme/
- British Horse Society — Implementing a fitness programme: https://www.bhs.org.uk/horse-care-and-welfare/health-care-management/horse-health/horse-fitness/implementing-a-fitness-programme/
- European Commission Animal Welfare Platform — Guide to good animal welfare practice for the keeping, care, training and use of horses: https://food.ec.europa.eu/system/files/2022-07/aw_platform_plat-conc_guide_equidae_en.pdf
- IAHAIO — International guidelines on care, training and welfare requirements for equines in equine-assisted services: https://iahaio.org/iahaio-international-guidelines-on-care-training-and-welfare-requirements-for-equines-in-equine-assisted-services/

These are starting sources, not a complete evidence base. IAHAIO guidance has a specific equine-assisted-services scope and must not be generalized to all sport contexts without review.

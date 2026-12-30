# Lab 06 — Local Data Storage with Room and DataStore

**App:** Kissan Field Log (`pk.edu.mnsuam.kissan.lab06`)  
**Course:** IT-603 Mobile Application Development (Week 6)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Objectives
1. Design `Farmer`, `Field`, and `Visit` entities with foreign keys (`CASCADE` delete) and indices.
2. Implement DAOs returning reactive `Flow<List<Visit>>` plus `suspend` CRUD and `unsynced()` queries.
3. Implement schema `v1 → v2` migration adding `photoUri TEXT` column and test it.
4. Persist user preferences (`selectedDistrict`, `language`) using **Jetpack Preferences DataStore**.

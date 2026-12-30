# Lab 04 — App Architecture: MVVM, State and Framework Comparison

**App:** Kissan Crops MVVM (`pk.edu.mnsuam.kissan.lab04`)  
**Course:** IT-603 Mobile Application Development (Week 4)  
**Mapped CLOs / GAs:** CLO-1, CLO-2 / GA-2, GA-4

## Objectives
1. Refactor the crop-list screen into the recommended layered architecture (`UI → ViewModel → Repository → DataSource`) with Unidirectional Data Flow (`StateFlow<CropUiState>`).
2. Wire dependencies cleanly using Hilt (or documented constructor injection module).
3. Implement a matching crop-list screen in **Flutter** (`Flutter_Comparison/`) and compare APK size, cold start-up time, and build characteristics.
4. Provide a comparison matrix: Native Android (Kotlin/Compose), Flutter, React Native, and Progressive Web Apps (PWA).

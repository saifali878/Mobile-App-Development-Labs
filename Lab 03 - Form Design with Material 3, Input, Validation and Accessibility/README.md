# Lab 03 — Form Design with Material 3: Input, Validation and Accessibility

**App:** Kissan Registration (`pk.edu.mnsuam.kissan.lab03`)  
**Course:** IT-603 Mobile Application Development (Week 3)  
**Mapped CLOs / GAs:** CLO-2, CLO-3 / GA-4, GA-5

## Objectives
1. Design a responsive Farmer Registration Form using Material 3 (`OutlinedTextField`, `ExposedDropdownMenuBox`, `FilterChip`, `Button`).
2. Validate inputs client-side (Full Name, 13-digit CNIC, `03XXXXXXXXX` mobile number, positive land size, at least one crop selected).
3. Configure proper `KeyboardOptions` and `ImeAction` focus navigation.
4. Apply accessibility best practices: `semantics { heading() }`, content descriptions, minimum `48dp` touch targets, `verticalScroll` for 200% font scaling.

## Tests
- JVM unit tests: `Lab03ValidationTest.kt` (CNIC, phone, land size, and `RegViewModel` state transitions)
- Compose UI test: `RegistrationFormTest.kt` (invalid CNIC disables Register button)

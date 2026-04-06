# Coding Standards

Apply these rules to implementation work derived from this repository:
- Prefer modern Java with immutable models by default. Use records or classes with final fields for domain data.
- Keep domain logic framework-agnostic. Spring annotations belong in adapters, entrypoints, or persistence layers, not core domain classes.
- Use structured logging through SLF4J/Logback. Do not write application output to `System.out` or `System.err`.
- Expect static analysis to be part of the Maven verification gate. SpotBugs findings that block the build must be resolved or explicitly justified.
- Avoid dependency drift. Dependency versions must be managed centrally through approved BOMs rather than ad hoc module pinning.


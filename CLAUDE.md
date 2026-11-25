# Vendus SAF-T Product Families Creator

Command-line Java tool (artifact `SaftUtils`) that reads a Vendus SAF-T (PT) XML export and a categories CSV
and writes a new SAF-T XML with the product families added (default output name `saftconvertido`, suffix
`familias`). SAF-T PT is the Portuguese standard audit file for tax purposes.
- Run by a non-technical **operator**; developers/IT maintain it. The RUNBOOK is written for the operator.
- Docs are in English and **European Portuguese (pt-PT)** twins (`*-pt.md`); never Brazilian Portuguese.
- To be confirmed in phase 3 (code discovery): exact processing rules, validations.
- Full description, configuration and risk register: `README.md` (EN) / `README-pt.md` (phase 3).
  Operator procedure: `RUNBOOK.md` / `RUNBOOK-pt.md` (phase 3).

## Layout
```
pom.xml                         Maven build (org.example:SaftUtils, Java 23)
src/main/java/org/example/      Main.java: the whole tool
src/main/resources/META-INF/    MANIFEST.MF (Main-Class for the IntelliJ artifact)
src/Files/                      LOCAL DATA ONLY: real SAF-T exports and category CSVs (ignored, read-denied)
out/artifacts/SaftUtils_jar/    IntelliJ-built fat jar (ignored) + Run.bat launcher (tracked)
target/                         Maven output (ignored)
.idea/                          IntelliJ project (ignored; holds the jar artifact definition)
```

## Commands
- Build: `"/c/Program Files/JetBrains/IntelliJ IDEA 2024.3.2.2/plugins/maven/lib/maven3/bin/mvn" package`
  (Maven is not on PATH; this is IntelliJ's bundled copy. Do not use `clean`: OneDrive can lock `target/`.)
- Output: `target/SaftUtils-1.0-SNAPSHOT.jar`, a **thin** jar without xerces/opencsv. The runnable fat jar
  `out/artifacts/SaftUtils_jar/SaftUtils.jar` is currently built by the IntelliJ artifact
  `.idea/artifacts/SaftUtils_jar.xml`, not by Maven (backlog item for phase 4).
- Maven prints `sun.misc.Unsafe` / native-access warnings on Java 25: they come from Maven itself, ignore them.
- There are no tests yet.
- Before saying a change is done, run the build and report the result.
- **Never run the tool itself against real data** (`java -jar …`, `Run.bat`). Running it is the user's call.

## Data and secrets
- Never read, commit, print or send real client data: everything in `src/Files/` (`saft*.xml`, `*.old`,
  `categories*.csv`) and any SAF-T/CSV input or output next to the jar in `out/`.
- Never read or commit `.idea/workspace.xml` or `.idea/dataSources*`. The tool uses no secrets today.
- Use generic examples (fictitious company, NIF 999999990, made-up products) in docs and code.

## Git workflow
- `main` holds released code. Work happens on `feature/<slug>` branches, merged through a GitHub PR.
- Each release: bump the version, tag `vX.Y.Z`, GitHub release with the artifact. Ask before tagging or publishing.
- Commit messages in English. Subject: imperative, capital letter, **no type prefix**, ≤ 72 chars, no
  trailing period. Body in the **first person**, explaining what and why. Use `/commit`.
- **No AI attribution anywhere**: no `Co-Authored-By: Claude`, no "Generated with Claude Code".
- Never force-push or rewrite pushed history; never skip hooks. Ask before `git push`.

## Definition of done
1. The build passes.
2. README, RUNBOOK and their pt-PT twins are updated together, including the risk register and the
   "Planned changes" list. `docs/`, CHANGELOG and API docs are updated when the change touches them.
3. The code-fix backlog is updated (done/dropped/new items).
4. A human reviews the diff before it is committed.

## Code conventions
- Keep the package `org.example` and artifact `SaftUtils` until a rename phase decides otherwise.
- Read and write XML in UTF-8 / the encoding SAF-T PT requires; never change the structure of the SAF-T
  beyond what the tool is meant to add.
- Console and report messages in one language (English), consistent. (More to add after phase 3.)

## Backlog
Planned code changes are tracked in the claude-mem work-state list `code-fix-backlog` (risk IDs B/T/S/O from
the README), done in grouped passes on feature branches.

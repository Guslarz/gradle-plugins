# Local development

Use JDK 25 and the checked-in Gradle 9.9.4 wrapper. The first run downloads Gradle and resolves dependencies from the Gradle Plugin Portal and Maven Central.

```sh
./gradlew build
```

On Windows use `gradlew.bat build`. The root build assembles and checks the checkout settings and convention builds. Docker and Node.js are needed when running the corresponding tasks in a consumer project.

If Kotlin compilation runs out of memory, run `./gradlew build -Dorg.gradle.jvmargs=-Xmx2g -Pkotlin.compiler.execution.strategy=in-process`.

## Repository layout

| Directory | Contents |
| --- | --- |
| [`plugins/module-discovery/`](../plugins/module-discovery/) | Module discovery implementation and release build. |
| [`plugins/settings/`](../plugins/settings/) | Checkout settings plugin that uses the same discovery implementation, and discovery tests. |
| [`plugins/conventions/`](../plugins/conventions/) | Convention plugins, tests and release build. |
| [`docs/`](../docs/) | Plugin usage, reference, release instructions, and repository workflows and decisions. |
| [`build-logic/`](../build-logic/) | Repository build logic, including Git-based release versioning. |
| [`gradle/`](../gradle/) | Wrapper files, shared version catalog, plugin publication metadata and the release composite. |
| [`config/`](../config/) | Checkstyle and SpotBugs configuration for consumer builds. |
| [`ci/`](../ci/) and [`.github/workflows/`](../.github/workflows/) | Verification scripts, consumer fixture, and GitHub Actions. |
| [`.agents/skills/`](../.agents/skills/) | Repository skills. |

## Restore agent skills

For agent-assisted work in a new checkout or worktree, use Node.js 22.20 or newer with npm and run this from the repository root:

```sh
npx --yes skills@1.10.1 install --frozen-lockfile --agent codex --yes
```

[The lockfile](../skills-lock.json) pins Ponytail and Ponytail Review to a commit and content hashes. Skills CLI restores both under `.agents/skills/` for Codex to discover locally. The repository workflows use them to catch duplicated Gradle configuration, repeated CI setup, and code that Gradle or the standard library already provides.

## Run CI checks locally

From the repository root, run with Bash, Git, Python 3, and JDK 25.

```sh
./ci/verify.sh
```

The script builds the repository and a separate checkout consumer, publishes the suite to a temporary Maven repository, checks the markers, POM metadata, JARs and checksums, and resolves and applies the versioned plugins from a separate consumer. It also checks Git versioning and release tag selection. GitHub Actions runs it on pull requests targeting `master` and pushes to `master`, and uploads test reports.

Verify saves the Gradle wrapper, dependencies and task outputs to the GitHub Actions cache on pushes to `master`. Pull requests and release verification can restore a matching cache from `master`. Each published-plugin resolution attempt still uses a fresh Gradle User Home and shares only the wrapper distribution.

To check Git versioning with a different object format, pass a Git repository with at least two commits to `./ci/verify-versioning.sh path/to/repository`. The script creates tags in a temporary repository.

See the [publishing guide](publishing.md) for release rehearsals and the [plugin usage guide](using-plugins.md) for consumer setup.

# Publishing

The free [Gradle Plugin Portal](https://plugins.gradle.org/docs/terms) is the default choice for reusable public plugins. Users can resolve a published plugin through Gradle's normal `plugins { id("…") version "…" }` block. First-time submissions go through manual review. The portal expects useful functionality, a namespace the publisher controls, English documentation, and source links. [Portal publishing requirements](https://plugins.gradle.org/docs/publish-plugin)

## First public release

Start with a convention that can be used independently of InvoiceWatcher. The module-discovery settings plugin is a small candidate for projects that follow its directory layout. Give public plugins namespaced IDs, for example `io.github.guslarz.module-discovery` if that namespace is accepted. Keep the existing IDs for the checkout-based migration. The H2 initializer, Spring metadata, and frontend conventions should be evaluated separately because they carry InvoiceWatcher-specific assumptions.

For the build being published, configure `com.gradle.plugin-publish`, the Maven group and release version, plugin descriptions and tags, the documentation URL, and the source URL. Verify the generated plugin markers and artifacts with a consumer that applies the versioned IDs before running `publishPlugins`. Supply the portal credentials from the environment, such as via GitHub Actions secrets `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET`. [Gradle publishing guide](https://docs.gradle.org/current/userguide/publishing_gradle_plugins.html)

This repository currently supports checkout-based consumption. The publication configuration, public IDs, and a release workflow belong to the first public release.

## Project-specific conventions

For conventions you only share between your own projects, a Git checkout and `includeBuild` are sufficient. If those projects need versioned Maven artifacts, GitHub Packages is another option. Public packages are free, and the Gradle registry requires authentication for consumption. [GitHub Packages pricing](https://docs.github.com/en/billing/concepts/product-billing/github-packages) · [Gradle registry authentication](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry)

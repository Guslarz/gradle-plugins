---
name: add-issue
description: File an authorized backlog item in GitHub Issues for Guslarz/gradle-plugins. Use for proposed plugin changes, build or compatibility work, publishing tasks, and bugs in this repository.
---

# Add a Gradle plugins issue

1. Verify the target is `Guslarz/gradle-plugins`. Search existing issues in both states with `gh issue list --repo Guslarz/gradle-plugins --state all --search "<terms>"` or the connected GitHub tool. Return the existing link if it already covers the outcome. Link related issues when their scope differs.
2. Write an action-oriented title and a body describing the current gap, desired outcome, and acceptance checks. Identify affected plugin IDs, compatibility, and prerequisites where known. Keep proposals separate from decided requirements.
3. When the user has asked to file the issue, create it through the connected GitHub tool or run `gh issue create --repo Guslarz/gradle-plugins --title "<title>" --body-file "<path>"`. If the request is to draft an issue, return the draft without posting it.
4. Confirm the issue URL and report it. If creation returns an uncertain result, search by title before retrying.

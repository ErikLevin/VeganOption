# Agents instructions

## Project Overview

This project is a mod for Minecraft.

Commit hooks are managed with hk. If you encounter pre-commit errors, try `hk fix`.

## Beans Usage Guide for Agents

This project uses **beans**, an agentic-first issue tracker. Issues are called "beans", and you can use the "beans" CLI to manage them.

- **Always use beans to manage your work and tasks.**

All commands support `--json` for machine-readable output. Use this flag to parse responses easily.

### Track All Work With Beans

BEFORE starting any task:

- FIRST: Check if there already is an existing bean about this work. If there isn't, create a bean with `beans create "Title" -t <type> -d "Description..." -s in-progress`
- THEN: Do the work, and keep the bean's todo items current (check off what has been done, as it happens; `- [ ]` → `- [x]`)
- FINALLY: ONLY if the bean has no unchecked todo items left, mark it completed with `beans update <bean-id> -s completed`.
- WHEN COMMITTING: Include both code changes AND bean file(s) in the commit

AFTER finishing any task:

- When COMPLETING a bean, update it with a `## Summary of Changes` section describing what was done.
- When SCRAPPING a bean, update it with a `## Reasons for Scrapping` section explaining why.
- Offer to create follow-up beans for any non-urgent work that was deferred.

### Finding Work

When the user asks what to work on next:

```bash
# Find beans ready to start (not blocked, excludes in-progress/completed/scrapped/draft)
beans list --json --ready

# View full details of specific beans (supports multiple IDs)
beans show --json <id> [id...]
```

### CLI Commands

```bash
# List beans
beans list --json                      # All beans
beans list --json --ready              # Beans ready to start (not blocked, excludes in-progress/completed/scrapped/draft)
beans list --json -t bug -s todo       # Filter by type and status
beans list --json -S "authentication"  # Full-text search
beans list --help                      # Full options

# View beans (supports multiple IDs)
beans show --json <id> [id...]

# Create a bean (always specify -t type)
beans create --json "Title" -t task -d "Description..." -s todo

# Update a bean (metadata, body, or both)
beans update --json <id> -s in-progress                        # Change status
beans update --json <id> --parent <other-id>                   # Set parent relationship
beans update --json <id> --blocking <other-id>                 # Mark as blocking another bean
beans update --json <id> --blocked-by <other-id>               # Mark as blocked by another bean
beans update --json <id> --body-replace-old "old" --body-replace-new "new"  # Replace text
beans update --json <id> --body-append "## Notes"              # Append to body
beans update --json <id> -s completed --body-replace-old "- [ ] Task" --body-replace-new "- [x] Task"  # Combined

# Archive completed/scrapped beans (only when user requests)
beans archive
```

Use `beans <command> --help` for full options. Use `--json` for machine-readable output.

### Relationships

- **Parent**: Hierarchy (milestone → epic → feature → task/bug). Set with `--parent <id>`.
- **Blocking**: Use `--blocking <id>` when THIS bean blocks another (the other bean can't proceed until this is done).
- **Blocked-by**: Use `--blocked-by <id>` when THIS bean is blocked by another (this bean can't proceed until the other is done). **Prefer this when creating dependent work.**

### Issue Types

This project has the following issue types configured. Always specify a type with `-t` when creating beans:

- **milestone**: A target release or checkpoint; group work that should ship together
- **epic**: A thematic container for related work; should have child beans, not be worked on directly
- **bug**: Something that is broken and needs fixing
- **feature**: A user-facing capability or enhancement
- **task**: A concrete piece of work to complete (eg. a chore, or a sub-task for a feature)

### Statuses

This project has the following statuses configured:

- **in-progress**: Currently being worked on
- **todo**: Ready to be worked on
- **draft**: Needs refinement before it can be worked on
- **completed**: Finished successfully
- **scrapped**: Will not be done

### Priorities

Beans can have an optional priority. Use `-p` when creating or `--priority` when updating:

- **critical**: Urgent, blocking work. When possible, address immediately
- **high**: Important, should be done before normal work
- **normal**: Standard priority
- **low**: Less important, can be delayed
- **deferred**: Explicitly pushed back, avoid doing unless necessary

Beans without a priority are treated as `normal` priority for sorting purposes.

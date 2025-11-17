
## Code Integrity

Before pushing your codebase to the remote repository, please run **successfully** the following commands in your local environment:

```Bash
mvn compile test checkstyle:check spotbugs:check verify site
```

## Commit Messages Guidelines

We use **Conventional Commits** for clear history and automatic changelog generation.
More details click [here](https://www.conventionalcommits.org/en/v1.0.0/)

Your commit message MUST follow the format: 
```
<type>[optional scope]: <subject>

[optional body]

[optional footer]
```

#### Types and subjects

| Type | Meaning | Description |
|------|---------|-------------|
| `feat` | A new feature | A new feature has been added to the codebase. |
| `fix` | A bug fix | A bug has been fixed. |
| `docs` | Documentation only changes | Changes to documentation, such as `README.md`, `CONTRIBUTING.md`, or code comments. |
| `test` | Tests related changes | Adding, modifying, or removing tests. |
| `ci` | Continuous Integration | Changes to CI Configuration files or scripts, such as `GitHub Actions`. |
| `refactor` | Code refactoring | A code change neither fixes a bug nor adds a feature, such as code cleanup or restructuring. |
| `chore` | Chores | Routine tasks and maintenance that do not fit into the other categories, such as updating dependencies, `.gitignore` files. |

#### Body
Explain the **what** and **why** of the change, more specifically, not the **how**. MAY include:
- Motivation/Context for the change
- Technical decisions made
Every line of the body MUST start with `- `. 

#### Footers
- `BREAKING CHANGE: `: **Backward incompatible** changes. **Main Version Number** MUST be incremented (e.g., 1.x.x → 2.0.0).
- `Refs #<issue-number>: `:  Reference to the issue that this commit addresses.
- `Fixes #<issue-number>: `: Reference to the issue that this commit closes.

---
## Git Branch Operations

#### Branch creation
```Bash
# 1. Switch to main branch
git checkout main
# 2. Pull the latest changes from the remote main branch
git pull origin main
# 3. Create and switch to a new branch
git checkout -b <branch-name>
```

#### Branch Naming

Your branch name MUST follow the format: `<branch-type-prefix>/<short-description>`
| Prefix | Description | Example |
|--------|-------------|---------|
| `feature/` | New features | `feature/user-authentication` |
| `bugfix/` | Bug fixes | `bugfix/fix-login-issue` |
| `refactor/` | Code refactoring | `refactor/optimize-database-queries` |
| `docs/` | Documentation updates | `docs/update-readme` |
| `release/` | Release related changes | `release/v1.0.0` |

For the Test-Driven Development (TDD), branch `test/` SHOULD NOT be occurred, since all tests SHOULD be encompasses within the `feature/bugfix/refactor` branches, and recorded through a series of consistent commit messages.

--- 

## Coursework Requirements
- You should use TDD process to implement your code.
- All your tasks should be specified in GitHub issues and maintain a **issue tracking system**.
- All commits should be reviewed by your team via pull request.
- **No direct commits to the main branch**.
--- 
## Marking Points
#### Group Project
- Set up and work correctly with `Spring Boot` dependencies, `Checkstyle`, `SpotBugs`, and `JaCoCo` (20 marks).
- Test coverage : 100%, at least no less than 90% (10 marks).
- Actively on `Github issues` and `Github Pull Requests` (40 marks).
- `JavaDoc` comments for all public classes and methods, no Checkstyle errors (10 marks).
- Implement all required features , plus impressive extra features (20 marks).

#### Individual Contribution
The number of:
- comments on `Github issues`
- comments on `Github Pull Requests`
- merged pull requests
over the total.
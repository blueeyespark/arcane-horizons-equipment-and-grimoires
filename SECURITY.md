# Security policy

## Reporting

Do not publish access tokens, passwords, private player/world data, or
unredacted crash reports in issues or pull requests. Report a suspected
vulnerability through GitHub's private security advisory/reporting feature for
this repository. If that feature is unavailable, contact the repository owner
privately through GitHub.

## Build integrity

- Use the checked-in Gradle wrapper and its pinned distribution checksum.
- Review changes to `.github/workflows/`, the wrapper JAR, dependency
  repositories, version pins, and build scripts with special care.
- Do not add credentials or secret-bearing configuration to the repository.
- Obtain third-party mod archives only from their publisher locations. Do not
  attach them to commits or workflow artifacts.
- CI may build and upload development JARs for review, but it does not publish
  public releases, CurseForge files, or update installed modpacks.

No project license is declared by this policy. License selection requires the
owner's explicit approval.

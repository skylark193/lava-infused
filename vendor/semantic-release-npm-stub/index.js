// This repository does not configure @semantic-release/npm in .releaserc.json:
// releases build Gradle JARs and attach them to GitHub Releases, and the npm
// package is private. semantic-release still declares @semantic-release/npm as
// a dependency, which would install the complete npm CLI with bundled
// packages that trigger `npm audit` findings. package.json points the
// devDependency at this local stub instead.
//
// If this module is ever imported, fail loudly instead of silently skipping
// the plugin. To use @semantic-release/npm again, remove the devDependency
// entry in package.json and this directory.
throw new Error(
  "@semantic-release/npm is intentionally disabled in this repository; remove the devDependency entry in package.json to re-enable it."
);

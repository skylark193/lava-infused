#!/usr/bin/env node
/**
 * Set mod_version in gradle.properties for a semantic-release release.
 * Usage: node scripts/set-version.mjs <semver-version>
 */
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const SEMVER = /^(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)(?:-[0-9A-Za-z.-]+)?(?:\+[0-9A-Za-z.-]+)?$/;

const version = process.argv[2];
if (!version || !SEMVER.test(version)) {
  console.error(`set-version: invalid or missing semver version: ${version ?? '(none)'}`);
  process.exit(1);
}

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const propsPath = resolve(root, 'gradle.properties');
const props = readFileSync(propsPath, 'utf8');

if (!/^mod_version=.*$/m.test(props)) {
  console.error('set-version: mod_version entry not found in gradle.properties');
  process.exit(1);
}

const updated = props.replace(/^mod_version=.*$/m, `mod_version=${version}`);
writeFileSync(propsPath, updated);
console.log(`set-version: gradle.properties mod_version=${version}`);

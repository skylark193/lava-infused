#!/usr/bin/env bash
# Apply the GitHub repository configuration that cannot live in git:
# settings, Actions permissions and event policy, security features, labels,
# topics, Pages, branch/tag rulesets, and the release deploy key/secret.
#
# Idempotent: safe to re-run after changing a setting. Requires an
# authenticated `gh` session with repository admin access.
#
# Usage: scripts/configure-github.sh [OWNER/REPO]

set -euo pipefail

REPO="${1:-$(gh repo view --json nameWithOwner --jq .nameWithOwner)}"

echo "== Configuring ${REPO} =="
gh api --method PATCH "repos/${REPO}" --input - >/dev/null <<'EOF'
{
  "allow_squash_merge": true,
  "allow_merge_commit": false,
  "allow_rebase_merge": false,
  "allow_auto_merge": true,
  "delete_branch_on_merge": true,
  "allow_update_branch": true,
  "squash_merge_commit_title": "PR_TITLE",
  "squash_merge_commit_message": "PR_BODY",
  "has_wiki": false,
  "has_projects": false,
  "has_discussions": false
}
EOF
echo "ok  merge settings"

echo "== Actions permissions =="
gh api --method PUT "repos/${REPO}/actions/permissions" --input - >/dev/null <<'EOF'
{
  "enabled": true,
  "allowed_actions": "all",
  "default_workflow_permissions": "read",
  "can_approve_pull_request_reviews": false
}
EOF
echo "ok  actions enabled, token default read-only, PR approval disabled"

# GitHub blocks pull_request_target by default on public repositories; the
# labeler workflow is the only workflow that needs it.
if ! gh api "repos/${REPO}/actions/policies" --jq '.policies[].name' | grep -qx 'Allow pull_request_target for labeler'; then
  gh api --method POST "repos/${REPO}/actions/policies" --input - >/dev/null <<'EOF'
{
  "name": "Allow pull_request_target for labeler",
  "enforcement": "active",
  "conditions": {
    "workflow_path": {
      "include": [".github/workflows/labeler.yml"],
      "exclude": []
    }
  },
  "rules": [
    {
      "type": "restrict_action_events",
      "parameters": {
        "allowed_events": ["pull_request_target"]
      }
    }
  ]
}
EOF
  echo "ok  pull_request_target policy for labeler"
else
  echo "ok  pull_request_target policy for labeler (exists)"
fi

echo "== Security features =="
gh api --method PUT "repos/${REPO}/private-vulnerability-reporting" -F enabled=true >/dev/null
gh api --method PUT "repos/${REPO}/vulnerability-alerts" >/dev/null
gh api --method PUT "repos/${REPO}/automated-security-fixes" \
  -H "Accept: application/vnd.github+json" >/dev/null
echo "ok  private vulnerability reporting, Dependabot alerts and security updates"

echo "== Topics =="
gh api --method PUT "repos/${REPO}/topics" --input - >/dev/null <<'EOF'
{
  "names": [
    "java",
    "minecraft",
    "minecraft-mod",
    "mkdocs",
    "neoforge",
    "semantic-release",
    "trunk-based-development"
  ]
}
EOF
echo "ok  topics"

echo "== Labels =="
while IFS='|' read -r name color description; do
  gh label create "${name}" --repo "${REPO}" --color "${color}" \
    --description "${description}" --force >/dev/null
done <<'EOF'
dependencies|B60205|Dependency updates
ci|1D76DB|CI/CD workflow and automation changes
build|0E8A16|Gradle build and dependency changes
release|5319E7|Release automation and versioning
docs|0075CA|Documentation changes
code|FBCA04|Mod source code changes
triage|D4C5F9|Needs triage
automerge|2EA043|Auto-merge enabled
EOF
echo "ok  labels"

echo "== GitHub Pages =="
if gh api "repos/${REPO}/pages" >/dev/null 2>&1; then
  gh api --method PUT "repos/${REPO}/pages" -f build_type=workflow >/dev/null
else
  gh api --method POST "repos/${REPO}/pages" -f build_type=workflow >/dev/null
fi
echo "ok  Pages from Actions workflow"

echo "== Rulesets =="
# GitHub rejects the GitHub Actions app as a bypass actor on personal-account
# repositories, so the release workflow pushes with a write deploy key and
# DeployKey is the bypass actor.
upsert_ruleset() {
  local name="$1" body_file="$2" id
  id="$(gh api "repos/${REPO}/rulesets" --jq ".[] | select(.name == \"${name}\") | .id" | head -n1)"
  if [[ -n "${id}" ]]; then
    gh api --method PUT "repos/${REPO}/rulesets/${id}" --input "${body_file}" >/dev/null
    echo "ok  ruleset '${name}' updated"
  else
    gh api --method POST "repos/${REPO}/rulesets" --input "${body_file}" >/dev/null
    echo "ok  ruleset '${name}' created"
  fi
}

main_ruleset="$(mktemp)"
tags_ruleset="$(mktemp)"
trap 'rm -f "${main_ruleset}" "${tags_ruleset}"' EXIT

cat >"${main_ruleset}" <<'EOF'
{
  "name": "Protect main",
  "target": "branch",
  "enforcement": "active",
  "conditions": {
    "ref_name": {
      "include": ["~DEFAULT_BRANCH"],
      "exclude": []
    }
  },
  "rules": [
    {"type": "deletion"},
    {"type": "non_fast_forward"},
    {"type": "required_linear_history"},
    {
      "type": "pull_request",
      "parameters": {
        "required_approving_review_count": 0,
        "dismiss_stale_reviews_on_push": false,
        "require_code_owner_review": false,
        "require_last_push_approval": false,
        "required_review_thread_resolution": false,
        "allowed_merge_methods": ["squash"]
      }
    },
    {
      "type": "required_status_checks",
      "parameters": {
        "strict_required_status_checks_policy": false,
        "do_not_enforce_on_create": false,
        "required_status_checks": [
          {"context": "build"},
          {"context": "docs-build"},
          {"context": "lint"},
          {"context": "dependency-review"}
        ]
      }
    }
  ],
  "bypass_actors": [
    {"actor_id": 5, "actor_type": "RepositoryRole", "bypass_mode": "pull_request"},
    {"actor_id": null, "actor_type": "DeployKey", "bypass_mode": "always"}
  ]
}
EOF

cat >"${tags_ruleset}" <<'EOF'
{
  "name": "Protect release tags",
  "target": "tag",
  "enforcement": "active",
  "conditions": {
    "ref_name": {
      "include": ["refs/tags/v*"],
      "exclude": []
    }
  },
  "rules": [
    {"type": "deletion"},
    {"type": "non_fast_forward"}
  ],
  "bypass_actors": [
    {"actor_id": null, "actor_type": "DeployKey", "bypass_mode": "always"}
  ]
}
EOF

upsert_ruleset "Protect main" "${main_ruleset}"
upsert_ruleset "Protect release tags" "${tags_ruleset}"

echo "== Release deploy key =="
if gh secret list --repo "${REPO}" --json name --jq '.[].name' | grep -qx 'RELEASE_DEPLOY_KEY'; then
  echo "ok  RELEASE_DEPLOY_KEY secret exists; leaving deploy key untouched"
else
  umask 077
  key_dir="$(mktemp -d)"
  trap 'rm -rf "${main_ruleset}" "${tags_ruleset}" "${key_dir}"' EXIT
  title="release-automation"
  if gh repo deploy-key list --repo "${REPO}" | grep -q "${title}"; then
    title="release-automation-$(date -u +%Y%m%d%H%M%S)"
  fi
  ssh-keygen -t ed25519 -N '' -C "${title}" -f "${key_dir}/key" -q
  gh repo deploy-key add "${key_dir}/key.pub" --repo "${REPO}" \
    --allow-write --title "${title}" >/dev/null
  gh secret set RELEASE_DEPLOY_KEY --repo "${REPO}" <"${key_dir}/key" >/dev/null
  echo "ok  added write deploy key '${title}' and stored RELEASE_DEPLOY_KEY secret"
fi

echo "Done. Verify with: gh api repos/${REPO}/rulesets"

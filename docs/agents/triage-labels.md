# Triage Labels

The five canonical triage states and their label strings:

| State | Label | Description |
|---|---|---|
| Needs evaluation | `needs-triage` | Maintainer needs to evaluate |
| Waiting on reporter | `needs-info` | Waiting on reporter to provide details |
| Agent-ready | `ready-for-agent` | Fully specified, AFK agent can pick up |
| Human-ready | `ready-for-human` | Needs human implementation |
| Won't fix | `wontfix` | Will not be actioned |

## Setup

Create these labels in the GitHub repo:

```bash
gh label create "needs-triage" --color "d93a00" --description "Needs evaluation"
gh label create "needs-info" --color "e99695" --description "Waiting on reporter"
gh label create "ready-for-agent" --color "0e8a16" --description "AFK agent can pick up"
gh label create "ready-for-human" --color "1d76db" --description "Needs human implementation"
gh label create "wontfix" --color "ffffff" --description "Will not be actioned"
```

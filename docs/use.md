---
title: Commands and permissions
layout: default
nav_order: 4
---

# Commands and permissions

| Command | Permission | Purpose |
| --- | --- | --- |
| `/daily` | `ezdaily.use` | Open the claim calendar |
| `/ezdaily reload` | `ezdaily.admin` | Reload calendar, menu, messages and general settings |
| `/ezdaily reset <player-uuid>` | `ezdaily.admin` | Reset streak while preserving the last claim day |
| `/ezdaily rewards <player-uuid>` | `ezdaily.admin` | Inspect recorded rewards |
| `/ezdaily resolve <reward-uuid> <pending\|done>` | `ezdaily.admin` | Resolve an uncertain delivery |

`ezdaily.use` defaults to everyone. `ezdaily.admin` defaults to operators. UUIDs are required for administrative lookups.

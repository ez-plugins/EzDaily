---
title: PlaceholderAPI
layout: default
parent: Integrations
nav_order: 2
---

# PlaceholderAPI

Install PlaceholderAPI before starting the server. EzDaily registers its expansion automatically.

| Placeholder | Value |
| --- | --- |
| `%ezdaily_streak%` | Current recorded streak |
| `%ezdaily_ready%` | Whether the next claim day is available |
| `%ezdaily_day%` | Recorded calendar position, from 1 to 7 |

Values are cached and refreshed asynchronously, so the first lookup may show a default value.

---
title: Operations
layout: default
nav_order: 8
---

# Operations

Claims are recorded before reward delivery. A unique claim day prevents repeat claims after reconnects and restarts. Rewards that cannot fit in the inventory remain pending and are retried on join or when the player opens the calendar and claims again.

A crash during delivery can leave a reward in the delivering state. Check the player's inventory or the external command/economy records before resolving it. Use `/ezdaily rewards <player-uuid>` to inspect entries, then `/ezdaily resolve <reward-uuid> done` if delivered or `pending` if it is safe to retry. External commands and economy operations cannot be made atomic with the database.

Back up the database and YAML files together. For SQLite, stop the server before copying `daily.db`. For MySQL, use your normal consistent database backup procedure.

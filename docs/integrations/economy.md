---
title: EzEconomy
layout: default
parent: Integrations
nav_order: 1
---

# EzEconomy

Install EzEconomy and Vault alongside EzDaily. EzDaily uses the EzEconomy Vault provider's default currency for MONEY rewards.

```yaml
- {type: MONEY, value: vault, amount: 100}
```

If the provider is unavailable, the reward remains pending. Restore the integration and have the player use `/daily` to retry.

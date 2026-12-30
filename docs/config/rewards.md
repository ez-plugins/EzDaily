---
title: rewards.yml
layout: default
parent: Configuration
nav_order: 2
---

# rewards.yml

```yaml
days:
  1: [{type: ITEM, value: BREAD, amount: 8}]
  2: [{type: ITEM, value: IRON_INGOT, amount: 5}]
  3: [{type: ITEM, value: COOKED_BEEF, amount: 12}]
  4: [{type: ITEM, value: GOLD_INGOT, amount: 4}]
  5: [{type: ITEM, value: EXPERIENCE_BOTTLE, amount: 8}]
  6: [{type: COMMAND, value: 'give {player} apple 1', amount: 1}]
  7:
    - {type: ITEM, value: EMERALD, amount: 3}
    - {type: MONEY, value: vault, amount: 100}
milestones:
  7: [{type: ITEM, value: DIAMOND, amount: 3}]
```

All seven days must have at least one reward. ITEM takes a Bukkit material and an integer amount. COMMAND runs as console and substitutes `{player}` and `{uuid}`. MONEY deposits the amount into the EzEconomy Vault currency. Remove MONEY if the integration is unavailable.

Milestones are keyed by streak count and are added when that count is reached. The seven-day calendar repeats as the streak advances.

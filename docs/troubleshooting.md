---
title: Troubleshooting
layout: default
nav_order: 9
---

# Troubleshooting

## The calendar will not open

Check `ezdaily.use`, the server log and the storage connection. Look for configuration errors and confirm all seven reward days and menu slots are valid.

## A reward is waiting

Make room in the player's inventory and click the claim button again. Check that Vault and EzEconomy are enabled for money rewards. Administrators can inspect the reward queue with `/ezdaily rewards <player-uuid>`.

## A reward is marked delivering

Check whether the reward was actually delivered before using the resolve command. See [Operations](operations.md).

## A streak reset unexpectedly

Check the configured zone, reset time and grace days. Changing these settings can change the claim day assigned to a player.

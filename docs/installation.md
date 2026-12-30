---
title: Installation
layout: default
nav_order: 3
---

# Installation

## Requirements

- Paper or Folia with the Bukkit API used by this build
- Java 25 for the 1.0 build

The local smoke test used Paper 26.4.1. Folia support is declared in the plugin metadata and uses its schedulers. Test your Folia deployment before production use.

## Install

1. Stop the server.
2. Place the EzDaily jar in the server's `plugins/` directory.
3. Start the server and check the log for `Daily storage ready.`
4. Join and run `/daily`. Click the chest to claim the first reward.

EzEconomy with Vault and PlaceholderAPI are optional. See the [integration notes](integrations.md).

## Build from source

Use Java 25 and Maven. Run `mvn clean verify` and install the shaded jar from `target/`. Do not install the `original-` jar.

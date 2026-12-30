# EzDaily - Daily Rewards & Login Streaks

Daily rewards with forgiving streaks, a claim menu and optional EzEconomy support for Paper and Folia.

Give players a reason to come back. Open `/daily` to claim from a ready-made seven-day calendar.

## Links

[Documentation](https://ez-plugins.github.io/EzDaily/) · [Source and releases](https://github.com/ez-plugins/EzDaily)

## Features

- Seven-day calendar, milestone rewards and configurable grace days
- Items, console commands and optional EzEconomy money through Vault
- Persistent claims and pending rewards for full inventories
- Configurable menu, join reminder, reset time and time zone
- SQLite, optional MySQL and PlaceholderAPI

## Commands

- `/daily` — `ezdaily.use`
- `/ezdaily reload`, `reset <player-uuid>`, `rewards <player-uuid>`, `resolve <reward-uuid> <pending|done>` — `ezdaily.admin`

## Configuration

Edit the YAML files in `plugins/EzDaily/`. Reload general settings with `/ezdaily reload`. Restart for storage changes.

## Requirements

Java 25 and compatible Paper or Folia. Tested locally on Paper 26.4.1. EzEconomy with Vault and PlaceholderAPI are optional.

[Support](https://github.com/ez-plugins/EzDaily/issues) · [EzRTP](https://github.com/ez-plugins/EzRTP)

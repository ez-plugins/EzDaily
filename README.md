# EzDaily

Daily rewards and login streaks for Paper and Folia. Players open `/daily` to claim from a ready-made seven-day calendar.

[Documentation](https://ez-plugins.github.io/EzDaily/) · [Releases](https://github.com/ez-plugins/EzDaily/releases) · [Issues](https://github.com/ez-plugins/EzDaily/issues)

![Daily calendar](docs/images/calendar.png)

## Features

- Seven-day repeating calendar with item and console-command rewards
- Forgiving streaks and configurable milestone rewards
- Optional EzEconomy money rewards through Vault
- Persistent claims and pending rewards with SQLite or MySQL
- Configurable reset time, time zone, menu, messages and join reminders
- Optional minimum playtime before the first claim
- PlaceholderAPI expansion

![Streak progress](docs/images/streak.png)

## Installation

1. Install Java 25 and run a compatible Paper or Folia server.
2. Place the release jar in `plugins/` and start the server.
3. Check for `Daily storage ready.` in the log.
4. Join and use `/daily` to claim.

The default item rewards work without other plugins. Money rewards require EzEconomy and Vault. PlaceholderAPI is optional.

## Commands

| Command | Permission |
| --- | --- |
| `/daily` | `ezdaily.use` |
| `/ezdaily reload` | `ezdaily.admin` |
| `/ezdaily reset <player-uuid>` | `ezdaily.admin` |
| `/ezdaily rewards <player-uuid>` | `ezdaily.admin` |
| `/ezdaily resolve <reward-uuid> <pending|done>` | `ezdaily.admin` |

## Configuration

Edit `config.yml`, `rewards.yml`, `menu.yml` and `messages.yml` in `plugins/EzDaily/`, then run `/ezdaily reload`. Restart after changing `storage.yml`. See the [configuration reference](https://ez-plugins.github.io/EzDaily/config) and [operations guide](https://ez-plugins.github.io/EzDaily/operations).

Claims are recorded before delivery. If a crash interrupts delivery, inspect the reward and external records before resolving it. See the operations guide for recovery.

## Build

Use Java 25 and Maven, then run `mvn clean verify`. Install `target/EzDaily-1.0.0.jar`. The `original-` jar is not the distribution.

## License

[MIT](LICENSE)

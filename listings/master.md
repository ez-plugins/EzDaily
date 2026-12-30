# EzDaily - Daily Rewards & Login Streaks

Daily rewards with forgiving streaks, a claim menu and optional EzEconomy support for Paper and Folia.

Give players a reason to come back. EzDaily includes a ready-made seven-day reward calendar, streak milestones and a grace period for missed days. Run /daily to claim.

## Documentation and installation

[Documentation](https://ez-plugins.github.io/EzDaily/) · [Downloads](https://github.com/ez-plugins/EzDaily/releases)

## Features

- Repeating seven-day calendar and configurable milestone rewards
- Grace days to preserve streaks after missed days
- Item and console-command rewards, with optional EzEconomy money
- Persistent claims and pending rewards for full inventories
- Configurable menu, join reminder, reset time and time zone
- SQLite by default, optional MySQL and PlaceholderAPI

## Screenshots

![Claim menu](https://raw.githubusercontent.com/ez-plugins/EzDaily/main/docs/images/calendar.png)

![Streak progress](https://raw.githubusercontent.com/ez-plugins/EzDaily/main/docs/images/streak.png)

![Join reminder](https://raw.githubusercontent.com/ez-plugins/EzDaily/main/docs/images/join-reminder.png)

## Commands and permissions

- /daily — ezdaily.use
- /ezdaily reload, reset <player-uuid>, rewards <player-uuid>, resolve <reward-uuid> <pending|done> — ezdaily.admin

## Configuration

Edit config.yml, rewards.yml, menu.yml, messages.yml and storage.yml in plugins/EzDaily/. Reload general settings with /ezdaily reload. Restart for storage changes.

## Requirements

Java 25 and a compatible Paper or Folia server. Paper 26.4.1 was tested locally. Optional integrations are EzEconomy with Vault and PlaceholderAPI.

## Support

[Issues](https://github.com/ez-plugins/EzDaily/issues) · [Source](https://github.com/ez-plugins/EzDaily) · [EzRTP](https://github.com/ez-plugins/EzRTP)

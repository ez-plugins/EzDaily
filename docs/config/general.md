---
title: config.yml
layout: default
parent: Configuration
nav_order: 1
---

# config.yml

```yaml
zone: Europe/Amsterdam
reset-time: '04:00'
grace-days: 1
join-reminder: true
minimum-playtime-minutes: 30
```

The zone is an IANA time zone and the reset time uses 24-hour local time. All players share the same boundary. A daylight-saving gap moves the boundary forward; an overlap uses the earlier offset.

`grace-days` counts missed calendar days between claims. With 1, a Monday claim followed by Wednesday preserves the streak. The playtime requirement applies before the first claim and uses the server's playtime statistic.

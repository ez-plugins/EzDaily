---
title: storage.yml
layout: default
parent: Configuration
nav_order: 4
---

# storage.yml

SQLite is the default.

```yaml
type: sqlite
mysql:
  host: localhost
  port: 3306
  database: ezdaily
  username: ezdaily
  password: ''
  ssl: true
```

For MySQL set `type: mysql` and fill in the connection details. Create the database and grant the configured account access to its tables. Restart after editing this file. Keep credentials private and back up the database.

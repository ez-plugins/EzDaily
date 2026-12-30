---
title: Messages and translation
layout: default
nav_order: 5
---

# Messages and translation

Edit `plugins/EzDaily/messages.yml` to translate messages. Legacy Minecraft color codes use `&`. Preserve the `{day}` and `{streak}` placeholders where needed.

```yaml
prefix: '&6EzDaily &8» &r'
reminder: '&eYour daily reward may be ready. Use /daily.'
day: '&eDay {day}'
streak: '&7Streak: &f{streak}'
```

Keep the other keys from the generated file. Apply changes with `/ezdaily reload`.

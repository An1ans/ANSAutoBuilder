---
name: mc-1710-ui-design
description: GUI review rules for Minecraft 1.7.10 Forge mods - layout at all GUI scales, button states, tooltips, Cyrillic text, GL11 state hygiene, input handling. Use when building or reviewing a 1.7.10 GuiScreen.
---
# MC 1.7.10 GUI checklist

Report every finding as: file:line, what the player sees, smallest fix.

## Layout
- Smallest scaled screen is 320x240: nothing off-screen or overlapping at GUI Scale 1-4/Auto.
- Recompute in initGui (it runs again on resize); keep user input across it.
- Labels are measured with getStringWidth and trimmed or given a tooltip; Cyrillic/Ukrainian strings are longer than English.

## Controls
- Disabled buttons: enabled=false, visible reason in a tooltip, keyboard shortcut blocked too.
- Every button has a hover/disabled/selected state; destructive actions confirm.
- Tooltips stay inside the screen and draw last.
- Esc always leaves; letter hotkeys ignored while a text field is focused.

## Rendering
- Every GL change (scissor, depth, blend, lighting, matrix, color) is restored; push/pop balanced on exceptions (finally).
- Scissor coordinates are in real pixels (multiply by the scale factor).
- No allocation or file I/O per frame in draw methods; large lists are clipped to visible rows.
- Keyboard.enableRepeatEvents is reset in onGuiClosed.

## Text
- Source files are UTF-8; compile with -encoding UTF-8. No section sign from user input in rendered names.

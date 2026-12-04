# Sudoku Blast

A block-puzzle Android game by Maximasoft: a 9×9 sudoku board without digits, three shapes in the tray. Fill a row, a column or a 3×3 box to blast it; several at once make a combo (flash, shake, rumble). The game ends when none of the shapes fit.

- Java and Canvas rendering, no game engine. Music and sound are synthesized on the device (`audio/`).
- Optional rules, combinable from the Rules screen: secret rule, living blocks, 3D look, gravity (chain reactions), bombs and blitz timer.
- Animated digit characters (menu, combos, game over and the About screen, "Developed by Maximasoft").
- 4 themes, auto-saved game, tutorial hint.
- 14 languages generated from `tools/strings.py`; the app follows the phone language and falls back to English.
- Google AdMob: banner, capped interstitial between games, rewarded revive / new pieces, UMP consent.

## Build

```
./gradlew testDebugUnitTest assembleDebug
./gradlew bundleRelease -PADMOB_APP_ID=... -PADMOB_BANNER=... -PADMOB_INTERSTITIAL=... -PADMOB_REWARDED=...
```

The release build uses the real AdMob ids of the "Sudoku Blast" app; `-PADMOB_*` properties override them. Signing reads `keystore.properties` and the upload keystore (both git-ignored).

Debug builds can open a demo board (one move from a triple blast): 
`adb shell am start -n com.maximasoft.sudokublast/.GameActivity --ei demo 31` (rule bit mask), add `--ez over true` for the game-over panel.

## Layout

- `engine/`: shapes, pieces, rules and the game logic (unit-tested in `app/src/test`)
- `render/`: themes, blocks, the digit characters, particles
- `ui/`: game, menu and about views
- `docs/privacy.html`: privacy policy (GitHub Pages)
- `store/`: Play listing text and art (`python tools/make_store_art.py`)

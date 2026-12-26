# PrismAudio

Minimal stereo audio visualizer for Linux written in pure Java (Swing + `Graphics2D`) with zero external libraries. Captures system audio directly from PulseAudio / `pipewire-pulse` via `parec` and reacts to loudness, transient sharpness, and stereo width in real time.

![pa screenshot](screenshot.png)

## Features

- 6 geometry modes: `auto`, `ring`, `rose`, `lissajous`, `spiral`, `square`
- Live config reload every 500 ms from `~/.config/pa/pa.conf` (no restart needed)
- Stereo-aware visuals with rotating trails, mirrored inner `echo`, and multi-pass `bloom`
- Zero third-party dependencies — just JDK 21+ and `parec`

## Requirements

- JDK 21+ (`javac`, `java`)
- `parec` (`pulseaudio-utils`, works with both PulseAudio and `pipewire-pulse`)

## Installation

1. Move the Java files to `~/.local/share/pa`:

   ```sh
   mkdir -p ~/.local/share/pa
   mv *.java ~/.local/share/pa/
   ```

2. Move the `pa` launcher script to `~/.local/bin` and make it executable:

   ```sh
   mkdir -p ~/.local/bin
   mv pa ~/.local/bin/pa
   chmod +x ~/.local/bin/pa
   ```

3. Make sure `~/.local/bin` is in your `PATH`:

   ```sh
   export PATH="HOME/.local/bin:PATH"
   ```

## Configuration

Edit `~/.config/pa/pa.conf` while `pa` is running — changes apply automatically:

```ini
#auto | ring | rose | lissajous | spiral | square
mode=ring

gain=9.0
smooth=0.04

hue_base=0.08
hue_shift=0.20
sat=0.85

bg=#0e1016
size=520

trails=10
echo=true
bloom=true
```

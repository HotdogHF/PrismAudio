# PrismAudio

A minimal real-time stereo audio visualizer for Linux, written in Java using Swing and `Graphics2D`, with no third-party Java libraries. It captures system audio from PulseAudio or PipeWire (`pipewire-pulse`) via `parec` and reacts to loudness, waveform changes, and stereo width.

![PrismAudio screenshot](screenshot.png)

## Features

- Six geometry modes: `auto`, `ring`, `rose`, `lissajous`, `spiral`, and `square`.
- Live configuration reload approximately every 500 ms.
- Stereo-aware visuals with rotating trails, an inner echo, and multi-pass bloom.
- A minimal, undecorated graphical window.
- No Maven, Gradle, or third-party Java libraries required.

## Requirements

- Linux with a graphical desktop session.
- JDK 21+ (`java`, `javac`, and `jar`) to build the application.
- Java Runtime 21+ to run the compiled JAR.
- `parec` (provided by the PulseAudio client utilities).
- A running PulseAudio or `pipewire-pulse` audio server.
- Git to clone the repository.

## Installation

Install PrismAudio for the current user without root privileges.

### 1. Clone the repository

```sh
mkdir -p "$HOME/.local/share" "$HOME/.local/bin"
git clone https://github.com/HotdogHF/PrismAudio.git "$HOME/.local/share/pa"
cd "$HOME/.local/share/pa"
```

If you already cloned the repository into this location, skip cloning and use the existing directory.

### 2. Build the JAR

From the repository directory, compile the Java sources and package them into an executable JAR:

```sh
mkdir -p build
javac --release 21 -d build pa.java conf.java effect.java
jar --create --file pa.jar --main-class pa -C build .
```

Test the application directly:

```sh
java -jar pa.jar
```

Play audio through your default output device to see the visualizer react.

### 3. Install the launcher

Create a launcher that runs the compiled JAR instead of launching the Java source files directly.

If `~/.local/bin/pa` is a directory from a previous installation, move that directory elsewhere before continuing.

```sh
cat > "$HOME/.local/bin/pa" <<'EOF'
#!/bin/sh
exec java -jar "$HOME/.local/share/pa/pa.jar"
EOF

chmod +x "$HOME/.local/bin/pa"
```

Add the launcher directory to your PATH:

```sh
export PATH="$HOME/.local/bin:$PATH"
```

To make this permanent, add the same line to `~/.zshrc` for Zsh or `~/.bashrc` for Bash.

Launch PrismAudio:

```sh
pa
```

### 4. Add PrismAudio to the application menu (optional)

Create a desktop entry using the project's screenshot as its icon:

```sh
mkdir -p "$HOME/.local/share/applications"

cat > "$HOME/.local/share/applications/pa.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=PrismAudio
Comment=Real-time stereo audio visualizer
Exec=java -jar "$HOME/.local/share/pa/pa.jar"
Icon=$HOME/.local/share/pa/screenshot.png
Terminal=false
StartupNotify=false
Categories=AudioVideo;Audio;
Keywords=Audio;Music;Visualizer;
EOF
```

The shell expands `$HOME` when generating the desktop entry, so the resulting file contains absolute paths.

PrismAudio should now appear in your desktop environment's application menu. You can also refresh the desktop database if the utility is installed:

```sh
update-desktop-database "$HOME/.local/share/applications"
```

## Configuration

PrismAudio uses built-in defaults when no configuration file exists. To customize them, create the configuration directory:

```sh
mkdir -p "$HOME/.config/pa"
```

Create or edit `~/.config/pa/pa.conf`. Changes apply automatically while the application is running.

Example configuration:

```ini
# auto | ring | rose | lissajous | spiral | square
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

| Option | Default | Description |
| --- | --- | --- |
| `mode` | `auto` | Visualization geometry. |
| `gain` | `2.6` | Audio input sensitivity. |
| `smooth` | `0.08` | Waveform smoothing; lower values produce smoother motion. |
| `hue_base` | `0.52` | Base HSB color hue. |
| `hue_shift` | `0.38` | Audio-reactive hue shift. |
| `sat` | `0.85` | Color saturation (0–1). |
| `bg` | `#0e1016` | Background color. |
| `size` | `520` | Window width and height in pixels (minimum 180). |
| `trails` | `8` | Base number of trailing paths (minimum 1). |
| `echo` | `true` | Enable the smaller, rotated inner waveform. |
| `bloom` | `true` | Enable the glow effect. |

## Updating

Pull the latest changes and rebuild the JAR:

```sh
cd "$HOME/.local/share/pa"
git pull --ff-only
mkdir -p build
javac --release 21 -d build pa.java conf.java effect.java
jar --create --file pa.jar --main-class pa -C build .
```

Restart PrismAudio after updating. Your configuration, launcher, and desktop entry do not need to be recreated.

## Troubleshooting

If the application does not start, check the Java installation and run the JAR directly to see errors:

```sh
java -version
java -jar "$HOME/.local/share/pa/pa.jar"
```

If the application opens but does not react to audio, check that `parec` is available and the audio server is running:

```sh
command -v parec
pactl info
```

PrismAudio captures the default output monitor, not the microphone.

## License

PrismAudio is licensed under the [Mozilla Public License 2.0](LICENSE).

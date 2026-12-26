## Installation

1. Move the Java source/class files to `~/.local/share/pa`:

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

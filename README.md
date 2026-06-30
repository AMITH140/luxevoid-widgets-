# Pixelvoid Widgets

A premium, glass-morphic widget pack built as an extension to the Pixelvoid aesthetic.

## Available Widgets

- **Chronos Analog:** Minimalist, high-precision chronometer widget. Features refractive glass layers and deep obsidian contrast.
- **System Core:** Live CPU/System monitor widget.
- **Atmosphere:** Refractive glass weather module.

## Installation & Customization

1. Long-press on your Android home screen and select "Widgets".
2. Scroll to **Pixelvoid Widgets**.
3. Drag your desired widget (Chronos, Core, or Atmosphere) onto the home screen.
4. **Resize:** The widgets use scalable Jetpack-based Android XML layouts with refractive glass shapes (rounded rectangles, 12dp, metallic inner shadow). You can resize them both horizontally and vertically, and the background will properly scale!

### Design System Notes

Instead of utilizing heavy 9-patch `.9.png` bitmaps which inflate APK size and can look blurry on ultra-high density displays, this app replicates the Glass-morphic effect using native `<shape>` drawables. 

This creates a lightweight (sub-1MB footprint) pixel-perfect widget that seamlessly responds to resizing while adhering strictly to the `design_tokens.md` specifications.

- Backgrounds: 80% opacity black `#CC000000`
- Primary Text: 100% white `#FFFFFFFF`
- Accents: 50% white `#80FFFFFF`
- Strokes: 15% white `#26FFFFFF`

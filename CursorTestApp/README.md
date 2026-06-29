# Cursor Test App

A simple iOS app built with SwiftUI to test the Cursor phone app.

## Features

- **Counter App**: Increment and reset a counter with visual feedback
- **Dynamic Messages**: Messages change based on counter milestones
- **Alerts**: Test iOS alert dialogs
- **Navigation**: Navigate between multiple views
- **Interactive Controls**: Sliders, toggles, and color pickers
- **Modern UI**: Clean SwiftUI design with colors and animations

## Requirements

- iOS 15.0+
- Xcode 15.0+
- Swift 5.0+

## How to Run

1. Open `CursorTestApp.xcodeproj` in Xcode
2. Select your target device or simulator
3. Press `Cmd+R` to build and run

## App Structure

### Main View (ContentView)
- Counter with increment/reset buttons
- Dynamic messaging system
- Alert dialog
- Navigation to second view

### Second View
- Slider control (0-100)
- Toggle switch
- Color picker with 5 colors
- Visual color preview

## Testing the Cursor Phone App

This app is designed to test various iOS features:

1. **Touch Interactions**: Buttons, sliders, and toggles
2. **Navigation**: Multi-view navigation stack
3. **State Management**: Counter and UI state updates
4. **Alerts**: Modal dialogs
5. **Visual Design**: Colors, fonts, and layouts
6. **System Icons**: SF Symbols integration

## Code Structure

```
CursorTestApp/
├── CursorTestApp.xcodeproj/
│   └── project.pbxproj
└── CursorTestApp/
    ├── CursorTestAppApp.swift      # App entry point
    ├── ContentView.swift            # Main UI views
    ├── Assets.xcassets/             # App assets
    └── Preview Content/             # SwiftUI previews
```

## License

MIT License - Feel free to use this app for testing purposes.

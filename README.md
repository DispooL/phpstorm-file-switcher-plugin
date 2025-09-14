# PhpStorm File Switcher Plugin

Automatically cycle through open editor tabs at configurable intervals in PhpStorm and other JetBrains IDEs.

## Features

- Automatic tab switching at user-defined intervals
- Support for both seconds and minutes intervals
- Start/stop control via Tools menu
- Auto-start option on project open
- Maintains tab order while cycling

## Installation

### From Source

1. Clone this repository
2. Open the project in IntelliJ IDEA
3. Build the plugin:
   ```bash
   ./gradlew clean buildPlugin
   ```
4. The plugin ZIP will be created in `build/distributions/`
5. In PhpStorm: File → Settings → Plugins → Gear Icon → Install Plugin from Disk
6. Select the generated ZIP file
7. Restart PhpStorm

## Usage

### Configuration

1. Go to File → Settings → Tools → File Switcher
2. Set your preferred interval (1-999)
3. Choose time unit (Seconds or Minutes)
4. Optionally enable auto-start on project open

### Starting/Stopping

- Use Tools → File Switcher to start or stop the automatic switching
- Keyboard shortcut: `Ctrl+Alt+Shift+F`

## How It Works

The plugin cycles through your open editor tabs in order, displaying each tab for the configured duration before automatically switching to the next one. After reaching the last tab, it loops back to the first tab and continues.

## Requirements

- IntelliJ-based IDE (PhpStorm, IntelliJ IDEA, WebStorm, etc.)
- IDE version 2019.3 or newer
- Java 11 or higher for building from source

## Building

Requirements:
- JDK 11 or higher
- Gradle (included via wrapper)

Commands:
```bash
# Build the plugin
./gradlew buildPlugin

# Run in sandbox IDE for testing
./gradlew runIde

# Clean build files
./gradlew clean
```

## License

Copyright (c) 2024. All rights reserved.

This software is proprietary and confidential. No part of this software may be copied, reproduced, distributed, transmitted, transcribed, stored in a retrieval system, or translated into any language or computer language, in any form or by any means, electronic, mechanical, magnetic, optical, chemical, manual, or otherwise, without the prior written permission of the copyright owner.

Unauthorized copying of this file, via any medium, is strictly prohibited.

## Support

For issues or questions, please create an issue in the GitHub repository.
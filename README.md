## Prerequisites

1. Install OpenJDK 17 or newer.

2. Install Maven.

## Build and Run

1. Clone or unzip this project into any folder.

2. Build the project: `mvn clean package`
3. Run the project: `mvn javafx:run`

### JavaFX Versions
```
JDK: 17+
JavaFX: 21.0.3
```

### Project Notes
1. Resources are loaded from src/main/resources, so images and CSS must live there.
2. The app starts with the light.css theme; we can swap to dark in the Layout tab.
